#!/bin/bash
# Has this exact input already passed this check? The key is a hash of the git content of the paths given, so a merge or a
# re-push of identical code matches. A passing job uploads an artifact named by the key; finding it means "skip".
# usage: tested.sh <check-name> <path>...   (needs GH_TOKEN with actions:read). Writes key= and skip= to $GITHUB_OUTPUT.
set -eu
NAME=$1; shift
KEY=passed-$NAME-$(git ls-files -s -- "$@" | sha256sum | cut -c1-20)
SKIP=false
if [ "${GITHUB_EVENT_NAME:-}" != workflow_dispatch ]; then # a manual run always tests
  N=$(gh api "repos/$GITHUB_REPOSITORY/actions/artifacts?name=$KEY" -q .total_count 2>/dev/null || echo 0)
  [ "${N:-0}" -gt 0 ] 2>/dev/null && SKIP=true
fi
echo "key=$KEY" >> "$GITHUB_OUTPUT"
echo "skip=$SKIP" >> "$GITHUB_OUTPUT"
echo "$KEY skip=$SKIP"
[ $SKIP = false ] || echo "$NAME: skipped, these exact inputs already passed" >> "$GITHUB_STEP_SUMMARY"
