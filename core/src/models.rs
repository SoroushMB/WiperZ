use serde::{Deserialize, Serialize};
use std::sync::atomic::{AtomicBool, Ordering};
use std::sync::Arc;

#[derive(Debug, Clone, Copy, PartialEq, Eq, Serialize, Deserialize, uniffi::Enum)]
pub enum AccessMode {
    Normal,
    FullShizuku,
}

#[derive(Debug, Clone, Copy, PartialEq, Eq, Serialize, Deserialize, uniffi::Enum)]
pub enum RiskTier {
    Safe,
    Caution,
    Critical,
}

#[derive(Debug, Clone, Copy, PartialEq, Eq, Serialize, Deserialize, uniffi::Enum)]
pub enum CleanupCategory {
    TempJunk,
    Thumbnails,
    EmptyDirs,
    OrphanData,
    Installers,
    PurgeArtifacts,
    AppCache,
    CustomManual,
}

#[derive(Debug, Clone, Copy, PartialEq, Eq, Hash, Serialize, Deserialize, uniffi::Enum)]
pub enum FileKind {
    Images,
    Video,
    Audio,
    Documents,
    Archives,
    Apks,
    CodeBuild,
    Other,
}

#[derive(Debug, Clone, Copy, PartialEq, Eq, Serialize, Deserialize, uniffi::Enum)]
pub enum PrivilegedOpKind {
    ListEntries,
    StatPath,
    OpenRead,
    DeleteScopedPath,
    ClearAppCache,
    TrimCaches,
    UninstallPackage,
    InstallExistingPackage,
    CompilePackage,
    RunBgDexopt,
    ForceStopPackage,
}

#[derive(Debug, Clone, Serialize, Deserialize, uniffi::Record)]
pub struct DirEntryInfo {
    pub path: String,
    pub name: String,
    pub is_dir: bool,
    pub size_bytes: u64,
    pub modified_epoch_secs: u64,
    pub child_count: u64,
    pub file_kind: FileKind,
}

#[derive(Debug, Clone, Serialize, Deserialize, uniffi::Record)]
pub struct CategoryBucket {
    pub kind: FileKind,
    pub bytes: u64,
    pub count: u64,
}

#[derive(Debug, Clone, Serialize, Deserialize, uniffi::Record)]
pub struct DirSummary {
    pub root: String,
    pub total_bytes: u64,
    pub total_files: u64,
    pub total_dirs: u64,
    pub top_children: Vec<DirEntryInfo>,
    pub category_breakdown: Vec<CategoryBucket>,
    pub cancelled: bool,
    pub errors: u64,
}

#[derive(Debug, Clone, Serialize, Deserialize, uniffi::Record)]
pub struct LargeFileEntry {
    pub path: String,
    pub name: String,
    pub size_bytes: u64,
    pub modified_epoch_secs: u64,
    pub file_kind: FileKind,
}

#[derive(Debug, Clone, Serialize, Deserialize, uniffi::Record)]
pub struct DuplicateGroup {
    pub hash_hex: String,
    pub size_bytes: u64,
    pub reclaimable_bytes: u64,
    pub paths: Vec<String>,
}

#[derive(Debug, Clone, Serialize, Deserialize, uniffi::Record)]
pub struct CleanupCandidate {
    pub path: String,
    pub label: String,
    pub category: CleanupCategory,
    pub size_bytes: u64,
    pub modified_epoch_secs: u64,
    pub risk: RiskTier,
    pub auto_selected: bool,
    pub requires_shizuku: bool,
    pub reason: String,
    pub is_dir: bool,
}

#[derive(Debug, Clone, Serialize, Deserialize, uniffi::Record)]
pub struct SkippedItem {
    pub path: String,
    pub reason: String,
}

