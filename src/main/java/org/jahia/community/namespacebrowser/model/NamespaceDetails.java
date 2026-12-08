package org.jahia.community.namespacebrowser.model;

import java.util.Collections;
import java.util.List;

/**
 * What the collapsible row of a namespace shows: its node types, the item definitions named with its
 * prefix, and the modules declaring either. Immutable.
 */
public final class NamespaceDetails {

    private final String prefix;
    private final List<NodeTypeInfo> nodeTypes;
    private final List<ItemInfo> items;
    private final List<ModuleInfo> modules;

    /**
     * @param prefix    the prefix
     * @param nodeTypes node types declared in the namespace, sorted by module then name
     * @param items     item definitions named with the prefix, sorted by name then declaring type
     * @param modules   modules declaring either, sorted by id
     */
    public NamespaceDetails(String prefix, List<NodeTypeInfo> nodeTypes, List<ItemInfo> items, List<ModuleInfo> modules) {
        this.prefix = prefix;
        this.nodeTypes = Collections.unmodifiableList(nodeTypes);
        this.items = Collections.unmodifiableList(items);
        this.modules = Collections.unmodifiableList(modules);
    }

    /** @return the prefix */
    public String getPrefix() {
        return prefix;
    }

    /** @return node types declared in the namespace */
    public List<NodeTypeInfo> getNodeTypes() {
        return nodeTypes;
    }

    /** @return item definitions named with the prefix */
    public List<ItemInfo> getItems() {
        return items;
    }

    /** @return modules declaring node types or items in the namespace */
    public List<ModuleInfo> getModules() {
        return modules;
    }
}
