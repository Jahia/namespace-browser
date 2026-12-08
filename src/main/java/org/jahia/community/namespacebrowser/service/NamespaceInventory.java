package org.jahia.community.namespacebrowser.service;

import org.jahia.community.namespacebrowser.model.NamespaceInfo;
import org.jahia.community.namespacebrowser.model.NamespaceInfo.State;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Builds the namespace list from the two registries and the loaded node types. Pure function, no
 * JCR access: the caller reads the registries with its own session. Stateless and thread-safe.
 */
public final class NamespaceInventory {

    /** Prefixes JCR reserves for itself (JCR 2.0 section 3.5.1) and the default namespace. */
    public static final Set<String> RESERVED_PREFIXES =
            Collections.unmodifiableSet(new HashSet<>(Arrays.asList("", "jcr", "nt", "mix", "sv", "xml", "xmlns", "rep")));

    /** A loaded node type, reduced to what the inventory needs. */
    public static final class TypeEntry {
        private final String name;
        private final String prefix;
        private final String module;
        private final boolean mixin;

        /**
         * @param name   the qualified name, {@code jnt:page}
         * @param prefix the prefix of the name, {@code jnt}
         * @param module the id of the module declaring the type, or {@code null}
         * @param mixin  whether the type is a mixin
         */
        public TypeEntry(String name, String prefix, String module, boolean mixin) {
            this.name = name;
            this.prefix = prefix == null ? "" : prefix;
            this.module = module;
            this.mixin = mixin;
        }
    }

    /** A property or child node definition, reduced to the prefix of its name. */
    public static final class ItemEntry {
        private final String prefix;

        /**
         * @param prefix the prefix of the item's name, {@code j} for {@code j:view}
         */
        public ItemEntry(String prefix) {
            this.prefix = prefix == null ? "" : prefix;
        }
    }

    private static final class Accumulator {
        private final Set<String> modules = new TreeSet<>();
        private final Set<String> nodeTypes = new TreeSet<>();
        private int mixins;
        private int items;
    }

    private NamespaceInventory() {
    }

    /**
     * Merges the two registries and the node types into one entry per prefix, sorted by prefix.
     *
     * @param definitions the prefix to URI map of the loaded definitions ({@code NodeTypeRegistry})
     * @param repository  the prefix to URI map the repository holds
     * @param types       the loaded node types
     * @param items       the named property and child node definitions of the loaded types
     * @return one entry per prefix known to either registry or used by a type, sorted by prefix
     */
    public static List<NamespaceInfo> build(Map<String, String> definitions, Map<String, String> repository,
                                            Iterable<TypeEntry> types, Iterable<ItemEntry> items) {
        Map<String, Accumulator> byPrefix = new TreeMap<>();
        for (String prefix : definitions.keySet()) {
            byPrefix.computeIfAbsent(prefix, p -> new Accumulator());
        }
        for (String prefix : repository.keySet()) {
            byPrefix.computeIfAbsent(prefix, p -> new Accumulator());
        }
        for (TypeEntry type : types) {
            Accumulator acc = byPrefix.computeIfAbsent(type.prefix, p -> new Accumulator());
            acc.nodeTypes.add(type.name);
            if (type.module != null && !type.module.isEmpty()) {
                acc.modules.add(type.module);
            }
            if (type.mixin) {
                acc.mixins++;
            }
        }
        for (ItemEntry item : items) {
            Accumulator acc = byPrefix.get(item.prefix);
            if (acc != null) {
                acc.items++;
            }
        }
        List<NamespaceInfo> out = new ArrayList<>(byPrefix.size());
        for (Map.Entry<String, Accumulator> entry : byPrefix.entrySet()) {
            String prefix = entry.getKey();
            Accumulator acc = entry.getValue();
            String definitionsUri = definitions.get(prefix);
            String repositoryUri = repository.get(prefix);
            out.add(new NamespaceInfo(prefix, definitionsUri, repositoryUri, RESERVED_PREFIXES.contains(prefix),
                    new NamespaceInfo.Usage(new ArrayList<>(acc.modules), new ArrayList<>(acc.nodeTypes), acc.mixins, acc.items),
                    state(definitionsUri, repositoryUri, acc.nodeTypes.isEmpty(), acc.items == 0)));
        }
        return out;
    }

    private static State state(String definitionsUri, String repositoryUri, boolean noType, boolean noItem) {
        if (definitionsUri != null && repositoryUri != null && !definitionsUri.equals(repositoryUri)) {
            return State.URI_MISMATCH;
        }
        if (definitionsUri != null && repositoryUri == null) {
            return State.DEFINITIONS_ONLY;
        }
        if (!noType) {
            return State.IN_USE;
        }
        return noItem ? State.NO_NODE_TYPE : State.PROPERTIES_ONLY;
    }
}
