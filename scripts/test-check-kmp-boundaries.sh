#!/usr/bin/env bash
# Self-test for canonical Android/KMP shared tooling (scripts/check-kmp-boundaries.sh
# and config/android/.editorconfig). Uses temp directories only; no network or Gradle.
set -euo pipefail

repo_root="$(cd "$(dirname "$0")/.." && pwd)"
checker="$repo_root/scripts/check-kmp-boundaries.sh"
android_editorconfig="$repo_root/config/android/.editorconfig"
root_editorconfig="$repo_root/.editorconfig"

[ -x "$checker" ] || { echo "FAIL: $checker is not executable" >&2; exit 1; }
[ -f "$android_editorconfig" ] || { echo "FAIL: missing $android_editorconfig" >&2; exit 1; }

tmp="$(mktemp -d)"
trap 'rm -rf "$tmp"' EXIT

expect_rc() {
  local want="$1"
  local label="$2"
  shift 2
  local got=0
  "$@" >/dev/null 2>&1 || got=$?
  if [ "$got" -ne "$want" ]; then
    echo "FAIL: $label (expected rc=$want, got rc=$got)" >&2
    exit 1
  fi
}

# CLI flags
expect_rc 0 "--help exits 0" "$checker" --help
expect_rc 2 "unknown flag exits 2" "$checker" --not-a-flag
expect_rc 2 "extra positional arg exits 2" "$checker" "$tmp" "$tmp"
expect_rc 2 "missing root dir exits 2" "$checker" "$tmp/does-not-exist"

# Clean layout passes
clean="$tmp/clean"
mkdir -p "$clean/core/model/src/main/kotlin" "$clean/core/database/src/commonMain/kotlin"
cat > "$clean/core/model/src/main/kotlin/Ok.kt" <<'EOF'
package dev.example

import kotlinx.datetime.Instant

data class Ok(val at: Instant)
EOF
cat > "$clean/core/database/src/commonMain/kotlin/Db.kt" <<'EOF'
package dev.example.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [], version = 1)
abstract class Db : RoomDatabase()
EOF
expect_rc 0 "clean core/model and room commonMain pass" "$checker" "$clean"

# Each forbidden import family fails
forbidden_imports=(
  "import android.content.Context"
  "import androidx.lifecycle.ViewModel"
  "import java.time.Instant"
  "import java.math.BigDecimal"
  "import java.util.Date"
  "import java.util.UUID"
  "import java.util.Base64"
  "import java.util.SecureRandom"
  "import dagger.hilt.android.AndroidEntryPoint"
  "import okhttp3.OkHttpClient"
  "import javax.crypto.Cipher"
)
idx=0
for imp in "${forbidden_imports[@]}"; do
  idx=$((idx + 1))
  case_dir="$tmp/bad-$idx"
  mkdir -p "$case_dir/core/model/src/main/kotlin"
  printf 'package dev.example\n\n%s\n' "$imp" > "$case_dir/core/model/src/main/kotlin/Bad.kt"
  expect_rc 1 "rejects '$imp'" "$checker" "$case_dir"
done

# Non-room androidx import in core/database/src/commonMain fails
bad_db="$tmp/bad-db"
mkdir -p "$bad_db/core/database/src/commonMain/kotlin"
printf 'package dev.example.db\n\nimport androidx.sqlite.db.SupportSQLiteDatabase\n' > "$bad_db/core/database/src/commonMain/kotlin/BadDb.kt"
expect_rc 1 "rejects non-room androidx import in core/database commonMain" "$checker" "$bad_db"

# Material icons ban is opt-in
icons="$tmp/icons"
mkdir -p "$icons/feature/home/src/main/kotlin"
printf 'package dev.example.home\n\nimport androidx.compose.material.icons.Icons\n' > "$icons/feature/home/src/main/kotlin/Icon.kt"
expect_rc 0 "material icons allowed without flag" "$checker" "$icons"
expect_rc 1 "material icons rejected with --ban-material-icons" "$checker" --ban-material-icons "$icons"

# Canonical Android .editorconfig keeps ktlint/Kotlin settings aligned with root .editorconfig
for line in \
  'root = true' \
  'max_line_length = 120' \
  'ktlint_standard_no-wildcard-imports = enabled' \
  'ktlint_function_naming_ignore_when_annotated_with = Composable'; do
  grep -Fxq "$line" "$android_editorconfig" || {
    echo "FAIL: missing '$line' in $android_editorconfig" >&2
    exit 1
  }
done

kotlin_android="$(awk '/^\[\*\.\{kt,kts\}\]/{flag=1} flag' "$android_editorconfig")"
kotlin_root="$(awk '/^\[\*\.\{kt,kts\}\]/{flag=1} flag' "$root_editorconfig")"
if [ "$kotlin_android" != "$kotlin_root" ]; then
  echo "FAIL: [*.{kt,kts}] section in config/android/.editorconfig drifted from root .editorconfig" >&2
  exit 1
fi

echo "Shared Android tooling checks passed."
