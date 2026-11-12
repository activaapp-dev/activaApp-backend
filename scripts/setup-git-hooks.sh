#!/bin/sh
set -eu

repo_root=$(git rev-parse --show-toplevel)
cd "$repo_root"

chmod +x .githooks/commit-msg scripts/setup-git-hooks.sh
git config core.hooksPath .githooks

echo "Hooks de Git configurados en .githooks"
echo "Los commits deben seguir Conventional Commits y estar en español."
