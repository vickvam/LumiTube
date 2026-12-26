#!/usr/bin/env bash
set -eu
toolchain="$ANDROID_HOME/ndk/28.2.13676358/toolchains/llvm/prebuilt/linux-x86_64/bin"
build() {
  dest="app/src/main/jniLibs/$1"
  mkdir -p "$dest"
  RUSTFLAGS="-C linker=$toolchain/${3}26-clang -C link-arg=-Wl,-z,max-page-size=16384" cargo build --locked --manifest-path rust-core/Cargo.toml --release --target "$2"
  cp "rust-core/target/$2/release/liblumi.so" "$dest/"
  "$toolchain/llvm-readelf" -lW "$dest/liblumi.so" | grep LOAD
}
build arm64-v8a aarch64-linux-android aarch64-linux-android
build armeabi-v7a armv7-linux-androideabi armv7a-linux-androideabi
build x86_64 x86_64-linux-android x86_64-linux-android
