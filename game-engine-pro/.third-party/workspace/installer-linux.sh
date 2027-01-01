#!/usr/bin/env bash
set -e
export DEBIAN_FRONTEND=noninteractive

TARGET_TRIPLE=x86_64-unknown-linux-gnu                           # целевая платформа: архитектура, производитель, ОС, libc
TOOLCHAIN_NAME=$TARGET_TRIPLE-gcc-8.3.0-glibc-2.19-kernel-4.9-2  # имя тулчейна: GCC 8.3.0, glibc 2.19, заголовки ядра 4.9
TOOLCHAIN_INSTALL_DIR=/workspace/toolchains/$TOOLCHAIN_NAME      # папка тулчейна

if [ ! -x "$TOOLCHAIN_INSTALL_DIR/bin/$TARGET_TRIPLE-gcc" ]; then
    mkdir -p /workspace/toolchains
    curl -fL "https://download.jetbrains.com/kotlin/native/$TOOLCHAIN_NAME.tar.gz" -o /tmp/toolchain.tar.gz
    tar -xzf /tmp/toolchain.tar.gz -C /workspace/toolchains
    rm /tmp/toolchain.tar.gz
fi

export CC="$TOOLCHAIN_INSTALL_DIR/bin/$TARGET_TRIPLE-gcc"          # компилятор C
export CXX="$TOOLCHAIN_INSTALL_DIR/bin/$TARGET_TRIPLE-g++"         # компилятор C++
export AR="$TOOLCHAIN_INSTALL_DIR/bin/$TARGET_TRIPLE-ar"           # архиватор: собирает .o в статическую библиотеку .a
export RANLIB="$TOOLCHAIN_INSTALL_DIR/bin/$TARGET_TRIPLE-ranlib"   # создаёт индекс символов в .a
export NM="$TOOLCHAIN_INSTALL_DIR/bin/$TARGET_TRIPLE-nm"           # показывает символы в объектных файлах и библиотеках
export STRIP="$TOOLCHAIN_INSTALL_DIR/bin/$TARGET_TRIPLE-strip"     # удаляет отладочную информацию и лишние символы
export PKG_CONFIG_LIBDIR=/nonexistent                              # запрещает pkg-config искать библиотеки в стандартных каталогах системы

install_webp_linux() {
    local SRC_DIR=/workspace/src/webp
    local BUILD_DIR=/workspace/build/x86_64-linux-gnu/webp
    local DIST_DIR=/workspace/dist/x86_64-linux-gnu/webp

    cmake -S "$SRC_DIR" -B "$BUILD_DIR" \
        -DCMAKE_BUILD_TYPE=Release \
        -DCMAKE_POSITION_INDEPENDENT_CODE=ON \
        -DBUILD_SHARED_LIBS=OFF \
        -DWEBP_BUILD_LIBWEBPMUX=ON \
        -DWEBP_BUILD_CWEBP=OFF \
        -DWEBP_BUILD_DWEBP=OFF \
        -DWEBP_BUILD_WEBPMUX=OFF \
        -DWEBP_BUILD_GIF2WEBP=OFF \
        -DWEBP_BUILD_IMG2WEBP=OFF \
        -DWEBP_BUILD_WEBPINFO=OFF \
        -DWEBP_BUILD_VWEBP=OFF \
        -DWEBP_BUILD_ANIM_UTILS=OFF \
        -DWEBP_BUILD_EXTRAS=OFF \
        -DWEBP_ENABLE_SIMD=OFF

    cmake --build "$BUILD_DIR" -- -j$(nproc)
    cmake --install "$BUILD_DIR" --prefix "$DIST_DIR"
}

install_nestegg_linux() {
    local SRC_DIR=/workspace/src/nestegg
    local BUILD_DIR=/workspace/build/x86_64-linux-gnu/nestegg
    local DIST_DIR=/workspace/dist/x86_64-linux-gnu/nestegg

    cd "$SRC_DIR" || return 1
    autoreconf --install --force || return 1
    mkdir -p "$BUILD_DIR" "$DIST_DIR"
    cd "$BUILD_DIR" || return 1

    "$SRC_DIR/configure" \
        --prefix="$DIST_DIR" \
        --enable-static \
        --disable-shared || return 1

    make --jobs="$(nproc)" || return 1
    make install
}

install_dav1d_linux() {
    local SRC_DIR=/workspace/src/dav1d
    local BUILD_DIR=/workspace/build/x86_64-linux-gnu/dav1d
    local DIST_DIR=/workspace/dist/x86_64-linux-gnu/dav1d

    meson setup "$BUILD_DIR" "$SRC_DIR" \
        --wipe \
        --prefix="$DIST_DIR" \
        --libdir=lib \
        --buildtype=release \
        --default-library=static \
        -Db_staticpic=true \
        -Denable_asm=true \
        -Denable_tools=false \
        -Denable_tests=false \
        -Denable_examples=false \
        -Denable_docs=false

    ninja -C "$BUILD_DIR" -j"$(nproc)"
    meson install -C "$BUILD_DIR"
}

