use crate::models::{PackageRiskInfo, PrivilegedOp, PrivilegedOpKind, RiskTier, WiperZError};

const CRITICAL_EXACT_PACKAGES: &[&str] = &[
    "android",
    "com.android.systemui",
    "com.android.settings",
    "com.android.shell",
    "com.android.phone",
    "com.android.packageinstaller",
    "com.google.android.packageinstaller",
    "com.android.permissioncontroller",
    "com.google.android.permissioncontroller",
    "com.android.webview",
    "com.google.android.webview",
    "com.android.keychain",
    "com.android.inputdevices",
    "com.android.localtransport",
    "com.android.certinstaller",
    "com.android.externalstorage",
    "com.wiperz.app",
    "moe.shizuku.privileged.api",
    "rikka.sui",
];

const CRITICAL_PREFIXES: &[&str] = &[
    "com.android.providers.",
    "com.android.server.",
    "com.google.android.gms",
];

pub fn validate_package_name(pkg: &str) -> Result<(), WiperZError> {
    if pkg.is_empty() || pkg.len() > 255 {
        return Err(WiperZError::InvalidInput {
            detail: format!("Invalid package name length: '{}'", pkg),
        });
    }
    let parts: Vec<&str> = pkg.split('.').collect();
    if parts.len() < 2 {
        return Err(WiperZError::InvalidInput {
            detail: format!("Package name must contain at least one dot: '{}'", pkg),
        });
    }
    for part in parts {
        let mut chars = part.chars();
        match chars.next() {
            Some(c) if c.is_ascii_alphabetic() => {}
            _ => {
                return Err(WiperZError::InvalidInput {
                    detail: format!("Invalid segment '{}' in package '{}'", part, pkg),
                });
            }
        }
        if !chars.all(|c| c.is_ascii_alphanumeric() || c == '_') {
            return Err(WiperZError::InvalidInput {
                detail: format!("Invalid character in package '{}'", pkg),
            });
        }
    }
    Ok(())
}

pub fn validate_scoped_path(path: &str) -> Result<(), WiperZError> {
    if path.is_empty() || !path.starts_with('/') || path.contains('\0') {
        return Err(WiperZError::GuardrailRejected {
            detail: format!("Path must be absolute without NUL bytes: '{}'", path),
        });
    }
    if path.split('/').any(|seg| seg == "..") {
        return Err(WiperZError::GuardrailRejected {
            detail: format!("Path traversal segment rejected: '{}'", path),
        });
    }
    let allowed_prefixes = [
        "/storage/emulated/",
        "/sdcard/",
        "/mnt/media_rw/",
        "/storage/",
    ];
    if !allowed_prefixes.iter().any(|p| path.starts_with(p)) {
        return Err(WiperZError::GuardrailRejected {
            detail: format!("Path outside allowed storage roots: '{}'", path),
        });
    }
    Ok(())
}

pub fn classify_package_risk(
    package_name: &str,
    is_system_app: bool,
    active_launcher_pkg: &str,
) -> PackageRiskInfo {
    let lower = package_name.to_ascii_lowercase();
    if !active_launcher_pkg.is_empty() && lower == active_launcher_pkg.to_ascii_lowercase() {
        return PackageRiskInfo {
            package_name: package_name.to_string(),
            risk: RiskTier::Critical,
            reason: "Active home launcher — removing it can leave you without a home screen."
                .into(),
            requires_double_confirm: true,
        };
    }
    if lower == "com.wiperz.app" {
        return PackageRiskInfo {
            package_name: package_name.to_string(),
            risk: RiskTier::Critical,
            reason: "This is WiperZ itself.".into(),
            requires_double_confirm: true,
        };
    }
    if lower == "moe.shizuku.privileged.api" || lower == "rikka.sui" {
        return PackageRiskInfo {
            package_name: package_name.to_string(),
            risk: RiskTier::Critical,
            reason: "Removing Shizuku/Sui immediately disables Full Control mode.".into(),
            requires_double_confirm: true,
        };
    }
    if CRITICAL_EXACT_PACKAGES.contains(&lower.as_str())
        || CRITICAL_PREFIXES.iter().any(|p| lower.starts_with(p))
    {
        return PackageRiskInfo {
            package_name: package_name.to_string(),
            risk: RiskTier::Critical,
            reason:
                "Core Android system component — removing it may cause crashes or boot issues."
                    .into(),
            requires_double_confirm: true,
        };
    }
    if is_system_app {
        return PackageRiskInfo {
            package_name: package_name.to_string(),
            risk: RiskTier::Caution,
            reason: "Pre-installed system app. Uninstalling removes it for the current user; you can restore it from History.".into(),
            requires_double_confirm: false,
        };
    }
    PackageRiskInfo {
        package_name: package_name.to_string(),
        risk: RiskTier::Safe,
        reason: "User-installed app.".into(),
        requires_double_confirm: false,
    }
}

pub fn build_privileged_op(
    kind: PrivilegedOpKind,
    target: &str,
    extra: &str,
    numeric_arg: u64,
) -> Result<PrivilegedOp, WiperZError> {
    match kind {
        PrivilegedOpKind::ClearAppCache
        | PrivilegedOpKind::UninstallPackage
        | PrivilegedOpKind::InstallExistingPackage
        | PrivilegedOpKind::CompilePackage
        | PrivilegedOpKind::ForceStopPackage => validate_package_name(target)?,
        PrivilegedOpKind::ListEntries
        | PrivilegedOpKind::StatPath
        | PrivilegedOpKind::OpenRead
        | PrivilegedOpKind::DeleteScopedPath => validate_scoped_path(target)?,
        PrivilegedOpKind::TrimCaches | PrivilegedOpKind::RunBgDexopt => {}
    }

    if kind == PrivilegedOpKind::CompilePackage {
        let allowed = ["speed-profile", "speed", "verify", "everything", "quicken"];
        if !allowed.contains(&extra) {
            return Err(WiperZError::InvalidInput {
                detail: format!("Unsupported dexopt compile mode: '{}'", extra),
            });
        }
    }

    Ok(PrivilegedOp {
        kind,
        target: target.to_string(),
        extra: extra.to_string(),
        numeric_arg,
    })
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn validates_package_names_strictly() {
        assert!(validate_package_name("com.example.app_1").is_ok());
        assert!(validate_package_name("com.example;rm -rf /").is_err());
        assert!(validate_package_name("singlelabel").is_err());
        assert!(validate_package_name("../bad").is_err());
    }

    #[test]
    fn rejects_path_traversal_and_system_roots() {
        assert!(validate_scoped_path("/storage/emulated/0/Android/data/com.foo/cache").is_ok());
        assert!(validate_scoped_path("/storage/emulated/0/../etc/passwd").is_err());
        assert!(validate_scoped_path("/system/app/Foo.apk").is_err());
    }

    #[test]
    fn classifies_system_and_critical_packages() {
        assert_eq!(
            classify_package_risk("com.android.systemui", true, "").risk,
            RiskTier::Critical
        );
        assert_eq!(
            classify_package_risk("org.launcher.custom", true, "org.launcher.custom").risk,
            RiskTier::Critical
        );
        assert_eq!(
            classify_package_risk("com.oem.bloat", true, "").risk,
            RiskTier::Caution
        );
        assert_eq!(
            classify_package_risk("com.example.game", false, "").risk,
            RiskTier::Safe
        );
    }
}
