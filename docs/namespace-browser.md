---
page:
  $path: /sites/academy/home/documentation/jahia/8_2/developer/namespace-browser
  jcr:title: Browsing the JCR namespaces of a platform
  j:templateName: documentation
content:
  $subpath: document-area/content
publish: false
---

The Namespace Browser module adds a server administration screen that lists every JCR namespace declared
on the platform: each prefix, its URI, the modules whose node types are declared in it, and whether the
loaded definitions and the repository agree on its URI.

Use it before deploying a module that declares a new prefix, to find which module owns a node type, or
to understand why a module's definitions refuse to deploy.

![The Namespaces screen: each prefix with its URI, modules, node type count and state](./img/namespaces-list.png)

### Requirements

- Jahia 8.2.0.0 or later
- jContent 3.7 or later
- graphql-dxm-provider (installed with Jahia)

The module needs no configuration file and no external service.

### Installing the module

1. Download `namespace-browser-<version>.jar` from the
   [GitHub releases](https://github.com/Jahia/namespace-browser/releases), or install it from the Jahia Store.
2. Go to **Administration > Server > Modules and Extensions > Modules**, tab **Installed modules**.
3. Under **Upload module from file**, click **Select module**, choose the jar and upload it.
4. The module shows in the list with the state **Started**.

The screen is a server screen: there is nothing to enable on a site.

### Opening the screen

Go to **Administration > Server > Configuration > Namespaces**.

Only users holding the server `admin` permission see the menu entry. The GraphQL fields behind the
screen check the same permission on the server, and the repository is read with the user's own session.

### Reading the list

Each row is a prefix:

| Column | What it shows |
| --- | --- |
| Prefix | The prefix. A **JCR** chip marks a prefix reserved by the JCR specification, which no module can declare. |
| URI | The URI read from the node type definitions Jahia loaded, and, when it differs, the URI the repository holds. |
| Modules | The modules whose node types are declared in the prefix. |
| Node types | How many node types are declared in the prefix, how many of them are mixins, and how many properties and child nodes of any type are named with it. |
| State | See below. |

The states:

| State | Meaning | What to do |
| --- | --- | --- |
| URI differs | The definitions and the repository give the prefix two different URIs. | A module declaring this prefix cannot deploy its definitions. Change the prefix or the URI in the module's CND so that it matches the repository. |
| Not in repository | The loaded definitions declare the prefix, the repository does not hold it yet. | Usually transient: the prefix is registered with the first definitions deployed. |
| Properties only | No node type is declared in the prefix, but properties or child nodes of other types are named with it (`jcr:title`, `j:view`). | Nothing. |
| No node type | Registered in the repository, and nothing loaded uses it. | A JCR built-in (`sv`, `xml`), or a prefix a removed module left behind. A repository never unregisters a prefix: a new module cannot reuse it with another URI. |
| In use | Registered, and node types are declared in it. | Nothing. |

The search field matches a prefix, a URI, a module or a node type. The state filter keeps one state.
**Export CSV** and **Export JSON** download the whole list, whatever the search and the filter.

### Details of a namespace

Click a row, or focus it and press Enter or Space, to expand it into three tables:

- **Modules**: name, id, version, state, and the sites the module is installed on.
- **Node types**: every node type and mixin declared in the prefix, with its label in the UI language, its
  module, primary type or mixin, abstract, and its declared supertypes.
- **Properties and child nodes**: the property and child node definitions named with the prefix,
  whatever the namespace of the type declaring them. Residual `*` definitions are left out.

![The ctpl row expanded: the classic-templates module with its version, state and sites, then its 37 node types](./img/namespace-details.png)

The details are read when the row opens. A table above 10 rows has its own pagination.

### Diagnosing a module whose definitions do not deploy

When a module's CND declares a prefix with a URI that the repository already holds for another URI,
Jahia refuses its definitions and the module's content types never show. To find the cause:

1. Filter the list on **URI differs**.
2. Read the two URIs of the prefix: the definitions show what the module declares, the repository what
   was registered first.
3. Expand the row: **Modules** lists who declares node types in the prefix.
4. Change the module's CND to use the repository's URI, or another prefix, and deploy it again.

### Using the GraphQL API

The screen reads two query fields, available to users holding the server `admin` permission:

```graphql
query {
  namespaceBrowserNamespaces {
    prefix definitionsUri repositoryUri reserved modules nodeTypes mixinCount itemCount state
  }
  namespaceBrowserNamespaceDetails(prefix: "ctpl", language: "en") {
    modules { id name version state sites }
    nodeTypes { name label module mixin abstractType supertypes }
    items { name kind declaringType module }
  }
}
```

`state` is one of `URI_MISMATCH`, `DEFINITIONS_ONLY`, `PROPERTIES_ONLY`, `NO_NODE_TYPE` and `IN_USE`.
