# Namespace Browser

A Jahia server administration screen, **Administration > Server > Configuration > Namespaces**, that
lists the JCR namespaces declared on the platform.

![The Namespaces screen: each prefix with its URI, modules, node type count and state](.github/images/01-namespaces-list.png)

For each prefix it shows:

- the URI, read twice: from the node type definitions Jahia loaded (`NodeTypeRegistry`) and from the
  JCR repository's own namespace registry;
- the modules whose node types are declared in the namespace, and how many node types and mixins;
- a state:

| State | Meaning |
|---|---|
| URI differs | The definitions and the repository give the prefix two different URIs. A module declaring the prefix cannot deploy its definitions until one of them is changed (the `se` prefix of jcontent-8232). |
| Not in repository | The loaded definitions declare the prefix, the repository does not hold it yet. |
| Properties only | No node type is declared in it, but loaded node types declare properties or child nodes named with it (`jcr:title`, `j:view`). |
| No node type | Registered, and nothing loaded uses it: a JCR built-in (`sv`, `xml`), or a prefix a removed module left behind. |
| In use | Registered, and node types are declared in it. |

Prefixes reserved by the JCR specification carry a **JCR** chip. Each row expands (click, Enter or
Space) into three tables:

- **Modules**: name, id, version, state, and the sites the module is installed on;
- **Node types**: every node type and mixin declared in the prefix, with its label in the UI language,
  its module, primary or mixin, abstract, and its declared supertypes;
- **Properties and child nodes**: the item definitions named with the prefix, whatever the namespace of
  the type declaring them (residual `*` definitions are left out).

![The ctpl row expanded: the classic-templates module with its version, state and sites, then its 37 node types](.github/images/02-namespace-details.png)

The screen has a search (prefix, URI, module, node type), a state filter, pagination, and
**Export CSV** / **Export JSON** of the whole list.

The administrator guide, with the states and how to diagnose a module whose definitions do not deploy,
is [`docs/namespace-browser.md`](docs/namespace-browser.md), published to the Jahia Academy.

## Install

Download `namespace-browser-<version>.jar` from the
[GitHub releases](https://github.com/Jahia/namespace-browser/releases) and deploy it from
Administration > Modules.

## Requirements

- Jahia 8.2.0.0 or later
- jContent 3.7 or later (Moonstone 2.20)
- graphql-dxm-provider

## Access

Only users holding the server `admin` permission see the menu entry, and the GraphQL fields check the
same permission on the server (`@GraphQLRequiresPermission("admin")`, checked on `/`). The repository
registry is read with the caller's own session.

## GraphQL

```graphql
query {
  namespaceBrowserNamespaces {
    prefix definitionsUri repositoryUri reserved modules nodeTypes mixinCount itemCount state
  }
  namespaceBrowserNamespaceDetails(prefix: "ctpl", language: "fr") {
    modules { id name version state sites }
    nodeTypes { name label module mixin abstractType supertypes }
    items { name kind declaringType module }
  }
}
```

## Build and deploy

Maven 3.8 and JDK 17 (`mise.toml`); the build runs the webpack build and the Java and front-end tests.

```bash
mvn clean package
```

Deploy `target/namespace-browser-<version>.jar` from Administration > Modules, or:

```bash
curl -u root:<password> -F bundle=@target/namespace-browser-1.0.0-SNAPSHOT.jar -F start=true http://localhost:8080/modules/api/bundles
```

## Contributing

Every pull request carries a changelog fragment in `.chachalog/` (how to write one:
[`.github/changelog-fragments.md`](.github/changelog-fragments.md)) and updates this README and
`docs/` where it changes what they describe. `docs/` is the Academy's folder: its Markdown is pushed to
the Academy on each release.

## Development

```bash
yarn install
yarn lint
yarn test
yarn build
```
