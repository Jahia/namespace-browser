package org.jahia.community.namespacebrowser.model;

import java.util.Collections;
import java.util.List;

/**
 * A module declaring node types or item definitions in a namespace. Immutable.
 */
public final class ModuleInfo {

    private final String id;
    private final String name;
    private final String version;
    private final String state;
    private final List<String> sites;

    /**
     * @param id      the module id
     * @param name    the module name, the id when the platform knows no package for it
     * @param version the active version, or {@code null} (Jahia core)
     * @param state   the module state ({@code STARTED}...), or {@code null} (Jahia core)
     * @param sites   keys of the sites the module is enabled on, sorted
     */
    public ModuleInfo(String id, String name, String version, String state, List<String> sites) {
        this.id = id;
        this.name = name;
        this.version = version;
        this.state = state;
        this.sites = Collections.unmodifiableList(sites);
    }

    /** @return the module id */
    public String getId() {
        return id;
    }

    /** @return the module name */
    public String getName() {
        return name;
    }

    /** @return the active version, or {@code null} */
    public String getVersion() {
        return version;
    }

    /** @return the module state, or {@code null} */
    public String getState() {
        return state;
    }

    /** @return keys of the sites the module is enabled on, sorted */
    public List<String> getSites() {
        return sites;
    }
}
