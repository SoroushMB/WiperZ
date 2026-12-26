use crate::models::{
    CancelToken, CategoryBucket, DirEntryInfo, DirSummary, FileKind, LargeFileEntry,
};
use std::cmp::Reverse;
use std::collections::{BinaryHeap, HashMap};
use std::path::Path;
use std::sync::Arc;
use std::time::UNIX_EPOCH;
use walkdir::WalkDir;

pub fn classify_file_kind(path: &str) -> FileKind {
    let lower = path.to_ascii_lowercase();
    if lower.contains("/node_modules/")
        || lower.contains("/.gradle/")
        || lower.contains("/target/debug/")
        || lower.contains("/target/release/")
    {
        return FileKind::CodeBuild;
    }
    let ext = Path::new(&lower)
        .extension()
        .and_then(|e| e.to_str())
        .unwrap_or("");
    match ext {
        "jpg" | "jpeg" | "png" | "webp" | "gif" | "heic" | "heif" | "bmp" | "svg" | "dng" => {
            FileKind::Images
        }
        "mp4" | "mkv" | "mov" | "avi" | "webm" | "3gp" | "m4v" => FileKind::Video,
        "mp3" | "flac" | "wav" | "m4a" | "ogg" | "opus" | "aac" => FileKind::Audio,
        "pdf" | "doc" | "docx" | "xls" | "xlsx" | "ppt" | "pptx" | "txt" | "md" | "csv"
        | "epub" | "json" | "xml" => FileKind::Documents,
        "zip" | "tar" | "gz" | "xz" | "7z" | "rar" | "zst" => FileKind::Archives,
        "apk" | "apkm" | "xapk" | "apks" => FileKind::Apks,
        "rs" | "kt" | "java" | "py" | "js" | "ts" | "c" | "cpp" | "h" | "go" | "gradle"
        | "toml" | "dex" | "so" | "o" => FileKind::CodeBuild,
        _ => FileKind::Other,
    }
}

pub fn mtime_secs(meta: &std::fs::Metadata) -> u64 {
    meta.modified()
        .ok()
        .and_then(|t| t.duration_since(UNIX_EPOCH).ok())
        .map(|d| d.as_secs())
        .unwrap_or(0)
}

/// Streaming directory analyzer with bounded memory.
/// Never retains full subtree entries — aggregates directly into direct children & file-kind buckets.
pub fn analyze_directory(
    root: &str,
    top_n: usize,
    cancel: &Arc<CancelToken>,
) -> DirSummary {
    let root_path = Path::new(root);
    let mut total_bytes: u64 = 0;
    let mut total_files: u64 = 0;
    let mut total_dirs: u64 = 0;
    let mut errors: u64 = 0;
    let mut cancelled = false;

    let mut direct_children: HashMap<String, DirEntryInfo> = HashMap::new();
    let mut kind_map: HashMap<FileKind, (u64, u64)> = HashMap::new();

    if !root_path.exists() {
        return DirSummary {
            root: root.to_string(),
            total_bytes: 0,
            total_files: 0,
            total_dirs: 0,
            top_children: Vec::new(),
            category_breakdown: Vec::new(),
            cancelled: false,
            errors: 1,
        };
    }

    for entry_res in WalkDir::new(root_path).follow_links(false).into_iter() {
        if cancel.is_cancelled() {
            cancelled = true;
            break;
        }
        let entry = match entry_res {
            Ok(e) => e,
            Err(_) => {
                errors += 1;
                continue;
            }
        };
        if entry.depth() == 0 {
            continue;
        }
        let rel = match entry.path().strip_prefix(root_path) {
            Ok(r) => r,
            Err(_) => continue,
        };
        let first_comp = match rel.components().next() {
            Some(c) => c.as_os_str().to_string_lossy().to_string(),
            None => continue,
        };
        let child_path = root_path.join(&first_comp);
        let child_key = child_path.to_string_lossy().to_string();

        let meta = match entry.metadata() {
            Ok(m) => m,
            Err(_) => {
                errors += 1;
                continue;
            }
        };

        if meta.is_dir() {
            total_dirs += 1;
            let info = direct_children.entry(child_key.clone()).or_insert(DirEntryInfo {
                path: child_key,
                name: first_comp.clone(),
                is_dir: true,
                size_bytes: 0,
                modified_epoch_secs: mtime_secs(&meta),
                child_count: 0,
                file_kind: FileKind::Other,
            });
            if entry.depth() > 1 {
                info.child_count += 1;
            }
        } else if meta.is_file() {
            let len = meta.len();
            let path_str = entry.path().to_string_lossy().to_string();
            let kind = classify_file_kind(&path_str);
            total_bytes = total_bytes.saturating_add(len);
            total_files += 1;

            let bucket = kind_map.entry(kind).or_insert((0, 0));
            bucket.0 = bucket.0.saturating_add(len);
            bucket.1 += 1;

            let mtime = mtime_secs(&meta);
            let info = direct_children.entry(child_key.clone()).or_insert(DirEntryInfo {
                path: child_key,
                name: first_comp,
                is_dir: entry.depth() > 1,
                size_bytes: 0,
                modified_epoch_secs: mtime,
                child_count: 0,
                file_kind: if entry.depth() == 1 {
                    kind
                } else {
                    FileKind::Other
                },
            });
            info.size_bytes = info.size_bytes.saturating_add(len);
            if entry.depth() > 1 {
                info.child_count += 1;
            }
            if mtime > info.modified_epoch_secs {
                info.modified_epoch_secs = mtime;
            }
        }
    }

    let mut top_children: Vec<DirEntryInfo> = direct_children.into_values().collect();
    top_children.sort_by(|a, b| b.size_bytes.cmp(&a.size_bytes));
    if top_n > 0 && top_children.len() > top_n {
        top_children.truncate(top_n);
    }

    let mut category_breakdown: Vec<CategoryBucket> = kind_map
        .into_iter()
        .map(|(kind, (bytes, count))| CategoryBucket { kind, bytes, count })
        .collect();
    category_breakdown.sort_by(|a, b| b.bytes.cmp(&a.bytes));

    DirSummary {
        root: root.to_string(),
        total_bytes,
        total_files,
        total_dirs,
        top_children,
        category_breakdown,
        cancelled,
        errors,
    }
}

