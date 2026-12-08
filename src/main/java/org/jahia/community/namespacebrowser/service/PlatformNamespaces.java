package org.jahia.community.namespacebrowser.service;

import org.jahia.community.namespacebrowser.model.ItemInfo;
import org.jahia.community.namespacebrowser.model.ModuleInfo;
import org.jahia.community.namespacebrowser.model.NamespaceDetails;
import org.jahia.community.namespacebrowser.model.NamespaceInfo;
import org.jahia.community.namespacebrowser.model.NodeTypeInfo;
import org.jahia.community.namespacebrowser.service.NamespaceInventory.ItemEntry;
import org.jahia.community.namespacebrowser.service.NamespaceInventory.TypeEntry;
import org.jahia.data.templates.JahiaTemplatesPackage;
import org.jahia.registries.ServicesRegistry;
import org.jahia.services.content.JCRSessionFactory;
import org.jahia.services.content.JCRSessionWrapper;
import org.jahia.services.content.decorator.JCRSiteNode;
import org.jahia.services.content.nodetypes.ExtendedItemDefinition;
import org.jahia.services.content.nodetypes.ExtendedNodeType;
import org.jahia.services.content.nodetypes.ExtendedPropertyDefinition;
import org.jahia.services.content.nodetypes.NodeTypeRegistry;
import org.jahia.services.sites.JahiaSitesService;
import org.jahia.services.templates.JahiaTemplateManagerService;

import javax.jcr.NamespaceRegistry;
import javax.jcr.RepositoryException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Reads the namespaces of the platform from Jahia: the loaded definitions, the repository's registry
 * and the module packages. Every repository read goes through the session it is given, never a system
 * session. Stateless and thread-safe; the session passed in is used on the calling thread only.
 */
public final class PlatformNamespaces {

    private static final String RESIDUAL = "*";

    private PlatformNamespaces() {
    }

    /**
     * Lists every namespace prefix of the platform.
     *
     * @param session the caller's session
     * @return one entry per prefix, sorted by prefix
     * @throws RepositoryException when the repository's namespace registry cannot be read
     */
    public static List<NamespaceInfo> list(JCRSessionWrapper session) throws RepositoryException {
        NodeTypeRegistry registry = NodeTypeRegistry.getInstance();
        List<TypeEntry> types = new ArrayList<>();
        List<ItemEntry> items = new ArrayList<>();
        for (ExtendedNodeType type : registry.getAllNodeTypes()) {
            types.add(new TypeEntry(type.getName(), type.getPrefix(), type.getSystemId(), type.isMixin()));
            for (ExtendedItemDefinition item : type.getDeclaredItems()) {
                if (isNamed(item)) {
                    items.add(new ItemEntry(item.getPrefix()));
                }
            }
        }
        return NamespaceInventory.build(new HashMap<>(registry.getNamespaces()), repositoryNamespaces(session), types, items);
    }

