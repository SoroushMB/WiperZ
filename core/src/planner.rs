use crate::models::{
    AccessMode, CleanupCandidate, CleanupPlan, RiskTier, SkippedItem, WhitelistRule,
};
use crate::whitelist::WhitelistMatcher;
use std::path::Path;

const HARD_BLOCKED_PREFIXES: &[&str] = &[
    "/system",
    "/vendor",
    "/product",
    "/apex",
    "/odm",
    "/proc",
    "/sys",
    "/dev",
    "/boot",
];

pub fn is_hard_blocked_path(path: &str) -> bool {
    let trimmed = path.trim_end_matches('/');
    if trimmed.is_empty() || trimmed == "/" {
        return true;
    }
    HARD_BLOCKED_PREFIXES
        .iter()
        .any(|p| trimmed == *p || trimmed.starts_with(&format!("{}/", p)))
}

pub fn is_within_approved_roots(path: &str, approved_roots: &[String]) -> bool {
    let canon_target = match std::fs::canonicalize(path) {
        Ok(p) => p,
        Err(_) => return false,
    };
    let target_str = canon_target.to_string_lossy().to_string();
    if is_hard_blocked_path(&target_str) {
        return false;
    }
    for root in approved_roots {
        if let Ok(canon_root) = std::fs::canonicalize(root) {
            if canon_target.starts_with(&canon_root) && canon_target != canon_root {
                return true;
            }
        }
    }
    false
}

pub fn build_cleanup_plan(
    candidates: Vec<CleanupCandidate>,
    selected_paths: Vec<String>,
    whitelist_rules: Vec<WhitelistRule>,
    mode: AccessMode,
    dry_run: bool,
) -> CleanupPlan {
    let matcher = WhitelistMatcher::from_rules(whitelist_rules).ok();
    let selected_set: std::collections::HashSet<String> = selected_paths.into_iter().collect();

    let mut items = Vec::new();
    let mut skipped = Vec::new();
    let mut total_bytes = 0u64;
    let mut safe_count = 0u64;
    let mut caution_count = 0u64;
    let mut critical_count = 0u64;

    for cand in candidates {
        if !selected_set.contains(&cand.path) {
            continue;
        }
        if is_hard_blocked_path(&cand.path) {
            skipped.push(SkippedItem {
                path: cand.path,
                reason: "Read-only/protected OS partition.".into(),
            });
            continue;
        }
        if cand.path.split('/').any(|s| s == "..") {
            skipped.push(SkippedItem {
                path: cand.path,
                reason: "Path traversal rejected.".into(),
            });
            continue;
        }
        if let Some(m) = &matcher {
            if m.is_protected(&cand.path) {
                skipped.push(SkippedItem {
                    path: cand.path,
                    reason: "Protected by your whitelist.".into(),
                });
                continue;
            }
        }
        if cand.requires_shizuku && mode != AccessMode::FullShizuku {
            skipped.push(SkippedItem {
                path: cand.path,
                reason: "Requires Full (Shizuku) mode.".into(),
            });
            continue;
        }
        if Path::new(&cand.path)
            .symlink_metadata()
            .map(|m| m.file_type().is_symlink())
            .unwrap_or(false)
        {
            skipped.push(SkippedItem {
                path: cand.path,
                reason: "Symlink skipped for safety.".into(),
            });
            continue;
        }

        total_bytes = total_bytes.saturating_add(cand.size_bytes);
        match cand.risk {
            RiskTier::Safe => safe_count += 1,
            RiskTier::Caution => caution_count += 1,
            RiskTier::Critical => critical_count += 1,
        }
        items.push(cand);
    }

    CleanupPlan {
        dry_run,
        mode,
        items,
        skipped,
        total_bytes,
        safe_count,
        caution_count,
        critical_count,
    }
}

#[cfg(test)]
mod tests {
    use super::*;
    use crate::models::CleanupCategory;
    use std::fs;
    use tempfile::tempdir;

    #[test]
    fn skips_whitelisted_and_shizuku_items_in_normal_mode() {
        let dir = tempdir().unwrap();
        let keep = dir.path().join("keep.tmp");
        let drop = dir.path().join("drop.tmp");
        fs::write(&keep, vec![0u8; 100]).unwrap();
        fs::write(&drop, vec![0u8; 250]).unwrap();

        let keep_s = keep.to_string_lossy().to_string();
        let drop_s = drop.to_string_lossy().to_string();
        let shizuku_s = "/storage/emulated/0/Android/data/com.old/cache".to_string();

        let cands = vec![
            CleanupCandidate {
                path: keep_s.clone(),
                label: "keep".into(),
                category: CleanupCategory::TempJunk,
                size_bytes: 100,
                modified_epoch_secs: 0,
                risk: RiskTier::Safe,
                auto_selected: true,
                requires_shizuku: false,
                reason: "tmp".into(),
                is_dir: false,
            },
            CleanupCandidate {
                path: drop_s.clone(),
                label: "drop".into(),
                category: CleanupCategory::TempJunk,
                size_bytes: 250,
                modified_epoch_secs: 0,
                risk: RiskTier::Safe,
                auto_selected: true,
                requires_shizuku: false,
                reason: "tmp".into(),
                is_dir: false,
            },
            CleanupCandidate {
                path: shizuku_s.clone(),
                label: "orphan".into(),
                category: CleanupCategory::OrphanData,
                size_bytes: 999,
                modified_epoch_secs: 0,
                risk: RiskTier::Caution,
                auto_selected: false,
                requires_shizuku: true,
                reason: "orphan".into(),
                is_dir: true,
            },
        ];

        let plan = build_cleanup_plan(
            cands,
            vec![keep_s.clone(), drop_s.clone(), shizuku_s],
            vec![WhitelistRule {
                pattern: keep_s,
                is_glob: false,
                note: "protect".into(),
            }],
            AccessMode::Normal,
            true,
        );

        assert!(plan.dry_run);
        assert_eq!(plan.items.len(), 1);
        assert_eq!(plan.items[0].path, drop_s);
        assert_eq!(plan.total_bytes, 250);
        assert_eq!(plan.skipped.len(), 2);
    }
}
