#!/usr/bin/env bash
set -e
export DEBIAN_FRONTEND=noninteractive

install_webp_windows() {
    local SRC_DIR=/workspace/src/webp
    local BUILD_DIR=/workspace/build/x86_64-w64-mingw32/webp
    local DIST_DIR=/workspace/dist/x86_64-w64-mingw32/webp

    cmake -S "$SRC_DIR" -B "$BUILD_DIR" \
        -DCMAKE_BUILD_TYPE=Release \
        -DCMAKE_POSITION_INDEPENDENT_CODE=ON \
        -DBUILD_SHARED_LIBS=OFF \
        -DWEBP_ENABLE_SIMD=ON \
        -DWEBP_BUILD_LIBWEBPMUX=ON \
        -DWEBP_BUILD_ANIM_UTILS=OFF \
        -DWEBP_BUILD_GIF2WEBP=OFF \
        -DWEBP_BUILD_IMG2WEBP=OFF \
        -DWEBP_BUILD_CWEBP=OFF \
        -DWEBP_BUILD_DWEBP=OFF \
        -DWEBP_BUILD_VWEBP=OFF \
        -DWEBP_BUILD_WEBPINFO=OFF \
        -DWEBP_BUILD_WEBPMUX=OFF \
        -DWEBP_BUILD_EXTRAS=OFF

    cmake --build "$BUILD_DIR" -- -j$(nproc)
    cmake --install "$BUILD_DIR" --prefix "$DIST_DIR"
}

install_nestegg_windows() {
    local SRC_DIR=/workspace/src/nestegg
    local BUILD_DIR=/workspace/build/x86_64-w64-mingw32/nestegg
    local DIST_DIR=/workspace/dist/x86_64-w64-mingw32/nestegg

    cd "$SRC_DIR" || return 1
    autoreconf --install --force || return 1
    mkdir -p "$BUILD_DIR" "$DIST_DIR"
    cd "$BUILD_DIR" || return 1

    "$SRC_DIR/configure" \
        --build=x86_64-pc-linux-gnu \
        --host=x86_64-w64-mingw32 \
        --prefix="$DIST_DIR" \
        --enable-static \
        --disable-shared || return 1

    make --jobs="$(nproc)" || return 1
    make install
}

install_dav1d_windows() {
    local SRC_DIR=/workspace/src/dav1d
    local BUILD_DIR=/workspace/build/x86_64-w64-mingw32/dav1d
    local DIST_DIR=/workspace/dist/x86_64-w64-mingw32/dav1d

    cat > /tmp/cross.meson <<EOF
[binaries]
c = '$CC'
ar = '$AR'

[host_machine]
system = 'windows'
cpu_family = 'x86_64'
cpu = 'x86_64'
endian = 'little'
EOF

    meson setup "$BUILD_DIR" "$SRC_DIR" \
        --cross-file /tmp/cross.meson \
        --wipe \
        --prefix="$DIST_DIR" \
        --libdir=lib \
        --buildtype=release \
        --default-library=static \
        -Denable_asm=true \
        -Denable_tools=false \
        -Denable_tests=false \
        -Denable_examples=false \
        -Denable_docs=false

    ninja -C "$BUILD_DIR" -j"$(nproc)"
    meson install -C "$BUILD_DIR"
}

install_ogg_windows() {
    local SRC_DIR=/workspace/src/ogg
    local BUILD_DIR=/workspace/build/x86_64-w64-mingw32/ogg
    local DIST_DIR=/workspace/dist/x86_64-w64-mingw32/ogg

    cmake -S "$SRC_DIR" -B "$BUILD_DIR" \
        -DCMAKE_BUILD_TYPE=Release \
        -DCMAKE_POSITION_INDEPENDENT_CODE=ON \
        -DBUILD_SHARED_LIBS=OFF \
        -DBUILD_TESTING=OFF \
        -DINSTALL_DOCS=OFF

    cmake --build "$BUILD_DIR" --parallel "$(nproc)"
    cmake --install "$BUILD_DIR" --prefix "$DIST_DIR"
}

install_opus_windows() {
    local SRC_DIR=/workspace/src/opus
    local BUILD_DIR=/workspace/build/x86_64-w64-mingw32/opus
    local DIST_DIR=/workspace/dist/x86_64-w64-mingw32/opus

    cmake -S "$SRC_DIR" -B "$BUILD_DIR" \
        -DCMAKE_BUILD_TYPE=Release \
        -DCMAKE_POSITION_INDEPENDENT_CODE=ON \
        -DBUILD_SHARED_LIBS=OFF \
        -DOPUS_BUILD_SHARED_LIBRARY=OFF \
        -DOPUS_BUILD_PROGRAMS=OFF \
        -DOPUS_BUILD_TESTING=OFF

    cmake --build "$BUILD_DIR" -- -j$(nproc)
    cmake --install "$BUILD_DIR" --prefix "$DIST_DIR"
}

