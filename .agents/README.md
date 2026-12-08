# namespace-browser: agent harness

Generic Jahia rules and skills are in AIStartupKit (`../AIStartupKit/CLAUDE.md`, `.agents/rules/`,
`.agents/skills/`); this file holds what is specific to this module.

## What it is

An OSGi UI extension (Track 2 front end, Track 3 Java) adding one Server Settings route,
`administration-server-configuration:60`, backed by two GraphQL query fields (the list, and the details of one prefix for an expanded row).

| Part | Where |
|---|---|
| Aggregation (pure, unit tested) | `src/main/java/.../service/NamespaceInventory.java` |
| Platform reads (registry, modules, sites) | `src/main/java/.../service/PlatformNamespaces.java` |
| GraphQL fields `namespaceBrowserNamespaces`, `namespaceBrowserNamespaceDetails` | `src/main/java/.../graphql/NamespaceBrowserQueryExtension.java` |
| Screen | `src/javascript/NamespaceBrowser/NamespaceBrowser.jsx`; expanded row `NamespaceDetails.jsx` |
| CSV / JSON export, search | `src/javascript/NamespaceBrowser/report.js` (Vitest in `src/test/javascript`) |
| Labels EN / FR | `src/main/resources/javascript/locales/` |

## Decisions

- **Two sources compared.** `NodeTypeRegistry.getNamespaces()` is what the loaded definitions declare;
  the repository registry is read through `getProviderSession(defaultProvider)` of the caller's session
  (Jahia's own `JCRWorkspaceWrapper.getNamespaceRegistry()` is a wrapper, not Jackrabbit's registry). A
  prefix whose URI differs between the two blocks a module's definitions from deploying.
- **Permission:** server `admin`, on the route (`requiredPermission`) and on the field
  (`@GraphQLRequiresPermission`, checked on `/`). No system session.
- **Build:** webpack, because Jahia 8.2.3.x targets run app-shell 3. Move to Vite with
  `jahia-dev-migrate-ui-extension` once every target runs app-shell 4.
- **Field names** are prefixed `namespaceBrowser`: on graphql-dxm-provider before 3.11.0 a duplicate
  field stops the whole GraphQL API.
- **Expanded rows:** Moonstone `DataTable` `isStructured` with one `subRows` entry per row; the details
  render in the first cell, which CSS stretches to the full row while the other cells are hidden. The
  details are fetched only when a row opens. Nested tables page above 10 rows.
- **Refusals** throw `BaseGqlClientException` (graphql-java is a provided dependency so javac resolves
  the constructor; the bundle imports no `graphql` package).
- **No content type**, so no CND, resource bundle or content type icons.

## Verify

- `mvn clean package` (Maven 3.8): Java tests, Vitest, webpack; the jar holds `javascript/apps/remoteEntry.js`
  and `package.json`.
- Query the field as root (list) and as a guest or a non-admin (`GqlAccessDeniedException`).
- Open Administration > Server > Configuration > Namespaces at a 1900 px window: cards full width,
  search, filter, pagination, both exports; expand `ctpl` (Node types pager 1-10 of 37) by click and Enter.

## Release

The channel is a signed tag and a GitHub release with the jar built by CI (never Nexus, never
`release:perform`, never a laptop build). `main` is under the Jahia org ruleset (pull request, signed
commits, no force push), so `release:prepare` cannot push its version commits: versions move in pull
requests.

1. Every pull request carries a `.chachalog/<change>.md` fragment (`namespace-browser: patch|minor|major`,
   one sentence; `.github/changelog-fragments.md`) and the README and `docs/` lines it changes. A push to
   `main` makes `Chachalog - Prepare Changelog` open or update the bot pull request "chore: release
   namespace-browser @ vX.Y.Z" (branch `release`), which writes the `CHANGELOG.md` section and
   `.chachalog/.version`. Chachalog creates no GitHub release.
2. The version pull request moves `pom.xml` and `package.json` to `X.Y.Z` (`package.json` is copied
   into the jar). Before the push: `mvn clean package` green, `sonar-gate` at `PASS`, the
   `jahia-security-scan` rules clean (`semgrep scan --config
   ../jahia-security-scan/tools/semgrep-harness/rules/jahia .`, excluding `node_modules`, `node`,
   `target` and `src/main/resources/javascript/apps`). Once it is merged, merge the bot release pull
   request.
3. `git tag -s namespace-browser-X.Y.Z <merge sha of the bot pull request>` and push the tag.
4. Build the jar in CI from the tag: `gh workflow run build.yml --ref namespace-browser-X.Y.Z`, then
   `gh run download <run id> -n namespace-browser-bundle`. Check the manifest: version X.Y.Z, no
   `Jahia-Source-Folders`.
5. `gh release create namespace-browser-X.Y.Z <jar> --notes-file <the CHANGELOG section>`, a full
   release (not a prerelease): `docs-academy-publish.yml` then pushes `docs/` to the Academy (the
   guide's front matter says `publish: false` until the Academy team places and publishes the page).
6. A pull request moves `pom.xml` and `package.json` to `X.Y.(Z+1)-SNAPSHOT`.
7. Update the Store pack (`../store-submissions/namespace-browser/`): the CI jar, `listing.html`
   (upload facts, description, change log), screenshots when the screen changed.
