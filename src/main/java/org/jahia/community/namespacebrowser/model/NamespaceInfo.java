package org.jahia.community.namespacebrowser.model;

import java.util.Collections;
import java.util.List;

/**
 * One namespace prefix as the platform knows it: the URI the loaded definitions give it, the URI
 * the repository holds for it, and the node types declared in it. Immutable, safe to share between
 * threads.
 */
public final class NamespaceInfo {

    /** What the screen says about a prefix, from the most to the least urgent. */
    public enum State {
        /** The definitions and the repository give the prefix two different URIs. */
        URI_MISMATCH,
        /** The loaded definitions declare the prefix, the repository does not hold it. */
        DEFINITIONS_ONLY,
        /** No node type is declared in it, but property or child node definitions are named with it ({@code j:}). */
        PROPERTIES_ONLY,
        /** Registered, but no loaded node type or item definition is named with it (an orphan prefix, or a JCR built-in). */
        NO_NODE_TYPE,
        /** Registered and used by at least one node type. */
        IN_USE
    }

    /** What uses a prefix: the node types declared in it, and the item definitions named with it. */
    public static final class Usage {
        private final List<String> modules;
        private final List<String> nodeTypes;
        private final int mixinCount;
        private final int itemCount;

        /**
         * @param modules    ids of the modules declaring node types in the namespace, sorted
         * @param nodeTypes  names of the node types declared in the namespace, sorted
         * @param mixinCount how many of those node types are mixins
         * @param itemCount  how many property and child node definitions, in any type, are named with the prefix
         */
        public Usage(List<String> modules, List<String> nodeTypes, int mixinCount, int itemCount) {
            this.modules = Collections.unmodifiableList(modules);
            this.nodeTypes = Collections.unmodifiableList(nodeTypes);
            this.mixinCount = mixinCount;
            this.itemCount = itemCount;
        }
    }

    private final String prefix;
    private final String definitionsUri;
    private final String repositoryUri;
    private final boolean reserved;
    private final List<String> modules;
    private final List<String> nodeTypes;
    private final int mixinCount;
    private final int itemCount;
    private final State state;

    /**
     * @param prefix         the prefix, empty for the default namespace
     * @param definitionsUri the URI of the prefix in the loaded definitions, or {@code null}
     * @param repositoryUri  the URI the repository holds for the prefix, or {@code null}
     * @param reserved       whether JCR reserves the prefix (jcr, nt, mix, sv, xml, rep, default)
     * @param usage          the node types and item definitions using the prefix
     * @param state          the state derived from the above
     */
    public NamespaceInfo(String prefix, String definitionsUri, String repositoryUri, boolean reserved,
                         Usage usage, State state) {
        this.prefix = prefix;
        this.definitionsUri = definitionsUri;
        this.repositoryUri = repositoryUri;
        this.reserved = reserved;
        this.modules = usage.modules;
        this.nodeTypes = usage.nodeTypes;
        this.mixinCount = usage.mixinCount;
        this.itemCount = usage.itemCount;
        this.state = state;
    }

    /** @return the prefix, empty for the default namespace */
    public String getPrefix() {
        return prefix;
    }

    /** @return the URI of the prefix in the loaded definitions, or {@code null} */
    public String getDefinitionsUri() {
        return definitionsUri;
    }

    /** @return the URI the repository holds for the prefix, or {@code null} */
    public String getRepositoryUri() {
        return repositoryUri;
    }

    /** @return whether JCR reserves the prefix */
    public boolean isReserved() {
        return reserved;
    }

    /** @return ids of the modules declaring node types in the namespace, sorted */
    public List<String> getModules() {
        return modules;
    }

    /** @return names of the node types declared in the namespace, sorted */
    public List<String> getNodeTypes() {
        return nodeTypes;
    }

    /** @return how many of the node types are mixins */
    public int getMixinCount() {
        return mixinCount;
    }

    /** @return how many property and child node definitions, in any type, are named with the prefix */
    public int getItemCount() {
        return itemCount;
    }

    /** @return the state of the prefix */
    public State getState() {
        return state;
    }
}