install_opusfile_windows() {
    local SRC_DIR=/workspace/src/opusfile
    local BUILD_DIR=/workspace/build/x86_64-w64-mingw32/opusfile
    local DIST_DIR=/workspace/dist/x86_64-w64-mingw32/opusfile
    local OGG_DIR=/workspace/dist/x86_64-w64-mingw32/ogg
    local OPUS_DIR=/workspace/dist/x86_64-w64-mingw32/opus

    cd "$SRC_DIR" || return 1
    ./autogen.sh || return 1
    mkdir -p "$BUILD_DIR" "$DIST_DIR"
    cd "$BUILD_DIR" || return 1

    DEPS_CFLAGS="-I$OGG_DIR/include -I$OPUS_DIR/include/opus" \
    DEPS_LIBS="-L$OGG_DIR/lib -L$OPUS_DIR/lib -lopus -logg" \
    "$SRC_DIR/configure" \
        --build=x86_64-pc-linux-gnu \
        --host=x86_64-w64-mingw32 \
        --prefix="$DIST_DIR" \
        --enable-static \
        --disable-shared \
        --disable-http \
        --disable-examples \
        --disable-doc || return 1

    make --jobs="$(nproc)" || return 1
    make install
}

install_cgltf_windows() {
    local SRC_DIR=/workspace/src/cgltf
    local DIST_DIR=/workspace/dist/x86_64-w64-mingw32/cgltf

    mkdir -p "$DIST_DIR/include" || return 1
    install -m u=rw,go=r "$SRC_DIR/cgltf.h" "$DIST_DIR/include/" || return 1
    install -m u=rw,go=r "$SRC_DIR/cgltf_write.h" "$DIST_DIR/include/" || return 1
}

install_freetype_windows() {
    local SRC_DIR=/workspace/src/freetype
    local BUILD_DIR=/workspace/build/x86_64-w64-mingw32/freetype
    local DIST_DIR=/workspace/dist/x86_64-w64-mingw32/freetype
    local HB_DIST_DIR=/workspace/dist/x86_64-w64-mingw32/harfbuzz

    cmake -S "$SRC_DIR" -B "$BUILD_DIR" \
        -DCMAKE_BUILD_TYPE=Release \
        -DCMAKE_POSITION_INDEPENDENT_CODE=ON \
        -DBUILD_SHARED_LIBS=OFF \
        -DFT_DISABLE_HARFBUZZ=ON \
        -DFT_REQUIRE_HARFBUZZ=OFF \
        -DFT_DYNAMIC_HARFBUZZ=OFF \
        -DFT_DISABLE_ZLIB=ON \
        -DFT_DISABLE_BZIP2=ON \
        -DFT_DISABLE_PNG=ON \
        -DFT_DISABLE_BROTLI=ON \
        -DFT_DISABLE_HVF=ON

    cmake --build "$BUILD_DIR" --parallel "$(nproc)"
    cmake --install "$BUILD_DIR" --prefix "$DIST_DIR"
}

install_harfbuzz_windows() {
    local SRC_DIR=/workspace/src/harfbuzz
    local BUILD_DIR=/workspace/build/x86_64-w64-mingw32/harfbuzz
    local DIST_DIR=/workspace/dist/x86_64-w64-mingw32/harfbuzz
    local FT_DIST_DIR=/workspace/dist/x86_64-w64-mingw32/freetype

    export PKG_CONFIG_PATH_x86_64_w64_mingw32_static="$FT_DIST_DIR/lib/pkgconfig"

    cmake -S "$SRC_DIR" -B "$BUILD_DIR" \
        -DCMAKE_BUILD_TYPE=Release \
        -DCMAKE_POSITION_INDEPENDENT_CODE=ON \
        -DBUILD_SHARED_LIBS=OFF \
        -DHB_HAVE_FREETYPE=ON \
        -DHB_HAVE_GRAPHITE2=OFF \
        -DHB_HAVE_GLIB=OFF \
        -DHB_HAVE_ICU=OFF \
        -DHB_HAVE_CAIRO=OFF \
        -DHB_BUILD_UTILS=OFF \
        -DHB_BUILD_SUBSET=OFF \
        -DHB_BUILD_RASTER=OFF \
        -DHB_BUILD_VECTOR=OFF \
        -DHB_BUILD_GPU=OFF \
        -DFREETYPE_INCLUDE_DIRS="$FT_DIST_DIR/include/freetype2" \
        -DFREETYPE_LIBRARY="$FT_DIST_DIR/lib/libfreetype.a"

    cmake --build "$BUILD_DIR" --parallel "$(nproc)"
    cmake --install "$BUILD_DIR" --prefix "$DIST_DIR"
}

install_webp_windows

install_nestegg_windows
install_dav1d_windows

install_ogg_windows
install_opus_windows
install_opusfile_windows

install_cgltf_windows

install_freetype_windows
install_harfbuzz_windows
