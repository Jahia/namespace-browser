package org.jahia.community.namespacebrowser.graphql;

import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;
import graphql.annotations.annotationTypes.GraphQLNonNull;
import org.jahia.community.namespacebrowser.model.ItemInfo;
import org.jahia.community.namespacebrowser.model.ModuleInfo;
import org.jahia.community.namespacebrowser.model.NamespaceDetails;
import org.jahia.community.namespacebrowser.model.NodeTypeInfo;

import java.util.List;
import java.util.stream.Collectors;

/**
 * GraphQL view of what the collapsible row of a namespace shows. Wraps immutable models; thread-safe.
 */
@GraphQLName("NamespaceBrowserNamespaceDetails")
@GraphQLDescription("The node types, item definitions and modules of one namespace")
public class GqlNamespaceDetails {

    private final NamespaceDetails details;

    /**
     * @param details the details to expose
     */
    public GqlNamespaceDetails(NamespaceDetails details) {
        this.details = details;
    }

    /** @return the prefix */
    @GraphQLField
    @GraphQLName("prefix")
    @GraphQLNonNull
    @GraphQLDescription("The prefix")
    public String prefix() {
        return details.getPrefix();
    }

    /** @return node types declared in the namespace */
    @GraphQLField
    @GraphQLName("nodeTypes")
    @GraphQLNonNull
    @GraphQLDescription("Node types declared in the namespace, sorted by module then name")
    public List<NodeType> nodeTypes() {
        return details.getNodeTypes().stream().map(NodeType::new).collect(Collectors.toList());
    }

    /** @return item definitions named with the prefix */
    @GraphQLField
    @GraphQLName("items")
    @GraphQLNonNull
    @GraphQLDescription("Property and child node definitions named with the prefix, in any node type")
    public List<Item> items() {
        return details.getItems().stream().map(Item::new).collect(Collectors.toList());
    }

    /** @return modules declaring node types or items in the namespace */
    @GraphQLField
    @GraphQLName("modules")
    @GraphQLNonNull
    @GraphQLDescription("Modules declaring node types or item definitions in the namespace")
    public List<Module> modules() {
        return details.getModules().stream().map(Module::new).collect(Collectors.toList());
    }

    /** A node type of the namespace. */
    @GraphQLName("NamespaceBrowserNodeType")
    @GraphQLDescription("A node type declared in a namespace")
    public static class NodeType {
        private final NodeTypeInfo info;

        /**
         * @param info the node type
         */
        public NodeType(NodeTypeInfo info) {
            this.info = info;
        }

        /** @return the qualified name */
        @GraphQLField
        @GraphQLName("name")
        @GraphQLNonNull
        @GraphQLDescription("The qualified name")
        public String name() {
            return info.getName();
        }

        /** @return the label, or null */
        @GraphQLField
        @GraphQLName("label")
        @GraphQLDescription("The label in the requested language, null when the module gives none")
        public String label() {
            return info.getLabel();
        }

        /** @return the declaring module */
        @GraphQLField
        @GraphQLName("module")
        @GraphQLDescription("The id of the declaring module")
        public String module() {
            return info.getModule();
        }

        /** @return whether it is a mixin */
        @GraphQLField
        @GraphQLName("mixin")
        @GraphQLNonNull
        @GraphQLDescription("Whether the type is a mixin")
        public boolean mixin() {
            return info.isMixin();
        }

        /** @return whether it is abstract */
        @GraphQLField
        @GraphQLName("abstractType")
        @GraphQLNonNull
        @GraphQLDescription("Whether the type is abstract")
        public boolean abstractType() {
            return info.isAbstractType();
        }

        /** @return the declared supertypes */
        @GraphQLField
        @GraphQLName("supertypes")
        @GraphQLNonNull
        @GraphQLDescription("The declared supertypes")
        public List<String> supertypes() {
            return info.getSupertypes();
        }
    }

    /** An item definition named with the prefix. */
    @GraphQLName("NamespaceBrowserItem")
    @GraphQLDescription("A property or child node definition named with a namespace's prefix")
    public static class Item {
        private final ItemInfo info;

        /**
         * @param info the item definition
         */
        public Item(ItemInfo info) {
            this.info = info;
        }

        /** @return the qualified name */
        @GraphQLField
        @GraphQLName("name")
        @GraphQLNonNull
        @GraphQLDescription("The qualified name of the item")
        public String name() {
            return info.getName();
        }

        /** @return PROPERTY or CHILD_NODE */
        @GraphQLField
        @GraphQLName("kind")
        @GraphQLNonNull
        @GraphQLDescription("PROPERTY or CHILD_NODE")
        public String kind() {
            return info.getKind().name();
        }

        /** @return the declaring node type */
        @GraphQLField
        @GraphQLName("declaringType")
        @GraphQLNonNull
        @GraphQLDescription("The node type declaring the item")
        public String declaringType() {
            return info.getDeclaringType();
        }

        /** @return the module of the declaring type */
        @GraphQLField
        @GraphQLName("module")
        @GraphQLDescription("The id of the module declaring that node type")
        public String module() {
            return info.getModule();
        }
    }

    /** A module declaring types or items in the namespace. */
    @GraphQLName("NamespaceBrowserModule")
    @GraphQLDescription("A module declaring node types or item definitions in a namespace")
    public static class Module {
        private final ModuleInfo info;

        /**
         * @param info the module
         */
        public Module(ModuleInfo info) {
            this.info = info;
        }

        /** @return the id */
        @GraphQLField
        @GraphQLName("id")
        @GraphQLNonNull
        @GraphQLDescription("The module id")
        public String id() {
            return info.getId();
        }

        /** @return the name */
        @GraphQLField
        @GraphQLName("name")
        @GraphQLNonNull
        @GraphQLDescription("The module name")
        public String name() {
            return info.getName();
        }

        /** @return the version, or null */
        @GraphQLField
        @GraphQLName("version")
        @GraphQLDescription("The active version, null for Jahia core")
        public String version() {
            return info.getVersion();
        }

        /** @return the state, or null */
        @GraphQLField
        @GraphQLName("state")
        @GraphQLDescription("The module state (STARTED, INSTALLED, ERROR_WITH_DEFINITIONS...), null for Jahia core")
        public String state() {
            return info.getState();
        }

        /** @return keys of the sites */
        @GraphQLField
        @GraphQLName("sites")
        @GraphQLNonNull
        @GraphQLDescription("Keys of the sites the module is enabled on")
        public List<String> sites() {
            return info.getSites();
        }
    }
}
