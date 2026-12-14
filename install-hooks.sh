#!/bin/sh
# Run this ONCE after cloning the repo, so Git uses the hooks in the "hooks" folder.
# (Hooks inside .git/ are not shared through GitHub, so each teammate must do this.)
# Works on Linux, macOS and on Windows inside "Git Bash".
cd "$(dirname "$0")" || exit 1
git config core.hooksPath hooks
chmod +x hooks/pre-commit
echo "Hooks installed. Git will now run hooks/pre-commit before every commit."
