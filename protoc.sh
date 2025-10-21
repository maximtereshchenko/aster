#!/usr/bin/env bash

set -Eeuo pipefail

PROTOC_VERSION="$1"
OUTPUT_DIRECTORY="$3"

OUTPUT_OPTION=""
case "$2" in
  java)
    OUTPUT_OPTION="--java_out"
    ;;
  typescript)
    OUTPUT_OPTION="--ts_out"
    ;;
  *)
    echo "ERROR: Unsupported output type $2"
    exit 1
    ;;
esac
OS_TYPE=""
case "$(uname -s)" in
  Linux*)
    OS_TYPE="linux"
    ;;
  Darwin*)
    OS_TYPE="osx"
    ;;
  *)
    echo "ERROR: Unsupported OS type $(uname -s)"
    exit 1
    ;;
esac
ARCH_TYPE=""
case "$(uname -m)" in
  x86_64)
    ARCH_TYPE="x86_64"
    ;;
  aarch64 | arm64)
    ARCH_TYPE="aarch_64"
    ;;
  *)
    echo "ERROR: Unsupported architecture $(uname -m)"
    exit 1
    ;;
esac
PROTOC_ZIP_NAME="protoc-$PROTOC_VERSION-$OS_TYPE-$ARCH_TYPE.zip"
SCRIPT_DIRECTORY="$(cd "$(dirname "$0")" >/dev/null 2>&1; pwd)"
PROTOC_DIRECTORY="$SCRIPT_DIRECTORY/.protoc"
ZIP_PATH="$PROTOC_DIRECTORY/$PROTOC_ZIP_NAME"
PROTO_DIRECTORY="$SCRIPT_DIRECTORY/proto"
PROTO_FILES=($(find "$PROTO_DIRECTORY" -name "*.proto"))

rm -rf "$PROTOC_DIRECTORY"
mkdir -p "$PROTOC_DIRECTORY"
curl -L "https://github.com/protocolbuffers/protobuf/releases/download/v$PROTOC_VERSION/$PROTOC_ZIP_NAME" -o "$ZIP_PATH"
unzip -o "$ZIP_PATH" -d "$PROTOC_DIRECTORY"
mkdir -p "$OUTPUT_DIRECTORY"
"$PROTOC_DIRECTORY/bin/protoc" "--proto_path=$PROTO_DIRECTORY" "$OUTPUT_OPTION=$OUTPUT_DIRECTORY" "${PROTO_FILES[@]}" "${@:4}" 