#[derive(Eq, PartialEq)]
struct HeapFile {
    size: u64,
    path: String,
    name: String,
    mtime: u64,
}

impl Ord for HeapFile {
    fn cmp(&self, other: &Self) -> std::cmp::Ordering {
        self.size
            .cmp(&other.size)
            .then_with(|| self.path.cmp(&other.path))
    }
}

impl PartialOrd for HeapFile {
    fn partial_cmp(&self, other: &Self) -> Option<std::cmp::Ordering> {
        Some(self.cmp(other))
    }
}

pub fn find_large_files(
    roots: &[String],
    min_bytes: u64,
    limit: usize,
    cancel: &Arc<CancelToken>,
) -> Vec<LargeFileEntry> {
    let cap = limit.max(1);
    let mut heap: BinaryHeap<Reverse<HeapFile>> = BinaryHeap::with_capacity(cap + 1);

    for root in roots {
        if cancel.is_cancelled() {
            break;
        }
        let root_path = Path::new(root);
        if !root_path.exists() {
            continue;
        }
        for entry_res in WalkDir::new(root_path).follow_links(false).into_iter() {
            if cancel.is_cancelled() {
                break;
            }
            let entry = match entry_res {
                Ok(e) => e,
                Err(_) => continue,
            };
            if !entry.file_type().is_file() {
                continue;
            }
            let meta = match entry.metadata() {
                Ok(m) => m,
                Err(_) => continue,
            };
            let len = meta.len();
            if len < min_bytes {
                continue;
            }
            let path = entry.path().to_string_lossy().to_string();
            let name = entry.file_name().to_string_lossy().to_string();
            let mtime = mtime_secs(&meta);

            heap.push(Reverse(HeapFile {
                size: len,
                path,
                name,
                mtime,
            }));
            if heap.len() > cap {
                heap.pop();
            }
        }
    }

    let mut out: Vec<LargeFileEntry> = heap
        .into_vec()
        .into_iter()
        .map(|Reverse(f)| {
            let file_kind = classify_file_kind(&f.path);
            LargeFileEntry {
                path: f.path,
                name: f.name,
                size_bytes: f.size,
                modified_epoch_secs: f.mtime,
                file_kind,
            }
        })
        .collect();
    out.sort_by(|a, b| b.size_bytes.cmp(&a.size_bytes));
    out
}

pub fn aggregate_virtual_entries(root: &str, entries: Vec<DirEntryInfo>) -> DirSummary {
    let mut total_bytes = 0u64;
    let mut total_files = 0u64;
    let mut total_dirs = 0u64;
    let mut kind_map: HashMap<FileKind, (u64, u64)> = HashMap::new();
    for e in &entries {
        if e.is_dir {
            total_dirs += 1;
        } else {
            total_files += 1;
            total_bytes = total_bytes.saturating_add(e.size_bytes);
            let b = kind_map.entry(e.file_kind).or_insert((0, 0));
            b.0 = b.0.saturating_add(e.size_bytes);
            b.1 += 1;
        }
    }
    let mut top_children = entries;
    top_children.sort_by(|a, b| b.size_bytes.cmp(&a.size_bytes));
    let mut category_breakdown: Vec<CategoryBucket> = kind_map
        .into_iter()
        .map(|(kind, (bytes, count))| CategoryBucket { kind, bytes, count })
        .collect();
    category_breakdown.sort_by(|a, b| b.bytes.cmp(&a.bytes));
    DirSummary {
        root: root.to_string(),
        total_bytes,
        total_files,
        total_dirs,
        top_children,
        category_breakdown,
        cancelled: false,
        errors: 0,
    }
}

#[cfg(test)]
mod tests {
    use super::*;
    use std::fs;
    use tempfile::tempdir;

    #[test]
    fn analyzes_directory_and_respects_top_n() {
        let dir = tempdir().unwrap();
        fs::create_dir_all(dir.path().join("videos")).unwrap();
        fs::write(dir.path().join("videos/clip.mp4"), vec![0u8; 4096]).unwrap();
        fs::write(dir.path().join("note.txt"), vec![0u8; 256]).unwrap();
        fs::write(dir.path().join("app.apk"), vec![0u8; 1024]).unwrap();

        let token = CancelToken::new();
        let summary = analyze_directory(dir.path().to_str().unwrap(), 2, &token);
        assert_eq!(summary.total_files, 3);
        assert_eq!(summary.total_bytes, 4096 + 256 + 1024);
        assert_eq!(summary.top_children.len(), 2);
        assert_eq!(summary.top_children[0].name, "videos");
        assert_eq!(summary.top_children[1].name, "app.apk");
    }

    #[test]
    fn finds_top_k_large_files() {
        let dir = tempdir().unwrap();
        fs::write(dir.path().join("a.bin"), vec![1u8; 100]).unwrap();
        fs::write(dir.path().join("b.bin"), vec![2u8; 500]).unwrap();
        fs::write(dir.path().join("c.bin"), vec![3u8; 900]).unwrap();

        let token = CancelToken::new();
        let res = find_large_files(
            &[dir.path().to_string_lossy().to_string()],
            200,
            1,
            &token,
        );
        assert_eq!(res.len(), 1);
        assert_eq!(res[0].name, "c.bin");
    }
}