    /**
     * Reads what the collapsible row of one namespace shows.
     *
     * @param session the caller's session
     * @param prefix  the prefix
     * @param locale  the language of the node type labels
     * @return the details, or {@code null} when no registry knows the prefix and no type uses it
     * @throws RepositoryException when the sites cannot be read
     */
    public static NamespaceDetails details(JCRSessionWrapper session, String prefix, Locale locale) throws RepositoryException {
        NodeTypeRegistry registry = NodeTypeRegistry.getInstance();
        List<NodeTypeInfo> nodeTypes = new ArrayList<>();
        List<ItemInfo> items = new ArrayList<>();
        Set<String> moduleIds = new TreeSet<>();
        for (ExtendedNodeType type : registry.getAllNodeTypes()) {
            String module = type.getSystemId();
            if (prefix.equals(type.getPrefix())) {
                nodeTypes.add(new NodeTypeInfo(type.getName(), label(type, locale), module, type.isMixin(), type.isAbstract(),
                        Arrays.asList(type.getDeclaredSupertypeNames())));
                addModule(moduleIds, module);
            }
            for (ExtendedItemDefinition item : type.getDeclaredItems()) {
                if (isNamed(item) && prefix.equals(item.getPrefix())) {
                    items.add(new ItemInfo(item.getName(),
                            item instanceof ExtendedPropertyDefinition ? ItemInfo.Kind.PROPERTY : ItemInfo.Kind.CHILD_NODE,
                            type.getName(), module));
                    addModule(moduleIds, module);
                }
            }
        }
        if (nodeTypes.isEmpty() && items.isEmpty() && !registry.getNamespaces().containsKey(prefix)
                && !repositoryNamespaces(session).containsKey(prefix)) {
            return null;
        }
        nodeTypes.sort(Comparator.comparing((NodeTypeInfo t) -> String.valueOf(t.getModule())).thenComparing(NodeTypeInfo::getName));
        items.sort(Comparator.comparing(ItemInfo::getName).thenComparing(ItemInfo::getDeclaringType));
        return new NamespaceDetails(prefix, nodeTypes, items, modules(session, moduleIds));
    }

    private static boolean isNamed(ExtendedItemDefinition item) {
        return !item.isUnstructured() && item.getName() != null && !RESIDUAL.equals(item.getName());
    }

    private static void addModule(Set<String> moduleIds, String module) {
        if (module != null && !module.isEmpty()) {
            moduleIds.add(module);
        }
    }

    private static String label(ExtendedNodeType type, Locale locale) {
        String label = type.getLabel(locale);
        return label == null || label.equals(type.getName()) ? null : label;
    }

    private static Map<String, String> repositoryNamespaces(JCRSessionWrapper session) throws RepositoryException {
        NamespaceRegistry nsRegistry = session.getProviderSession(JCRSessionFactory.getInstance().getDefaultProvider())
                .getWorkspace().getNamespaceRegistry();
        Map<String, String> out = new HashMap<>();
        for (String prefix : nsRegistry.getPrefixes()) {
            out.put(prefix, nsRegistry.getURI(prefix));
        }
        return out;
    }

    private static List<ModuleInfo> modules(JCRSessionWrapper session, Set<String> moduleIds) throws RepositoryException {
        Map<String, Set<String>> sitesByModule = sitesByModule(session, moduleIds);
        JahiaTemplateManagerService templates = ServicesRegistry.getInstance().getJahiaTemplateManagerService();
        List<ModuleInfo> out = new ArrayList<>();
        for (String id : moduleIds) {
            out.add(moduleInfo(id, templates.getTemplatePackageById(id),
                    new ArrayList<>(sitesByModule.getOrDefault(id, new TreeSet<>()))));
        }
        return out;
    }

    /** The sites each of the given modules is installed on, as the caller's session sees them. */
    private static Map<String, Set<String>> sitesByModule(JCRSessionWrapper session, Set<String> moduleIds) throws RepositoryException {
        Map<String, Set<String>> sitesByModule = new TreeMap<>();
        for (JCRSiteNode site : JahiaSitesService.getInstance().getSitesNodeList(session)) {
            List<String> installed = site.getInstalledModules();
            if (installed == null) {
                continue;
            }
            for (String module : installed) {
                if (moduleIds.contains(module)) {
                    sitesByModule.computeIfAbsent(module, m -> new TreeSet<>()).add(site.getSiteKey());
                }
            }
        }
        return sitesByModule;
    }

    /** A module's name, version and state; the id alone when no package is deployed under it. */
    private static ModuleInfo moduleInfo(String id, JahiaTemplatesPackage pkg, List<String> sites) {
        if (pkg == null) {
            return new ModuleInfo(id, id, null, null, sites);
        }
        String version = pkg.getVersion() != null ? pkg.getVersion().toString() : null;
        String state = pkg.getState() != null && pkg.getState().getState() != null
                ? pkg.getState().getState().name() : null;
        return new ModuleInfo(id, pkg.getName(), version, state, sites);
    }
}
