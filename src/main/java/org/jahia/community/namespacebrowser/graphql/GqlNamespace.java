package org.jahia.community.namespacebrowser.graphql;

import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;
import graphql.annotations.annotationTypes.GraphQLNonNull;
import org.jahia.community.namespacebrowser.model.NamespaceInfo;

import java.util.List;

/**
 * GraphQL view of one namespace prefix. Wraps an immutable {@link NamespaceInfo}; thread-safe.
 */
@GraphQLName("NamespaceBrowserNamespace")
@GraphQLDescription("A JCR namespace prefix as the platform knows it")
public class GqlNamespace {

    private final NamespaceInfo info;

    /**
     * @param info the namespace to expose
     */
    public GqlNamespace(NamespaceInfo info) {
        this.info = info;
    }

    /** @return the prefix, empty for the default namespace */
    @GraphQLField
    @GraphQLName("prefix")
    @GraphQLNonNull
    @GraphQLDescription("The prefix, empty for the default namespace")
    public String prefix() {
        return info.getPrefix();
    }

    /** @return the URI of the prefix in the loaded definitions, or null */
    @GraphQLField
    @GraphQLName("definitionsUri")
    @GraphQLDescription("The URI of the prefix in the node type definitions Jahia loaded, null when none declares it")
    public String definitionsUri() {
        return info.getDefinitionsUri();
    }

    /** @return the URI the repository holds for the prefix, or null */
    @GraphQLField
    @GraphQLName("repositoryUri")
    @GraphQLDescription("The URI the JCR repository holds for the prefix, null when it holds none")
    public String repositoryUri() {
        return info.getRepositoryUri();
    }

    /** @return whether JCR reserves the prefix */
    @GraphQLField
    @GraphQLName("reserved")
    @GraphQLNonNull
    @GraphQLDescription("Whether JCR reserves the prefix (jcr, nt, mix, sv, xml, xmlns, rep, the default namespace)")
    public boolean reserved() {
        return info.isReserved();
    }

    /** @return ids of the modules declaring node types in the namespace */
    @GraphQLField
    @GraphQLName("modules")
    @GraphQLNonNull
    @GraphQLDescription("Ids of the modules declaring node types in the namespace, sorted")
    public List<String> modules() {
        return info.getModules();
    }

    /** @return names of the node types declared in the namespace */
    @GraphQLField
    @GraphQLName("nodeTypes")
    @GraphQLNonNull
    @GraphQLDescription("Names of the node types declared in the namespace, sorted")
    public List<String> nodeTypes() {
        return info.getNodeTypes();
    }

    /** @return how many of the node types are mixins */
    @GraphQLField
    @GraphQLName("mixinCount")
    @GraphQLNonNull
    @GraphQLDescription("How many of the node types are mixins")
    public int mixinCount() {
        return info.getMixinCount();
    }

    /** @return how many item definitions are named with the prefix */
    @GraphQLField
    @GraphQLName("itemCount")
    @GraphQLNonNull
    @GraphQLDescription("How many property and child node definitions, in any node type, are named with the prefix")
    public int itemCount() {
        return info.getItemCount();
    }

    /** @return the state of the prefix */
    @GraphQLField
    @GraphQLName("state")
    @GraphQLNonNull
    @GraphQLDescription("URI_MISMATCH, DEFINITIONS_ONLY, PROPERTIES_ONLY, NO_NODE_TYPE or IN_USE")
    public String state() {
        return info.getState().name();
    }
}