#[derive(Debug, Clone, Serialize, Deserialize, uniffi::Record)]
pub struct CleanupPlan {
    pub dry_run: bool,
    pub mode: AccessMode,
    pub items: Vec<CleanupCandidate>,
    pub skipped: Vec<SkippedItem>,
    pub total_bytes: u64,
    pub safe_count: u64,
    pub caution_count: u64,
    pub critical_count: u64,
}

#[derive(Debug, Clone, Serialize, Deserialize, uniffi::Record)]
pub struct ExecutionFailure {
    pub path: String,
    pub error: String,
}

#[derive(Debug, Clone, Serialize, Deserialize, uniffi::Record)]
pub struct ExecutionReport {
    pub dry_run: bool,
    pub executed: bool,
    pub deleted_count: u64,
    pub failed_count: u64,
    pub reclaimed_bytes: u64,
    pub failures: Vec<ExecutionFailure>,
    pub timestamp_epoch_secs: u64,
}

#[derive(Debug, Clone, Serialize, Deserialize, uniffi::Record)]
pub struct RestoreRecord {
    pub package_name: String,
    pub app_label: String,
    pub was_system_app: bool,
    pub restored: bool,
}

#[derive(Debug, Clone, Serialize, Deserialize, uniffi::Record)]
pub struct HistoryEntry {
    pub id: String,
    pub timestamp_epoch_secs: u64,
    pub action: String,
    pub mode: AccessMode,
    pub item_count: u64,
    pub failed_count: u64,
    pub reclaimed_bytes: u64,
    pub notes: String,
    pub restore: Option<RestoreRecord>,
}

#[derive(Debug, Clone, Serialize, Deserialize, uniffi::Record)]
pub struct HistorySummary {
    pub total_reclaimed_bytes: u64,
    pub total_actions: u64,
    pub total_items_removed: u64,
    pub entries: Vec<HistoryEntry>,
}

#[derive(Debug, Clone, Serialize, Deserialize, uniffi::Record)]
pub struct PackageRiskInfo {
    pub package_name: String,
    pub risk: RiskTier,
    pub reason: String,
    pub requires_double_confirm: bool,
}

#[derive(Debug, Clone, Serialize, Deserialize, uniffi::Record)]
pub struct PrivilegedOp {
    pub kind: PrivilegedOpKind,
    pub target: String,
    pub extra: String,
    pub numeric_arg: u64,
}

#[derive(Debug, Clone, Serialize, Deserialize, uniffi::Record)]
pub struct WhitelistRule {
    pub pattern: String,
    pub is_glob: bool,
    pub note: String,
}

#[derive(Debug, thiserror::Error, uniffi::Error)]
pub enum WiperZError {
    #[error("Invalid input: {detail}")]
    InvalidInput { detail: String },
    #[error("Security guardrail rejected target: {detail}")]
    GuardrailRejected { detail: String },
    #[error("IO failure: {detail}")]
    Io { detail: String },
    #[error("Serialization failure: {detail}")]
    Serialization { detail: String },
}

#[derive(uniffi::Object)]
pub struct CancelToken {
    flag: Arc<AtomicBool>,
}

#[uniffi::export]
impl CancelToken {
    #[uniffi::constructor]
    pub fn new() -> Arc<Self> {
        Arc::new(Self {
            flag: Arc::new(AtomicBool::new(false)),
        })
    }

    pub fn cancel(&self) {
        self.flag.store(true, Ordering::SeqCst);
    }

    pub fn reset(&self) {
        self.flag.store(false, Ordering::SeqCst);
    }

    pub fn is_cancelled(&self) -> bool {
        self.flag.load(Ordering::Relaxed)
    }
}

impl Default for CancelToken {
    fn default() -> Self {
        Self {
            flag: Arc::new(AtomicBool::new(false)),
        }
    }
}

pub fn now_epoch_secs() -> u64 {
    std::time::SystemTime::now()
        .duration_since(std::time::UNIX_EPOCH)
        .map(|d| d.as_secs())
        .unwrap_or(0)
}
