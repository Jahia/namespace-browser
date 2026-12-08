package org.jahia.community.namespacebrowser.model;

/**
 * A property or child node definition named with a namespace's prefix, in any node type. Immutable.
 */
public final class ItemInfo {

    /** What the definition declares. */
    public enum Kind {
        /** A property definition. */
        PROPERTY,
        /** A child node definition. */
        CHILD_NODE
    }

    private final String name;
    private final Kind kind;
    private final String declaringType;
    private final String module;

    /**
     * @param name          the qualified name of the item, {@code j:view}
     * @param kind          property or child node
     * @param declaringType the node type declaring it
     * @param module        the id of the module declaring that type, or {@code null}
     */
    public ItemInfo(String name, Kind kind, String declaringType, String module) {
        this.name = name;
        this.kind = kind;
        this.declaringType = declaringType;
        this.module = module;
    }

    /** @return the qualified name of the item */
    public String getName() {
        return name;
    }

    /** @return property or child node */
    public Kind getKind() {
        return kind;
    }

    /** @return the node type declaring it */
    public String getDeclaringType() {
        return declaringType;
    }

    /** @return the id of the module declaring the type, or {@code null} */
    public String getModule() {
        return module;
    }
}
