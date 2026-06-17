#!/bin/bash

# Cara guna: ./tag.sh 1.0.43 5
# Ia akan buat tag v1.0.43(5)

VERSION_NAME=$1
VERSION_CODE=$2

if [ -z "$VERSION_NAME" ] || [ -z "$VERSION_CODE" ]; then
    echo "Penggunaan: ./tag.sh [version_name] [version_code]"
    echo "Contoh: ./tag.sh 1.0.43 1"
    exit 1
fi

TAG="v$VERSION_NAME($VERSION_CODE)"

echo "Mencipta tag: $TAG"
git tag "$TAG"
echo "Menolak (push) tag ke GitHub..."
git push origin "$TAG"

echo "Selesai! GitHub Actions akan mula membina fail anda sebentar lagi."
