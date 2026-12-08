# Changelog fragments

The changelog of this module is assembled from fragment files in `.chachalog/`. The
`Chachalog - Prepare Changelog` workflow aggregates them into `CHANGELOG.md` and opens a release
pull request ("chore: release namespace-browser @ vX.Y.Z", branch `release`) that also bumps
`.chachalog/.version`.

Add one fragment per pull request, CI and docs changes included. Name the file after the change it
describes (`uri-mismatch-banner.md`, `csv-export-columns.md`): two pull requests in flight must not
pick the same name.

```markdown
---
# Allowed version bumps: patch, minor, major
namespace-browser: patch
---

Added the sites of each module to the expanded row of a namespace.
```

- The package name is always `namespace-browser`.
- The bump matches the version line in development, read from the `-SNAPSHOT` in `pom.xml`
  (`1.1.0-SNAPSHOT` is `minor`, `1.0.1-SNAPSHOT` is `patch`, a breaking change is `major`).
- The note is one past-tense sentence under 120 characters: the outcome an administrator sees, no
  class or method names.

`.version` holds the last released version and is maintained by the release pull request.

This guide lives in `.github/` rather than in `.chachalog/`, because chachalog treats **every**
markdown file in that folder as a fragment: a README kept there is consumed and deleted by the
first release.
