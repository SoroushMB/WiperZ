pub mod dedup;
pub mod executor;
pub mod history;
pub mod installers;
pub mod models;
pub mod planner;
pub mod purge;
pub mod rules;
pub mod scanner;
pub mod shizuku_plan;
pub mod whitelist;

use models::{
    AccessMode, CancelToken, CleanupCandidate, CleanupPlan, DirEntryInfo, DirSummary,
    DuplicateGroup, ExecutionReport, HistoryEntry, HistorySummary, LargeFileEntry, PackageRiskInfo,
    PrivilegedOp, PrivilegedOpKind, WhitelistRule, WiperZError,
};
use std::sync::Arc;

uniffi::setup_scaffolding!();

#[uniffi::export]
pub fn core_version() -> String {
    env!("CARGO_PKG_VERSION").to_string()
}

#[uniffi::export]
pub fn analyze_directory(root: String, top_n: u32, cancel: Arc<CancelToken>) -> DirSummary {
    scanner::analyze_directory(&root, top_n as usize, &cancel)
}

#[uniffi::export]
pub fn aggregate_virtual_entries(root: String, entries: Vec<DirEntryInfo>) -> DirSummary {
    scanner::aggregate_virtual_entries(&root, entries)
}

#[uniffi::export]
pub fn find_large_files(
    roots: Vec<String>,
    min_bytes: u64,
    limit: u32,
    cancel: Arc<CancelToken>,
) -> Vec<LargeFileEntry> {
    scanner::find_large_files(&roots, min_bytes, limit as usize, &cancel)
}

#[uniffi::export]
pub fn find_duplicates(
    roots: Vec<String>,
    min_bytes: u64,
    max_groups: u32,
    cancel: Arc<CancelToken>,
) -> Vec<DuplicateGroup> {
    dedup::find_duplicates(&roots, min_bytes, max_groups as usize, &cancel)
}

#[uniffi::export]
pub fn scan_cleanup_candidates(
    roots: Vec<String>,
    installed_packages: Vec<String>,
    cancel: Arc<CancelToken>,
) -> Vec<CleanupCandidate> {
    rules::scan_cleanup_candidates(&roots, &installed_packages, &cancel)
}

#[uniffi::export]
pub fn scan_purge_targets(
    roots: Vec<String>,
    max_age_days: u64,
    include_dev_artifacts: bool,
    cancel: Arc<CancelToken>,
) -> Vec<CleanupCandidate> {
    purge::scan_purge_targets(&roots, max_age_days, include_dev_artifacts, &cancel)
}

#[uniffi::export]
pub fn scan_installers(roots: Vec<String>, cancel: Arc<CancelToken>) -> Vec<CleanupCandidate> {
    installers::scan_installers(&roots, &cancel)
}

#[uniffi::export]
pub fn build_cleanup_plan(
    candidates: Vec<CleanupCandidate>,
    selected_paths: Vec<String>,
    whitelist_rules: Vec<WhitelistRule>,
    mode: AccessMode,
    dry_run: bool,
) -> CleanupPlan {
    planner::build_cleanup_plan(candidates, selected_paths, whitelist_rules, mode, dry_run)
}

#[uniffi::export]
pub fn execute_cleanup_plan(plan: CleanupPlan, approved_roots: Vec<String>) -> ExecutionReport {
    executor::execute_cleanup_plan(&plan, &approved_roots)
}

#[uniffi::export]
pub fn load_whitelist(store_path: String) -> Result<Vec<WhitelistRule>, WiperZError> {
    whitelist::load_whitelist_rules(&store_path)
}

#[uniffi::export]
pub fn save_whitelist(store_path: String, rules: Vec<WhitelistRule>) -> Result<(), WiperZError> {
    whitelist::save_whitelist_rules(&store_path, &rules)
}

#[uniffi::export]
pub fn append_history(store_path: String, entry: HistoryEntry) -> Result<(), WiperZError> {
    history::append_history_entry(&store_path, &entry)
}

#[uniffi::export]
pub fn load_history(store_path: String) -> Result<HistorySummary, WiperZError> {
    history::load_history_summary(&store_path)
}

#[uniffi::export]
pub fn mark_package_restored(store_path: String, package_name: String) -> Result<(), WiperZError> {
    history::mark_package_restored(&store_path, &package_name)
}

#[uniffi::export]
pub fn export_history_json(store_path: String) -> Result<String, WiperZError> {
    history::export_history_json(&store_path)
}

#[uniffi::export]
pub fn classify_package_risk(
    package_name: String,
    is_system_app: bool,
    active_launcher_pkg: String,
) -> PackageRiskInfo {
    shizuku_plan::classify_package_risk(&package_name, is_system_app, &active_launcher_pkg)
}

#[uniffi::export]
pub fn build_privileged_op(
    kind: PrivilegedOpKind,
    target: String,
    extra: String,
    numeric_arg: u64,
) -> Result<PrivilegedOp, WiperZError> {
    shizuku_plan::build_privileged_op(kind, &target, &extra, numeric_arg)
}

#[uniffi::export]
pub fn format_bytes(bytes: u64) -> String {
    const UNITS: &[&str] = &["B", "KB", "MB", "GB", "TB"];
    let mut val = bytes as f64;
    let mut idx = 0;
    while val >= 1024.0 && idx < UNITS.len() - 1 {
        val /= 1024.0;
        idx += 1;
    }
    if idx == 0 {
        format!("{} B", bytes)
    } else {
        format!("{:.1} {}", val, UNITS[idx])
    }
}
