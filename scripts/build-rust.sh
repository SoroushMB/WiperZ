#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
CORE_DIR="${ROOT_DIR}/core"
JNILIBS_DIR="${ROOT_DIR}/app/src/main/jniLibs"
UNIFFI_OUT="${ROOT_DIR}/app/src/main/java"
NDK_DIR="${ANDROID_NDK_HOME:-${ANDROID_HOME:-$HOME/Library/Android/sdk}/ndk/28.2.13676358}"

ABIS=("arm64-v8a" "x86_64")
if [[ "${1:-}" == "--universal" ]]; then
  ABIS+=("armeabi-v7a")
fi

if [ ! -d "${NDK_DIR}" ]; then
  echo "ERROR: Android NDK not found at ${NDK_DIR}" >&2
  exit 1
fi

export ANDROID_NDK_HOME="${NDK_DIR}"
# Enforce Android 17 / 16 KB ELF page-size alignment on Android targets only (not host macOS ld).
export CARGO_TARGET_AARCH64_LINUX_ANDROID_RUSTFLAGS="-C link-arg=-Wl,-z,max-page-size=16384"
export CARGO_TARGET_X86_64_LINUX_ANDROID_RUSTFLAGS="-C link-arg=-Wl,-z,max-page-size=16384"
export CARGO_TARGET_ARMV7_LINUX_ANDROIDEABI_RUSTFLAGS="-C link-arg=-Wl,-z,max-page-size=16384"

echo "Building wiperz-core for ABIs: ${ABIS[*]} (NDK: ${NDK_DIR})"
mkdir -p "${JNILIBS_DIR}" "${UNIFFI_OUT}"

ARGS=()
for abi in "${ABIS[@]}"; do
  ARGS+=(-t "${abi}")
done

(
  cd "${CORE_DIR}"
  cargo ndk "${ARGS[@]}" -o "${JNILIBS_DIR}" build --release
)

echo "Generating UniFFI Kotlin bindings..."
(
  cd "${CORE_DIR}"
  cargo build --lib
  HOST_LIB="target/debug/libwiperz_core.dylib"
  if [ ! -f "${HOST_LIB}" ]; then
    HOST_LIB="target/debug/libwiperz_core.so"
  fi
  cargo run --bin uniffi-bindgen -- generate \
    --library "${HOST_LIB}" \
    --language kotlin \
    --out-dir "${UNIFFI_OUT}"
)

echo "Done! Libraries in ${JNILIBS_DIR}, bindings in ${UNIFFI_OUT}/uniffi"
