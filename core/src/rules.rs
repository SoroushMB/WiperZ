use crate::models::{CancelToken, CleanupCandidate, CleanupCategory, RiskTier};
use crate::scanner::mtime_secs;
use std::collections::HashSet;
use std::fs;
use std::path::Path;
use std::sync::Arc;
use walkdir::WalkDir;

const PROTECTED_MEDIA_SUBDIRS: &[&str] = &[
    "DCIM",
    "Pictures",
    "Movies",
    "Music",
    "Documents",
    "Ringtones",
    "Alarms",
    "Notifications",
    "Podcasts",
    "Audiobooks",
];

const TEMP_EXTENSIONS: &[&str] = &["tmp", "temp", "log", "bak", "dmp", "part", "crdownload"];

pub fn is_protected_media_path(path: &str) -> bool {
    let normalized = path.replace('\\', "/");
    for name in PROTECTED_MEDIA_SUBDIRS {
        let needle = format!("/{}/", name);
        let suffix = format!("/{}", name);
        if normalized.contains(&needle) || normalized.ends_with(&suffix) {
            return true;
        }
    }
    false
}

fn dir_size_quick(path: &Path, cancel: &Arc<CancelToken>) -> u64 {
    let mut bytes = 0u64;
    for e in WalkDir::new(path).follow_links(false).into_iter().flatten() {
        if cancel.is_cancelled() {
            break;
        }
        if e.file_type().is_file() {
            if let Ok(m) = e.metadata() {
                bytes = bytes.saturating_add(m.len());
            }
        }
    }
    bytes
}

const STANDARD_EMPTY_DIRS: &[&str] = &[
    "Android",
    "data",
    "obb",
    "media",
    "Download",
    "Recordings",
    "DCIM",
    "Pictures",
    "Movies",
    "Music",
    "Documents",
    "Ringtones",
    "Alarms",
    "Notifications",
    "Podcasts",
    "Audiobooks",
];

fn is_empty_dir_safe(dir: &Path) -> bool {
    if is_protected_media_path(&dir.to_string_lossy()) {
        return false;
    }
    let name = dir
        .file_name()
        .map(|n| n.to_string_lossy().to_string())
        .unwrap_or_default();
    if name.starts_with('.') || STANDARD_EMPTY_DIRS.contains(&name.as_str()) {
        return false;
    }
    match fs::read_dir(dir) {
        Ok(mut iter) => iter.next().is_none(),
        Err(_) => false,
    }
}

