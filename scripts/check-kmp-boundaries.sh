#!/usr/bin/env bash
# Canonical KMP boundary check shared across Ralva Android/KMP repos (shared#ytrg32).
# Usage: check-kmp-boundaries.sh [--ban-material-icons] [repo_android_root]
set -euo pipefail

usage() {
  echo "Usage: check-kmp-boundaries.sh [--ban-material-icons] [repo_android_root]"
}

ban_icons=0
root_arg=""
for arg in "$@"; do
  case "$arg" in
    -h|--help)
      usage
      exit 0
      ;;
    --ban-material-icons)
      ban_icons=1
      ;;
    -*)
      echo "Unknown option: $arg" >&2
      usage >&2
      exit 2
      ;;
    *)
      if [ -n "$root_arg" ]; then
        echo "Unexpected extra argument: $arg" >&2
        usage >&2
        exit 2
      fi
      root_arg="$arg"
      ;;
  esac
done

if [ -n "$root_arg" ]; then
  if [ ! -d "$root_arg" ]; then
    echo "Android root directory not found: $root_arg" >&2
    exit 2
  fi
  cd "$root_arg"
else
  cd "$(dirname "$0")/.."
fi

forbidden='^[[:space:]]*import[[:space:]]+(android\.|androidx\.|java\.time\.|java\.math\.BigDecimal|java\.util\.(Date|UUID|Base64|SecureRandom)|dagger\.|okhttp3\.|javax\.crypto\.)'

scan_dir() {
  local root="$1"
  local allow_pattern="${2:-}"
  if [ ! -d "$root" ]; then
    return 0
  fi
  local dir_fail=0
  while IFS= read -r -d '' file; do
    local matches
    matches=$(grep -nE "$forbidden" "$file" || true)
    if [ -z "$matches" ]; then
      continue
    fi
    while IFS= read -r line; do
      if [ -n "$allow_pattern" ] && printf '%s\n' "$line" | grep -qE "$allow_pattern"; then
        continue
      fi
      echo "KMP boundary violation: $file:$line" >&2
      dir_fail=1
    done <<< "$matches"
  done < <(find "$root" -name '*.kt' -print0 | sort -z)
  return "$dir_fail"
}

failure=0
scan_dir "core/model/src/main" || failure=1
scan_dir "core/data/src/main" || failure=1
scan_dir "core/network/src/main" || failure=1
scan_dir "core/network/src/generated" || failure=1
# Room's KMP runtime and annotations are allowed in commonMain; Android framework types are not.
scan_dir "core/database/src/commonMain" 'import androidx\.room\.' || failure=1

if [ "$failure" -ne 0 ]; then
  cat >&2 <<'EOF'
Move the platform-only dependency behind an interface in a platform module or an allowlisted edge.
Forbidden in KMP-candidate core code: android.*, androidx.* (except androidx.room in core/database commonMain),
java.time.*, BigDecimal, java.util.Date/UUID/Base64/SecureRandom, Dagger/Hilt, okhttp3 and javax.crypto.
EOF
  exit 1
fi

if [ "$ban_icons" -eq 1 ]; then
  icon_matches=$(grep -rnE '^[[:space:]]*import[[:space:]]+androidx\.compose\.material\.icons\.' app core feature 2>/dev/null || true)
  if [ -n "$icon_matches" ]; then
    echo "Material icons import ban violation:" >&2
    echo "$icon_matches" >&2
    exit 1
  fi
fi

echo "KMP boundary check passed."