install_ogg_linux() {
    local SRC_DIR=/workspace/src/ogg
    local BUILD_DIR=/workspace/build/x86_64-linux-gnu/ogg
    local DIST_DIR=/workspace/dist/x86_64-linux-gnu/ogg

    cmake -S "$SRC_DIR" -B "$BUILD_DIR" \
        -DCMAKE_BUILD_TYPE=Release \
        -DCMAKE_POSITION_INDEPENDENT_CODE=ON \
        -DBUILD_SHARED_LIBS=OFF \
        -DBUILD_TESTING=OFF \
        -DINSTALL_DOCS=OFF

    cmake --build "$BUILD_DIR" --parallel "$(nproc)"
    cmake --install "$BUILD_DIR" --prefix "$DIST_DIR"
}

install_opus_linux() {
    local SRC_DIR=/workspace/src/opus
    local BUILD_DIR=/workspace/build/x86_64-linux-gnu/opus
    local DIST_DIR=/workspace/dist/x86_64-linux-gnu/opus

    cmake -S "$SRC_DIR" -B "$BUILD_DIR" \
        -DCMAKE_BUILD_TYPE=Release \
        -DCMAKE_POSITION_INDEPENDENT_CODE=ON \
        -DBUILD_SHARED_LIBS=OFF \
        -DOPUS_BUILD_SHARED_LIBRARY=OFF \
        -DOPUS_BUILD_PROGRAMS=OFF \
        -DOPUS_BUILD_TESTING=OFF \
        -DOPUS_X86_MAY_HAVE_AVX2=OFF # GCC 8.3 не может собрать этот AVX2-код

    cmake --build "$BUILD_DIR" -- -j$(nproc)
    cmake --install "$BUILD_DIR" --prefix "$DIST_DIR"
}

install_opusfile_linux() {
    local SRC_DIR=/workspace/src/opusfile
    local BUILD_DIR=/workspace/build/x86_64-linux-gnu/opusfile
    local DIST_DIR=/workspace/dist/x86_64-linux-gnu/opusfile
    local OGG_DIR=/workspace/dist/x86_64-linux-gnu/ogg
    local OPUS_DIR=/workspace/dist/x86_64-linux-gnu/opus

    cd "$SRC_DIR" || return 1
    ./autogen.sh || return 1
    mkdir -p "$BUILD_DIR" "$DIST_DIR"
    cd "$BUILD_DIR" || return 1

    DEPS_CFLAGS="-I$OGG_DIR/include -I$OPUS_DIR/include/opus" \
    DEPS_LIBS="-L$OGG_DIR/lib -L$OPUS_DIR/lib -lopus -logg" \
    "$SRC_DIR/configure" \
        --prefix="$DIST_DIR" \
        --enable-static \
        --disable-shared \
        --disable-http \
        --disable-examples \
        --disable-doc || return 1

    make --jobs="$(nproc)" || return 1
    make install
}

install_cgltf_linux() {
    local SRC_DIR=/workspace/src/cgltf
    local DIST_DIR=/workspace/dist/x86_64-linux-gnu/cgltf

    mkdir -p "$DIST_DIR/include" || return 1
    install -m u=rw,go=r "$SRC_DIR/cgltf.h" "$DIST_DIR/include/" || return 1
    install -m u=rw,go=r "$SRC_DIR/cgltf_write.h" "$DIST_DIR/include/" || return 1
}

install_freetype_linux() {
    local SRC_DIR=/workspace/src/freetype
    local BUILD_DIR=/workspace/build/x86_64-linux-gnu/freetype
    local DIST_DIR=/workspace/dist/x86_64-linux-gnu/freetype
    local HB_DIST_DIR=/workspace/dist/x86_64-linux-gnu/harfbuzz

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

install_harfbuzz_linux() {
    local SRC_DIR=/workspace/src/harfbuzz
    local BUILD_DIR=/workspace/build/x86_64-linux-gnu/harfbuzz
    local DIST_DIR=/workspace/dist/x86_64-linux-gnu/harfbuzz
    local FT_DIST_DIR=/workspace/dist/x86_64-linux-gnu/freetype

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

install_webp_linux

install_nestegg_linux
install_dav1d_linux

install_ogg_linux
install_opus_linux
install_opusfile_linux

install_cgltf_linux

install_freetype_linux
install_harfbuzz_linux
