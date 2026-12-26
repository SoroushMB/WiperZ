use crate::models::{now_epoch_secs, CleanupPlan, ExecutionFailure, ExecutionReport};
use crate::planner::{is_hard_blocked_path, is_within_approved_roots};
use std::fs;
use std::path::Path;

fn remove_path_no_follow(path: &Path) -> Result<(), std::io::Error> {
    let meta = fs::symlink_metadata(path)?;
    if meta.file_type().is_symlink() {
        return Err(std::io::Error::new(
            std::io::ErrorKind::PermissionDenied,
            "Refusing to follow or remove symlink target",
        ));
    }
    if meta.is_dir() {
        fs::remove_dir_all(path)
    } else {
        fs::remove_file(path)
    }
}

pub fn execute_cleanup_plan(plan: &CleanupPlan, approved_roots: &[String]) -> ExecutionReport {
    let now = now_epoch_secs();
    if plan.dry_run {
        return ExecutionReport {
            dry_run: true,
            executed: false,
            deleted_count: 0,
            failed_count: 0,
            reclaimed_bytes: 0,
            failures: Vec::new(),
            timestamp_epoch_secs: now,
        };
    }

    let mut deleted_count = 0u64;
    let mut reclaimed_bytes = 0u64;
    let mut failures = Vec::new();

    for item in &plan.items {
        if item.requires_shizuku {
            // Handled via Shizuku UserService bridge on Android side.
            continue;
        }
        if is_hard_blocked_path(&item.path) || !is_within_approved_roots(&item.path, approved_roots)
        {
            failures.push(ExecutionFailure {
                path: item.path.clone(),
                error: "Rejected by root boundary guardrail.".into(),
            });
            continue;
        }
        let target = Path::new(&item.path);
        match remove_path_no_follow(target) {
            Ok(()) => {
                deleted_count += 1;
                reclaimed_bytes = reclaimed_bytes.saturating_add(item.size_bytes);
            }
            Err(e) => {
                failures.push(ExecutionFailure {
                    path: item.path.clone(),
                    error: e.to_string(),
                });
            }
        }
    }

    ExecutionReport {
        dry_run: false,
        executed: true,
        deleted_count,
        failed_count: failures.len() as u64,
        reclaimed_bytes,
        failures,
        timestamp_epoch_secs: now,
    }
}

#[cfg(test)]
mod tests {
    use super::*;
    use crate::models::{AccessMode, CleanupCandidate, CleanupCategory, RiskTier};
    use tempfile::tempdir;

    #[test]
    fn dry_run_never_mutates_filesystem() {
        let dir = tempdir().unwrap();
        let file = dir.path().join("sample.tmp");
        fs::write(&file, vec![0u8; 512]).unwrap();

        let plan = CleanupPlan {
            dry_run: true,
            mode: AccessMode::Normal,
            items: vec![CleanupCandidate {
                path: file.to_string_lossy().to_string(),
                label: "sample.tmp".into(),
                category: CleanupCategory::TempJunk,
                size_bytes: 512,
                modified_epoch_secs: 0,
                risk: RiskTier::Safe,
                auto_selected: true,
                requires_shizuku: false,
                reason: "tmp".into(),
                is_dir: false,
            }],
            skipped: Vec::new(),
            total_bytes: 512,
            safe_count: 1,
            caution_count: 0,
            critical_count: 0,
        };

        let report = execute_cleanup_plan(&plan, &[dir.path().to_string_lossy().to_string()]);
        assert!(report.dry_run);
        assert!(!report.executed);
        assert!(file.exists());
    }

    #[test]
    fn real_execution_deletes_within_approved_root() {
        let dir = tempdir().unwrap();
        let file = dir.path().join("sample.tmp");
        fs::write(&file, vec![0u8; 512]).unwrap();

        let plan = CleanupPlan {
            dry_run: false,
            mode: AccessMode::Normal,
            items: vec![CleanupCandidate {
                path: file.to_string_lossy().to_string(),
                label: "sample.tmp".into(),
                category: CleanupCategory::TempJunk,
                size_bytes: 512,
                modified_epoch_secs: 0,
                risk: RiskTier::Safe,
                auto_selected: true,
                requires_shizuku: false,
                reason: "tmp".into(),
                is_dir: false,
            }],
            skipped: Vec::new(),
            total_bytes: 512,
            safe_count: 1,
            caution_count: 0,
            critical_count: 0,
        };

        let report = execute_cleanup_plan(&plan, &[dir.path().to_string_lossy().to_string()]);
        assert!(report.executed);
        assert_eq!(report.deleted_count, 1);
        assert_eq!(report.reclaimed_bytes, 512);
        assert!(!file.exists());
    }
}
