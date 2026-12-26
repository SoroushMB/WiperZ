use crate::models::{CancelToken, CleanupCandidate, CleanupCategory, RiskTier};
use crate::scanner::mtime_secs;
use std::path::Path;
use std::sync::Arc;
use walkdir::WalkDir;

const INSTALLER_EXTENSIONS: &[&str] = &["apk", "apkm", "xapk", "apks"];

pub fn scan_installers(roots: &[String], cancel: &Arc<CancelToken>) -> Vec<CleanupCandidate> {
    let mut out = Vec::new();
    for root in roots {
        if cancel.is_cancelled() {
            break;
        }
        let root_path = Path::new(root);
        if !root_path.exists() {
            continue;
        }
        for entry_res in WalkDir::new(root_path)
            .follow_links(false)
            .max_depth(5)
            .into_iter()
        {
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
            let ext = entry
                .path()
                .extension()
                .and_then(|e| e.to_str())
                .map(|e| e.to_ascii_lowercase())
                .unwrap_or_default();
            if !INSTALLER_EXTENSIONS.contains(&ext.as_str()) {
                continue;
            }
            if let Ok(meta) = entry.metadata() {
                let name = entry.file_name().to_string_lossy().to_string();
                out.push(CleanupCandidate {
                    path: entry.path().to_string_lossy().to_string(),
                    label: name,
                    category: CleanupCategory::Installers,
                    size_bytes: meta.len(),
                    modified_epoch_secs: mtime_secs(&meta),
                    risk: RiskTier::Safe,
                    auto_selected: false,
                    requires_shizuku: false,
                    reason: format!("Installer package (.{}).", ext),
                    is_dir: false,
                });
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
    fn finds_apk_and_bundle_installers() {
        let dir = tempdir().unwrap();
        fs::write(dir.path().join("app.apk"), vec![1u8; 1024]).unwrap();
        fs::write(dir.path().join("split.apks"), vec![2u8; 2048]).unwrap();
        fs::write(dir.path().join("photo.jpg"), vec![3u8; 512]).unwrap();

        let token = CancelToken::new();
        let res = scan_installers(&[dir.path().to_string_lossy().to_string()], &token);
        assert_eq!(res.len(), 2);
        assert_eq!(res[0].label, "split.apks");
        assert_eq!(res[1].label, "app.apk");
    }
}
