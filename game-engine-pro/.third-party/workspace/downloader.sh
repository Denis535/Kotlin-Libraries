#!/usr/bin/env bash
set -e
export DEBIAN_FRONTEND=noninteractive

download_git_repository() {
  local DIR="$1"
  local REPO="$2"
  local TAG="${3:-}"

  if [ -d "$DIR" ]; then
    return
  fi

  mkdir -p "$DIR"

  if [ -n "$TAG" ]; then
    git -c advice.detachedHead=false clone \
      --branch "$TAG" \
      --depth 1 \
      "$REPO" "$DIR"
  else
    git clone --depth 1 "$REPO" "$DIR"
  fi
}

download_zip() {
  local DIR="$1"
  local URL="$2"

  if [ -d "$DIR" ]; then
    return
  fi

  mkdir -p "$DIR"

  curl -sL "$URL" -o "$DIR/archive.zip"
  unzip -q "$DIR/archive.zip" -d "$DIR"
  rm "$DIR/archive.zip"
}

download_git_repository "/workspace/src/SDL"       "https://github.com/libsdl-org/SDL.git"       "release-3.4.22"
#download_git_repository "/workspace/src/SDL_image" "https://github.com/libsdl-org/SDL_image.git" "release-3.4.8"
#download_git_repository "/workspace/src/SDL_mixer" "https://github.com/libsdl-org/SDL_mixer.git" "release-3.2.4"
#download_git_repository "/workspace/src/SDL_ttf"   "https://github.com/libsdl-org/SDL_ttf.git"   "release-3.2.2"

# Images, video, audio, fonts, archives, etc
#download_git_repository "/workspace/src/wuffs"    "https://github.com/google/wuffs.git"         "v0.3.6"

# Image
download_git_repository "/workspace/src/webp"      "https://github.com/webmproject/libwebp.git"  "v1.6.0"

# Video
download_git_repository "/workspace/src/nestegg"   "https://github.com/mozilla/nestegg.git"
download_git_repository "/workspace/src/dav1d"     "https://github.com/videolan/dav1d.git"       "1.5.5"

# Audio
download_git_repository "/workspace/src/ogg"       "https://github.com/xiph/ogg.git"             "v1.3.6"
download_git_repository "/workspace/src/opus"      "https://github.com/xiph/opus.git"            "v1.6.1"
download_git_repository "/workspace/src/opusfile"  "https://github.com/xiph/opusfile.git"        "v0.12"

# 3D
download_git_repository "/workspace/src/cgltf"     "https://github.com/jkuhlmann/cgltf.git"      "v1.15"

# Font
download_git_repository "/workspace/src/freetype"  "https://github.com/freetype/freetype.git"    "VER-2-15-0"
download_git_repository "/workspace/src/harfbuzz"  "https://github.com/harfbuzz/harfbuzz.git"    "15.2.0"

# Font
download_zip "/workspace/dist/JetBrainsMono" "https://github.com/JetBrains/JetBrainsMono/releases/download/v2.304/JetBrainsMono-2.304.zip"
#download_zip "/workspace/dist/Inter" "https://github.com/rsms/inter/releases/download/v4.1/Inter-4.1.zip"
