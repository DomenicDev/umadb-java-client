#!/usr/bin/env bash
# Updates the repository after version $1 has been published:
#   - points the README's Gradle and Maven snippets at the released version
#   - bumps gradle.properties to the next minor snapshot, unless it was already moved on
#
# Usage: post-release-update.sh <released-version>   (e.g. 0.8 or 0.8.1)
set -euo pipefail

version="${1:?usage: post-release-update.sh <released-version>}"
if [[ ! "$version" =~ ^[0-9]+\.[0-9]+(\.[0-9]+)?$ ]]; then
    echo "Not a release version: $version" >&2
    exit 1
fi

# README: Gradle coordinates and the Maven <version> directly following our artifactId.
perl -pi -e "s/(io\.github\.domenicdev:umadb-java-client:)[^\"')]+/\${1}${version}/g" README.md
perl -0pi -e "s|(<artifactId>umadb-java-client</artifactId>\s*<version>)[^<]+(</version>)|\${1}${version}\${2}|g" README.md

# gradle.properties: X.Y[.Z] -> X.(Y+1)-SNAPSHOT, but only while the snapshot still names the
# version just released, so a manual bump (e.g. straight to 1.0-SNAPSHOT) is left alone.
current="$(sed -n 's/^version=//p' gradle.properties)"
IFS=. read -r major minor _ <<< "$version"
if [[ "$current" == "${major}.${minor}-SNAPSHOT" || "$current" == "${version}-SNAPSHOT" ]]; then
    sed -i "s/^version=.*/version=${major}.$((minor + 1))-SNAPSHOT/" gradle.properties
fi
