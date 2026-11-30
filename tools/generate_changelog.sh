#!/usr/bin/env bash
# Regenera docs/changelog.md a partir del historial de Git.
# Uso:
#   ./tools/generate_changelog.sh              # deja los cambios pendientes en [Unreleased]
#   ./tools/generate_changelog.sh --tag v1.1.0 # cierra la versión con ese tag
set -euo pipefail

if ! command -v git-cliff >/dev/null 2>&1; then
    echo "Error: git-cliff no está instalado." >&2
    echo "Instálalo con: cargo install git-cliff" >&2
    exit 1
fi

root="$(git rev-parse --show-toplevel)"
cd "$root"

git cliff --output docs/changelog.md "$@"
echo "Changelog actualizado: docs/changelog.md"
