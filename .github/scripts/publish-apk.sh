#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-2.0-only
# SCARY Web · Powered by SCARY · https://github.com/diamondrubinny/Scary · Copyright (C) 2026 diamondrubinny
#
# Publishes the APK a run built as the repository's latest release, under a file name that never changes, so that
# one address always gives the newest build:
#
#   https://github.com/<owner>/<repo>/releases/latest/download/scary-web.apk
#
#   publish-apk.sh <apk> <permanent|temporary>
#
# Each build gets a release of its own (tag apk-<build>, at the commit it was built from), made before the older
# ones are removed, so the address above never stops answering. The three newest builds are kept. Only releases this
# script made (tags of the form apk-<number>) are ever removed.
set -euo pipefail

apk="$1"
signing="$2"
keep=3

version=$(sed -n 's/^ *versionName = "\(.*\)".*/\1/p' android/app/build.gradle.kts)
[[ "$version" =~ ^[0-9]+(\.[0-9]+){1,3}$ ]] || { echo "::error::No version name in android/app/build.gradle.kts."; exit 1; }
[[ "$GITHUB_RUN_NUMBER" =~ ^[0-9]+$ ]] || { echo "::error::No build number."; exit 1; }

mkdir -p dist
cp "$apk" dist/scary-web.apk
sum=$(sha256sum dist/scary-web.apk | cut -d' ' -f1)

if [ "$signing" = "permanent" ]; then
  signing_en="Signed with this project's own key: it installs over an earlier build and keeps the library."
  signing_he="חתום במפתח של הפרויקט: מתקין מעל גרסה קודמת, והספרייה נשמרת."
else
  signing_en="**Signed with a temporary key.** It does not install over an earlier build: remove the earlier one first. Removing the app removes its library, so save a backup first (Settings, SCARY, Backup)."
  signing_he="**חתום במפתח זמני.** לא מתקין מעל גרסה קודמת: צריך להסיר אותה קודם. הסרת האפליקציה מוחקת את הספרייה, ולכן כדאי לשמור קודם גיבוי (הגדרות, SCARY, גיבוי)."
fi

sed -e "s|{{VERSION}}|${version}|g" -e "s|{{BUILD}}|${GITHUB_RUN_NUMBER}|g" -e "s|{{SHA}}|${GITHUB_SHA::7}|g" \
    -e "s|{{SUM}}|${sum}|g" -e "s|{{SIGNING_EN}}|${signing_en}|" -e "s|{{SIGNING_HE}}|${signing_he}|" \
    .github/apk-release-notes.md > dist/notes.md

tag="apk-${GITHUB_RUN_NUMBER}"
# The same run started again: its own release is made anew.
if gh release view "$tag" > /dev/null 2>&1; then gh release delete "$tag" --cleanup-tag --yes; fi

published=no
for attempt in 1 2 3; do
  if gh release create "$tag" dist/scary-web.apk --target "$GITHUB_SHA" --latest \
       --title "SCARY Web ${version} (build ${GITHUB_RUN_NUMBER})" --notes-file dist/notes.md; then
    published=yes
    break
  fi
  echo "::warning::Publishing ${tag} failed (attempt ${attempt}); trying again."
  sleep $((attempt * 20))
done
[ "$published" = yes ] || { echo "::error::The ${tag} release could not be published."; exit 1; }

# Older builds, beyond the newest ones. A build that could not be removed is left for the next run.
gh release list --limit 100 --json tagName --jq '.[].tagName' \
  | { grep -E '^apk-[0-9]+$' || true; } | sort -t- -k2 -n -r | tail -n +$((keep + 1)) \
  | while read -r old; do
      gh release delete "$old" --cleanup-tag --yes || echo "::warning::The ${old} release could not be removed."
    done

echo "Published: https://github.com/${GITHUB_REPOSITORY}/releases/latest/download/scary-web.apk (sha256 ${sum})"
