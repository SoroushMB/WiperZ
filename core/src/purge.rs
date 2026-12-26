use crate::models::{now_epoch_secs, CancelToken, CleanupCandidate, CleanupCategory, RiskTier};
use crate::scanner::mtime_secs;
use std::path::Path;
use std::sync::Arc;
use walkdir::WalkDir;

const DEFAULT_ARTIFACT_DIRS: &[&str] = &[
    "node_modules",
    "target",
    ".gradle",
    "build",
    "__pycache__",
    ".dart_tool",
    ".pytest_cache",
    "DerivedData",
    ".next",
];

fn dir_size(path: &Path, cancel: &Arc<CancelToken>) -> u64 {
    let mut total = 0u64;
    for e in WalkDir::new(path).follow_links(false).into_iter().flatten() {
        if cancel.is_cancelled() {
            break;
        }
        if e.file_type().is_file() {
            if let Ok(m) = e.metadata() {
                total = total.saturating_add(m.len());
            }
        }
    }
    total
}

pub fn scan_purge_targets(
    roots: &[String],
    max_age_days: u64,
    include_dev_artifacts: bool,
    cancel: &Arc<CancelToken>,
) -> Vec<CleanupCandidate> {
    let now = now_epoch_secs();
    let age_cutoff_secs = max_age_days.saturating_mul(86_400);
    let mut out = Vec::new();

    for root in roots {
        if cancel.is_cancelled() {
            break;
        }
        let root_path = Path::new(root);
        if !root_path.exists() {
            continue;
        }

        let mut iter = WalkDir::new(root_path).follow_links(false).max_depth(6).into_iter();
        while let Some(Ok(entry)) = iter.next() {
            if cancel.is_cancelled() {
                break;
            }
            if entry.depth() == 0 {
                continue;
            }
            let name = entry.file_name().to_string_lossy().to_string();
            let path = entry.path();
            if entry.file_type().is_dir()
                && include_dev_artifacts
                && DEFAULT_ARTIFACT_DIRS.contains(&name.as_str())
            {
                let meta = match entry.metadata() {
                    Ok(m) => m,
                    Err(_) => {
                        iter.skip_current_dir();
                        continue;
                    }
                };
                let mtime = mtime_secs(&meta);
                let old_enough = age_cutoff_secs == 0 || now.saturating_sub(mtime) >= age_cutoff_secs;
                if old_enough {
                    let sz = dir_size(path, cancel);
                    out.push(CleanupCandidate {
                        path: path.to_string_lossy().to_string(),
                        label: format!("Build artifact: {}", name),
                        category: CleanupCategory::PurgeArtifacts,
                        size_bytes: sz,
                        modified_epoch_secs: mtime,
                        risk: RiskTier::Caution,
                        auto_selected: false,
                        requires_shizuku: false,
                        reason: format!("Rebuildable artifact folder ({}).", name),
                        is_dir: true,
                    });
                }
                iter.skip_current_dir();
            } else if entry.file_type().is_file() && age_cutoff_secs > 0 {
                if let Ok(meta) = entry.metadata() {
                    let mtime = mtime_secs(&meta);
                    if now.saturating_sub(mtime) >= age_cutoff_secs {
                        out.push(CleanupCandidate {
                            path: path.to_string_lossy().to_string(),
                            label: name,
                            category: CleanupCategory::PurgeArtifacts,
                            size_bytes: meta.len(),
                            modified_epoch_secs: mtime,
                            risk: RiskTier::Caution,
                            auto_selected: false,
                            requires_shizuku: false,
                            reason: format!("Older than {} days.", max_age_days),
                            is_dir: false,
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
    use std::fs;
    use tempfile::tempdir;

    #[test]
    fn finds_dev_artifacts_and_skips_descending_inside() {
        let dir = tempdir().unwrap();
        fs::create_dir_all(dir.path().join("app/node_modules/pkg/build")).unwrap();
        fs::write(
            dir.path().join("app/node_modules/pkg/index.js"),
            vec![0u8; 300],
        )
        .unwrap();

        let token = CancelToken::new();
        let res = scan_purge_targets(&[dir.path().to_string_lossy().to_string()], 0, true, &token);
        assert_eq!(res.len(), 1);
        assert_eq!(res[0].size_bytes, 300);
        assert!(res[0].label.contains("node_modules"));
    }
}
