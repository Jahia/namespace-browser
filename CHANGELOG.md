# Changelog

## 1.0.1 (unreleased)

## 1.0.0 (2026-12-08)

- Server Settings screen listing the JCR namespaces of the platform: prefix, URI in the definitions and in
  the repository, modules and node types using it, state, search and state filter, CSV and JSON export.
- GraphQL field `namespaceBrowserNamespaces`, server `admin` permission.
- Expandable rows: modules (version, state, sites), node types (label, kind, supertypes) and the
  properties and child nodes named with the prefix; GraphQL field `namespaceBrowserNamespaceDetails`.
- State **Properties only** and an `itemCount` column for prefixes used only by item definitions.
