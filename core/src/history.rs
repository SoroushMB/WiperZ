use crate::models::{HistoryEntry, HistorySummary, WiperZError};
use std::fs::{self, OpenOptions};
use std::io::{BufRead, BufReader, Write};
use std::path::Path;

pub fn append_history_entry(store_path: &str, entry: &HistoryEntry) -> Result<(), WiperZError> {
    let p = Path::new(store_path);
    if let Some(parent) = p.parent() {
        fs::create_dir_all(parent).map_err(|e| WiperZError::Io {
            detail: format!("Failed to create history dir: {}", e),
        })?;
    }
    let mut file = OpenOptions::new()
        .create(true)
        .append(true)
        .open(p)
        .map_err(|e| WiperZError::Io {
            detail: format!("Failed to open history ledger: {}", e),
        })?;
    let line = serde_json::to_string(entry).map_err(|e| WiperZError::Serialization {
        detail: format!("Failed to serialize history entry: {}", e),
    })?;
    writeln!(file, "{}", line).map_err(|e| WiperZError::Io {
        detail: format!("Failed to append history entry: {}", e),
    })
}

pub fn load_history_summary(store_path: &str) -> Result<HistorySummary, WiperZError> {
    let p = Path::new(store_path);
    if !p.exists() {
        return Ok(HistorySummary {
            total_reclaimed_bytes: 0,
            total_actions: 0,
            total_items_removed: 0,
            entries: Vec::new(),
        });
    }
    let file = fs::File::open(p).map_err(|e| WiperZError::Io {
        detail: format!("Failed to read history ledger: {}", e),
    })?;
    let reader = BufReader::new(file);
    let mut entries = Vec::new();
    let mut total_reclaimed = 0u64;
    let mut total_items = 0u64;

    for line in reader.lines().map_while(Result::ok) {
        let trimmed = line.trim();
        if trimmed.is_empty() {
            continue;
        }
        if let Ok(entry) = serde_json::from_str::<HistoryEntry>(trimmed) {
            total_reclaimed = total_reclaimed.saturating_add(entry.reclaimed_bytes);
            total_items = total_items.saturating_add(entry.item_count);
            entries.push(entry);
        }
    }
    entries.sort_by(|a, b| b.timestamp_epoch_secs.cmp(&a.timestamp_epoch_secs));
    Ok(HistorySummary {
        total_reclaimed_bytes: total_reclaimed,
        total_actions: entries.len() as u64,
        total_items_removed: total_items,
        entries,
    })
}

pub fn mark_package_restored(store_path: &str, package_name: &str) -> Result<(), WiperZError> {
    let mut summary = load_history_summary(store_path)?;
    for entry in &mut summary.entries {
        if let Some(ref mut restore) = entry.restore {
            if restore.package_name == package_name {
                restore.restored = true;
            }
        }
    }
    let mut out = String::new();
    for entry in summary.entries.iter().rev() {
        let line = serde_json::to_string(entry).map_err(|e| WiperZError::Serialization {
            detail: e.to_string(),
        })?;
        out.push_str(&line);
        out.push('\n');
    }
    fs::write(store_path, out).map_err(|e| WiperZError::Io {
        detail: format!("Failed to update history ledger: {}", e),
    })
}

pub fn export_history_json(store_path: &str) -> Result<String, WiperZError> {
    let summary = load_history_summary(store_path)?;
    serde_json::to_string_pretty(&summary).map_err(|e| WiperZError::Serialization {
        detail: format!("Failed to export history JSON: {}", e),
    })
}

#[cfg(test)]
mod tests {
    use super::*;
    use crate::models::{AccessMode, RestoreRecord};
    use tempfile::tempdir;

    #[test]
    fn appends_loads_marks_restored_and_exports_json() {
        let dir = tempdir().unwrap();
        let path = dir.path().join("history.jsonl");
        let ps = path.to_string_lossy().to_string();

        append_history_entry(
            &ps,
            &HistoryEntry {
                id: "1".into(),
                timestamp_epoch_secs: 100,
                action: "Clean".into(),
                mode: AccessMode::Normal,
                item_count: 3,
                failed_count: 0,
                reclaimed_bytes: 2048,
                notes: "temp".into(),
                restore: None,
            },
        )
        .unwrap();
        append_history_entry(
            &ps,
            &HistoryEntry {
                id: "2".into(),
                timestamp_epoch_secs: 200,
                action: "Uninstall".into(),
                mode: AccessMode::FullShizuku,
                item_count: 1,
                failed_count: 0,
                reclaimed_bytes: 512,
                notes: "bloat".into(),
                restore: Some(RestoreRecord {
                    package_name: "com.oem.bloat".into(),
                    app_label: "OEM Bloat".into(),
                    was_system_app: true,
                    restored: false,
                }),
            },
        )
        .unwrap();

        mark_package_restored(&ps, "com.oem.bloat").unwrap();
        let summary = load_history_summary(&ps).unwrap();
        assert_eq!(summary.total_reclaimed_bytes, 2560);
        assert_eq!(summary.total_actions, 2);
        assert!(summary.entries[0].restore.as_ref().unwrap().restored);

        let exported = export_history_json(&ps).unwrap();
        assert!(exported.contains("\"total_reclaimed_bytes\": 2560"));
    }
}
