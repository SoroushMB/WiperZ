use crate::models::{WhitelistRule, WiperZError};
use globset::{Glob, GlobSet, GlobSetBuilder};
use std::fs;
use std::path::Path;

pub struct WhitelistMatcher {
    exact_paths: Vec<String>,
    glob_set: GlobSet,
    raw_rules: Vec<WhitelistRule>,
}

impl WhitelistMatcher {
    pub fn from_rules(rules: Vec<WhitelistRule>) -> Result<Self, WiperZError> {
        let mut exact_paths = Vec::new();
        let mut builder = GlobSetBuilder::new();
        for rule in &rules {
            let trimmed = rule.pattern.trim();
            if trimmed.is_empty() {
                continue;
            }
            if rule.is_glob {
                let glob = Glob::new(trimmed).map_err(|e| WiperZError::InvalidInput {
                    detail: format!("Invalid glob '{}': {}", trimmed, e),
                })?;
                builder.add(glob);
            } else {
                exact_paths.push(trimmed.trim_end_matches('/').to_string());
            }
        }
        let glob_set = builder.build().map_err(|e| WiperZError::InvalidInput {
            detail: format!("Failed to compile globset: {}", e),
        })?;
        Ok(Self {
            exact_paths,
            glob_set,
            raw_rules: rules,
        })
    }

    pub fn is_protected(&self, path: &str) -> bool {
        let normalized = path.trim_end_matches('/');
        for exact in &self.exact_paths {
            if normalized == exact || normalized.starts_with(&format!("{}/", exact)) {
                return true;
            }
        }
        self.glob_set.is_match(normalized)
    }

    pub fn rules(&self) -> &[WhitelistRule] {
        &self.raw_rules
    }
}

pub fn load_whitelist_rules(store_path: &str) -> Result<Vec<WhitelistRule>, WiperZError> {
    let p = Path::new(store_path);
    if !p.exists() {
        return Ok(Vec::new());
    }
    let content = fs::read_to_string(p).map_err(|e| WiperZError::Io {
        detail: format!("Failed to read whitelist: {}", e),
    })?;
    if content.trim().is_empty() {
        return Ok(Vec::new());
    }
    serde_json::from_str(&content).map_err(|e| WiperZError::Serialization {
        detail: format!("Invalid whitelist JSON: {}", e),
    })
}

pub fn save_whitelist_rules(store_path: &str, rules: &[WhitelistRule]) -> Result<(), WiperZError> {
    let p = Path::new(store_path);
    if let Some(parent) = p.parent() {
        fs::create_dir_all(parent).map_err(|e| WiperZError::Io {
            detail: format!("Failed to create whitelist dir: {}", e),
        })?;
    }
    let json = serde_json::to_string_pretty(rules).map_err(|e| WiperZError::Serialization {
        detail: format!("Failed to encode whitelist: {}", e),
    })?;
    fs::write(p, json).map_err(|e| WiperZError::Io {
        detail: format!("Failed to write whitelist: {}", e),
    })
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn matches_exact_subtree_and_glob() {
        let matcher = WhitelistMatcher::from_rules(vec![
            WhitelistRule {
                pattern: "/storage/emulated/0/KeepMe/".into(),
                is_glob: false,
                note: "user".into(),
            },
            WhitelistRule {
                pattern: "**/*.nomedia".into(),
                is_glob: true,
                note: "media guard".into(),
            },
        ])
        .unwrap();

        assert!(matcher.is_protected("/storage/emulated/0/KeepMe"));
        assert!(matcher.is_protected("/storage/emulated/0/KeepMe/nested/file.txt"));
        assert!(!matcher.is_protected("/storage/emulated/0/KeepMeNot/file.txt"));
        assert!(matcher.is_protected("/storage/emulated/0/foo/.nomedia"));
    }
}
