# Releasing

Releases are driven entirely by GitHub Releases. There are no release commits: the version
is taken from the release tag.

## Cutting a release

1. Make sure `main` is green and the README's "Migrating from …" section describes any
   breaking changes.
2. On GitHub, draft a new release:
   - **Tag:** `vX.Y` or `vX.Y.Z` (for example `v0.8`), created from `main`.
   - **Release notes:** click *Generate release notes*. Pull requests are grouped by label
     (see `.github/release.yml`); add highlights or migration notes by hand if needed.
   - Tick *Set as a pre-release* for versions such as `v0.9.0-rc1`.
3. Publish the release. The [Publish workflow](.github/workflows/publish.yml) then:
   1. derives the version from the tag (`v0.8` → `0.8`) and rejects tags that are not
      release versions,
   2. builds and runs all tests against that version,
   3. signs, uploads and **automatically releases** the artifacts on Maven Central,
   4. for full releases only, opens a pull request that points the README's installation
      snippets at the new version and bumps `gradle.properties` to the next minor snapshot.
4. Review and merge the post-release pull request.

Artifacts usually appear on Maven Central within about 30 minutes of the workflow finishing.
A published version cannot be replaced or deleted. If something is wrong, release a new
version.

## Versions

- `gradle.properties` holds the development version (`X.Y-SNAPSHOT`) used for local builds.
  Release builds override it with `-Pversion`/`ORG_GRADLE_PROJECT_version`.
- The post-release pull request bumps the snapshot only if it still names the version just
  released. To skip ahead (for example to `1.0-SNAPSHOT`), edit `gradle.properties` by hand.

## One-time repository setup

- **Secrets** used by the Publish workflow: `MAVEN_CENTRAL_USERNAME`,
  `MAVEN_CENTRAL_PASSWORD` (a Central Portal user token), `SIGNING_KEY_ID`,
  `SIGNING_PASSWORD`, `GPG_KEY_CONTENTS`.
- **Settings → Actions → General → Workflow permissions:** enable *Allow GitHub Actions to
  create and approve pull requests*, so that the post-release pull request can be opened.
- **Labels** for release notes: `breaking-change` (create it), `enhancement`, `bug`,
  `documentation`, `dependencies` (GitHub and Dependabot defaults).

Pull requests opened by the workflow do not trigger the CI workflow themselves, because
GitHub does not start workflows for events caused by `GITHUB_TOKEN`. They only touch the
README and `gradle.properties`, so this is harmless. If branch protection requires status
checks, push an empty commit to the branch or merge with admin rights.
