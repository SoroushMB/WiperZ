# APK Size Optimization Report

No features were removed during optimization. Every measurement below comes directly from inspecting the built APKs with `zipfile` and `zipalign -c -P 16 -v 4`.

## Before vs. After

| Build | APK Size | Key Composition |
| --- | ---: | --- |
| Original debug (universal) | **86.7 MB** | `73.74 MB` DEX (`40.40 MB` `classes.dex` w/ 11,398 icons), `8.72 MB` native libs (`arm64-v8a` + `x86_64`), `1.73 MB` 5-axis TTF, `1.18 MB` BouncyCastle PQC |
| Optimized debug (`arm64-v8a`) | **48.8 MB** | `-37.9 MB` (-43.7%) |
| Optimized debug (`universal`) | **57.7 MB** | `-29.0 MB` |
| **Optimized release (`arm64-v8a`)** | **9.7 MB** | **`4.67 MB` DEX, `4.12 MB` native libs, `0.34 MB` font, `0.32 MB` resources** (**-88.8%** vs. original debug) |
| Optimized release (`x86_64`) | **10.2 MB** | Single-ABI split |
| Optimized release (`universal`) | **14.4 MB** | Clean `arm64-v8a` + `x86_64` only (unsupported transitive ABIs excluded) |

## Optimizations Applied

1. **R8 minification & resource shrinking (`app/build.gradle.kts`, `app/proguard-rules.pro`):** Enabled `isMinifyEnabled = true` and `isShrinkResources = true` on `release`, shrinking Compose, DataStore protobuf (`529` classes), and BouncyCastle (`3,500+` unused PQC/CMS/OER/TSP classes) while keeping UniFFI/JNA, Shizuku, `libadb-android`, `spake2`, Conscrypt, and BouncyCastle X.509/RSA intact.
2. **Inlined 32 Rounded Material icons (`WiperZIcons.kt`):** Replaced `material-icons-extended` (`11,398` classes) with the exact bytecode vector paths of the 32 icons WiperZ uses (`74 KB` Kotlin, `ArrowBack` marked `autoMirror = true`).
3. **Excluded unused BouncyCastle PQC resources:** Excluded `org/bouncycastle/pqc/**` (`lowmcL5`: `732 KB`, `lowmcL3`: `340 KB`, `lowmcL1`: `115 KB`) and `CertPathReviewerMessages*.properties` (**-1.18 MB**).
4. **Per-ABI splits & unsupported ABI cleanup:** Enabled `splits.abi` for `arm64-v8a` and `x86_64` (plus `universal`), and excluded transitive `armeabi`, `armeabi-v7a`, `x86`, `mips`, and `mips64` `.so` libraries that lack `libwiperz_core.so`.
5. **Pinned unused Google Sans Flex axes:** Instanced `slnt=0` and `wdth=100` out with `fonttools` (`scripts/fetch-font.sh`), cutting the font from `3.73 MB` raw (`1.73 MB` zip) to **`751 KB` raw (`0.34 MB` zip)** while retaining all **686 glyphs** and the `opsz`, `wght`, and `ROND` axes.

## Intentionally Kept

- **`conscrypt-android` (`2.01 MB` arm64 / `2.39 MB` x86_64):** Reliable TLS 1.3 `exportKeyingMaterial` for `libadb-android` without hidden-API workarounds.
- **Rust unwinding tables (`890 KB` inside `libwiperz_core.so`):** Preserves UniFFI `catch_unwind` safety so unexpected Rust panics translate to Kotlin exceptions rather than native crashes.
- **`useLegacyPackaging = false`:** Required for Android 17 / 16 KB direct APK memory mapping and smaller installed disk footprint.
