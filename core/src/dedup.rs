use crate::models::{CancelToken, DuplicateGroup};
use std::collections::HashMap;
use std::fs::File;
use std::io::{Read, Seek, SeekFrom};
use std::path::Path;
use std::sync::Arc;
use walkdir::WalkDir;

const CHUNK_SIZE: usize = 64 * 1024;

fn partial_hash(path: &Path, size: u64) -> Option<String> {
    let mut f = File::open(path).ok()?;
    let mut hasher = blake3::Hasher::new();
    let mut buf = vec![0u8; CHUNK_SIZE];

    let n = f.read(&mut buf).ok()?;
    hasher.update(&buf[..n]);

    if size > (CHUNK_SIZE as u64) * 2 {
        f.seek(SeekFrom::End(-(CHUNK_SIZE as i64))).ok()?;
        let n2 = f.read(&mut buf).ok()?;
        hasher.update(&buf[..n2]);
    }
    hasher.update(&size.to_le_bytes());
    Some(hasher.finalize().to_hex().to_string())
}

fn full_hash(path: &Path, cancel: &Arc<CancelToken>) -> Option<String> {
    let mut f = File::open(path).ok()?;
    let mut hasher = blake3::Hasher::new();
    let mut buf = vec![0u8; CHUNK_SIZE];
    loop {
        if cancel.is_cancelled() {
            return None;
        }
        let n = f.read(&mut buf).ok()?;
        if n == 0 {
            break;
        }
        hasher.update(&buf[..n]);
    }
    Some(hasher.finalize().to_hex().to_string())
}

/// Two-stage BLAKE3 duplicate finder (size -> partial 64 KiB head/tail -> streaming full hash).
pub fn find_duplicates(
    roots: &[String],
    min_bytes: u64,
    max_groups: usize,
    cancel: &Arc<CancelToken>,
) -> Vec<DuplicateGroup> {
    let mut by_size: HashMap<u64, Vec<String>> = HashMap::new();

    for root in roots {
        if cancel.is_cancelled() {
            return Vec::new();
        }
        let root_path = Path::new(root);
        if !root_path.exists() {
            continue;
        }
        for entry_res in WalkDir::new(root_path).follow_links(false).into_iter() {
            if cancel.is_cancelled() {
                return Vec::new();
            }
            let entry = match entry_res {
                Ok(e) => e,
                Err(_) => continue,
            };
            if !entry.file_type().is_file() {
                continue;
            }
            let sz = match entry.metadata() {
                Ok(m) => m.len(),
                Err(_) => continue,
            };
            if sz < min_bytes.max(1) {
                continue;
            }
            by_size
                .entry(sz)
                .or_default()
                .push(entry.path().to_string_lossy().to_string());
        }
    }

    let mut groups = Vec::new();
    for (size, paths) in by_size {
        if paths.len() < 2 || cancel.is_cancelled() {
            continue;
        }
        let mut by_partial: HashMap<String, Vec<String>> = HashMap::new();
        for p in paths {
            if cancel.is_cancelled() {
                return groups;
            }
            if let Some(h) = partial_hash(Path::new(&p), size) {
                by_partial.entry(h).or_default().push(p);
            }
        }
        for (_, partial_paths) in by_partial {
            if partial_paths.len() < 2 {
                continue;
            }
            let mut by_full: HashMap<String, Vec<String>> = HashMap::new();
            for p in partial_paths {
                if cancel.is_cancelled() {
                    return groups;
                }
                if let Some(h) = full_hash(Path::new(&p), cancel) {
                    by_full.entry(h).or_default().push(p);
                }
            }
            for (hash_hex, dup_paths) in by_full {
                if dup_paths.len() >= 2 {
                    let reclaimable_bytes = size.saturating_mul((dup_paths.len() as u64) - 1);
                    groups.push(DuplicateGroup {
                        hash_hex,
                        size_bytes: size,
                        reclaimable_bytes,
                        paths: dup_paths,
                    });
                }
            }
        }
    }

    groups.sort_by(|a, b| b.reclaimable_bytes.cmp(&a.reclaimable_bytes));
    if max_groups > 0 && groups.len() > max_groups {
        groups.truncate(max_groups);
    }
    groups
}

#[cfg(test)]
mod tests {
    use super::*;
    use std::fs;
    use tempfile::tempdir;

    #[test]
    fn detects_exact_duplicates_and_ignores_same_size_different_content() {
        let dir = tempdir().unwrap();
        fs::write(dir.path().join("dup1.bin"), vec![42u8; 4096]).unwrap();
        fs::write(dir.path().join("dup2.bin"), vec![42u8; 4096]).unwrap();
        let mut diff = vec![42u8; 4096];
        diff[2048] = 99;
        fs::write(dir.path().join("diff.bin"), diff).unwrap();

        let token = CancelToken::new();
        let groups = find_duplicates(&[dir.path().to_string_lossy().to_string()], 100, 10, &token);
        assert_eq!(groups.len(), 1);
        assert_eq!(groups[0].paths.len(), 2);
        assert_eq!(groups[0].reclaimable_bytes, 4096);
    }
}
