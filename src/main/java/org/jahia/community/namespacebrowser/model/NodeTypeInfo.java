package org.jahia.community.namespacebrowser.model;

import java.util.Collections;
import java.util.List;

/**
 * A node type declared in a namespace, as the details of the namespace show it. Immutable.
 */
public final class NodeTypeInfo {

    private final String name;
    private final String label;
    private final String module;
    private final boolean mixin;
    private final boolean abstractType;
    private final List<String> supertypes;

    /**
     * @param name         the qualified name
     * @param label        the label in the requested language, or {@code null}
     * @param module       the id of the declaring module, or {@code null}
     * @param mixin        whether the type is a mixin
     * @param abstractType whether the type is abstract
     * @param supertypes   the declared supertypes
     */
    public NodeTypeInfo(String name, String label, String module, boolean mixin, boolean abstractType, List<String> supertypes) {
        this.name = name;
        this.label = label;
        this.module = module;
        this.mixin = mixin;
        this.abstractType = abstractType;
        this.supertypes = Collections.unmodifiableList(supertypes);
    }

    /** @return the qualified name */
    public String getName() {
        return name;
    }

    /** @return the label in the requested language, or {@code null} */
    public String getLabel() {
        return label;
    }

    /** @return the id of the declaring module, or {@code null} */
    public String getModule() {
        return module;
    }

    /** @return whether the type is a mixin */
    public boolean isMixin() {
        return mixin;
    }

    /** @return whether the type is abstract */
    public boolean isAbstractType() {
        return abstractType;
    }

    /** @return the declared supertypes */
    public List<String> getSupertypes() {
        return supertypes;
    }
}