pub fn scan_cleanup_candidates(
    roots: &[String],
    installed_packages: &[String],
    cancel: &Arc<CancelToken>,
) -> Vec<CleanupCandidate> {
    let mut out = Vec::new();
    let installed_set: HashSet<String> = installed_packages
        .iter()
        .map(|p| p.to_ascii_lowercase())
        .collect();

    for root in roots {
        if cancel.is_cancelled() {
            break;
        }
        let root_path = Path::new(root);
        if !root_path.exists() {
            continue;
        }

        // Thumbnails directories
        for thumb_rel in [
            "DCIM/.thumbnails",
            "Pictures/.thumbnails",
            "Movies/.thumbnails",
        ] {
            let tp = root_path.join(thumb_rel);
            if tp.is_dir() {
                let sz = dir_size_quick(&tp, cancel);
                if sz > 0 {
                    let mtime = fs::metadata(&tp).map(|m| mtime_secs(&m)).unwrap_or(0);
                    out.push(CleanupCandidate {
                        path: tp.to_string_lossy().to_string(),
                        label: format!("Thumbnails ({})", thumb_rel),
                        category: CleanupCategory::Thumbnails,
                        size_bytes: sz,
                        modified_epoch_secs: mtime,
                        risk: RiskTier::Safe,
                        auto_selected: true,
                        requires_shizuku: false,
                        reason: "Regenerable media thumbnail cache.".into(),
                        is_dir: true,
                    });
                }
            }
        }

        // Walk shared storage conservatively for temp junk and safe empty dirs
        let mut dir_candidates = Vec::new();
        for entry_res in WalkDir::new(root_path)
            .follow_links(false)
            .max_depth(6)
            .into_iter()
        {
            if cancel.is_cancelled() {
                break;
            }
            let entry = match entry_res {
                Ok(e) => e,
                Err(_) => continue,
            };
            if entry.depth() == 0 {
                continue;
            }
            let path_str = entry.path().to_string_lossy().to_string();
            // Skip Android/data and Android/obb in Normal walk (handled separately via orphan matcher / Shizuku)
            if path_str.contains("/Android/data") || path_str.contains("/Android/obb") {
                continue;
            }

            if entry.file_type().is_dir() {
                let name = entry.file_name().to_string_lossy().to_string();
                if name == ".Trash" || name == ".trashes" {
                    let sz = dir_size_quick(entry.path(), cancel);
                    if sz > 0 {
                        let mtime = entry.metadata().map(|m| mtime_secs(&m)).unwrap_or(0);
                        out.push(CleanupCandidate {
                            path: path_str,
                            label: "Trash folder".into(),
                            category: CleanupCategory::TempJunk,
                            size_bytes: sz,
                            modified_epoch_secs: mtime,
                            risk: RiskTier::Safe,
                            auto_selected: true,
                            requires_shizuku: false,
                            reason: "Deleted items sitting in hidden trash folder.".into(),
                            is_dir: true,
                        });
                    }
                    continue;
                }
                if is_empty_dir_safe(entry.path()) {
                    dir_candidates.push(entry.path().to_path_buf());
                }
            } else if entry.file_type().is_file() {
                let ext = entry
                    .path()
                    .extension()
                    .and_then(|e| e.to_str())
                    .map(|e| e.to_ascii_lowercase())
                    .unwrap_or_default();
                if TEMP_EXTENSIONS.contains(&ext.as_str()) {
                    if let Ok(meta) = entry.metadata() {
                        let sz = meta.len();
                        let protected = is_protected_media_path(&path_str);
                        out.push(CleanupCandidate {
                            path: path_str,
                            label: entry.file_name().to_string_lossy().to_string(),
                            category: CleanupCategory::TempJunk,
                            size_bytes: sz,
                            modified_epoch_secs: mtime_secs(&meta),
                            risk: if protected {
                                RiskTier::Caution
                            } else {
                                RiskTier::Safe
                            },
                            auto_selected: !protected,
                            requires_shizuku: false,
                            reason: format!("Temporary/log leftover (.{}).", ext),
                            is_dir: false,
                        });
                    }
                }
            }
        }

        // Only emit empty dirs that don't contain .nomedia in parent chains
        for d in dir_candidates {
            let has_nomedia = d
                .parent()
                .map(|p| p.join(".nomedia").exists())
                .unwrap_or(false);
            if has_nomedia {
                continue;
            }
            let mtime = fs::metadata(&d).map(|m| mtime_secs(&m)).unwrap_or(0);
            out.push(CleanupCandidate {
                path: d.to_string_lossy().to_string(),
                label: d
                    .file_name()
                    .map(|n| n.to_string_lossy().to_string())
                    .unwrap_or_default(),
                category: CleanupCategory::EmptyDirs,
                size_bytes: 0,
                modified_epoch_secs: mtime,
                risk: RiskTier::Safe,
                auto_selected: false,
                requires_shizuku: false,
                reason: "Empty directory outside protected media folders.".into(),
                is_dir: true,
            });
        }

        // Orphan /Android/data and /Android/obb check when readable + package inventory provided
        if !installed_set.is_empty() {
            for sub in ["Android/data", "Android/obb"] {
                let base = root_path.join(sub);
                if let Ok(read_dir) = fs::read_dir(&base) {
                    for item in read_dir.flatten() {
                        if cancel.is_cancelled() {
                            break;
                        }
                        let name = item.file_name().to_string_lossy().to_string();
                        let lower = name.to_ascii_lowercase();
                        if !lower.contains('.') || installed_set.contains(&lower) {
                            continue;
                        }
                        let p = item.path();
                        let sz = dir_size_quick(&p, cancel);
                        let mtime = fs::metadata(&p).map(|m| mtime_secs(&m)).unwrap_or(0);
                        out.push(CleanupCandidate {
                            path: p.to_string_lossy().to_string(),
                            label: format!("Orphan: {}", name),
                            category: CleanupCategory::OrphanData,
                            size_bytes: sz,
                            modified_epoch_secs: mtime,
                            risk: RiskTier::Caution,
                            auto_selected: false,
                            requires_shizuku: true,
                            reason: format!(
                                "No installed app matches '{}'. Review before deleting.",
                                name
                            ),
                            is_dir: true,
                        });
                    }
                }
            }
        }
    }

    out.sort_by(|a, b| b.size_bytes.cmp(&a.size_bytes));
    out
}

#[cfg(test)]
mod tests {
    use super::*;
    use tempfile::tempdir;

    #[test]
    fn detects_temp_thumbnails_and_skips_protected_empty_dirs() {
        let dir = tempdir().unwrap();
        fs::create_dir_all(dir.path().join("DCIM/.thumbnails")).unwrap();
        fs::write(dir.path().join("DCIM/.thumbnails/t1"), vec![0u8; 200]).unwrap();
        fs::create_dir_all(dir.path().join("DCIM/Camera")).unwrap();
        fs::create_dir_all(dir.path().join("Download")).unwrap();
        fs::create_dir_all(dir.path().join("Recordings")).unwrap();
        fs::create_dir_all(dir.path().join("Android/media")).unwrap();
        fs::create_dir_all(dir.path().join("random_empty")).unwrap();
        fs::write(dir.path().join("cache.tmp"), vec![0u8; 100]).unwrap();
        fs::create_dir_all(dir.path().join("Android/data/com.uninstalled.app")).unwrap();
        fs::write(
            dir.path().join("Android/data/com.uninstalled.app/blob"),
            vec![0u8; 512],
        )
        .unwrap();

        let token = CancelToken::new();
        let candidates = scan_cleanup_candidates(
            &[dir.path().to_string_lossy().to_string()],
            &["com.kept.app".to_string()],
            &token,
        );
        assert!(candidates
            .iter()
            .any(|c| c.category == CleanupCategory::Thumbnails));
        assert!(candidates
            .iter()
            .any(|c| c.category == CleanupCategory::TempJunk && c.label == "cache.tmp"));
        assert!(candidates
            .iter()
            .any(|c| c.category == CleanupCategory::EmptyDirs && c.label == "random_empty"));
        assert!(!candidates
            .iter()
            .any(|c| c.category == CleanupCategory::EmptyDirs && c.label == "Camera"));
        assert!(!candidates
            .iter()
            .any(|c| c.category == CleanupCategory::EmptyDirs && c.label == "Download"));
        assert!(!candidates
            .iter()
            .any(|c| c.category == CleanupCategory::EmptyDirs && c.label == "Recordings"));
        assert!(!candidates
            .iter()
            .any(|c| c.category == CleanupCategory::EmptyDirs && c.label == "media"));
        assert!(candidates
            .iter()
            .any(|c| c.category == CleanupCategory::OrphanData));
    }
}
