package org.jahia.community.namespacebrowser.service;

import org.jahia.community.namespacebrowser.model.NamespaceInfo;
import org.jahia.community.namespacebrowser.model.NamespaceInfo.State;
import org.jahia.community.namespacebrowser.service.NamespaceInventory.ItemEntry;
import org.jahia.community.namespacebrowser.service.NamespaceInventory.TypeEntry;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class NamespaceInventoryTest {

    private static Map<String, String> map(String... pairs) {
        Map<String, String> out = new HashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            out.put(pairs[i], pairs[i + 1]);
        }
        return out;
    }

    private static NamespaceInfo find(List<NamespaceInfo> list, String prefix) {
        return list.stream().filter(n -> n.getPrefix().equals(prefix)).findFirst()
                .orElseThrow(() -> new AssertionError("no entry for " + prefix));
    }

    @Test
    public void mergesRegistriesAndTypesSortedByPrefix() {
        List<NamespaceInfo> list = NamespaceInventory.build(
                map("jnt", "http://www.jahia.org/jahia/nt/1.0", "acme", "http://acme.example/nt"),
                map("jnt", "http://www.jahia.org/jahia/nt/1.0", "jcr", "http://www.jcp.org/jcr/1.0"),
                Arrays.asList(
                        new TypeEntry("jnt:page", "jnt", "system-jahia", false),
                        new TypeEntry("jnt:text", "jnt", "default", false),
                        new TypeEntry("jnt:page", "jnt", "system-jahia", false)),
                Collections.emptyList());
        assertEquals(Arrays.asList("acme", "jcr", "jnt"), list.stream().map(NamespaceInfo::getPrefix).collect(Collectors.toList()));
        NamespaceInfo jnt = find(list, "jnt");
        assertEquals(State.IN_USE, jnt.getState());
        assertEquals(Arrays.asList("default", "system-jahia"), jnt.getModules());
        assertEquals(Arrays.asList("jnt:page", "jnt:text"), jnt.getNodeTypes());
        assertFalse(jnt.isReserved());
    }

    @Test
    public void flagsUriMismatchFirst() {
        List<NamespaceInfo> list = NamespaceInventory.build(map("se", "http://new.example/se"),
                map("se", "http://old.example/se"),
                Collections.singletonList(new TypeEntry("se:thing", "se", "my-module", true)), Collections.emptyList());
        NamespaceInfo se = find(list, "se");
        assertEquals(State.URI_MISMATCH, se.getState());
        assertEquals(1, se.getMixinCount());
    }

    @Test
    public void tellsOrphanAndDefinitionsOnlyPrefixes() {
        List<NamespaceInfo> list = NamespaceInventory.build(map("acme", "http://acme.example/nt"),
                map("old", "http://old.example/nt", "jcr", "http://www.jcp.org/jcr/1.0"),
                Collections.emptyList(), Collections.emptyList());
        assertEquals(State.DEFINITIONS_ONLY, find(list, "acme").getState());
        assertNull(find(list, "acme").getRepositoryUri());
        assertEquals(State.NO_NODE_TYPE, find(list, "old").getState());
        assertTrue(find(list, "jcr").isReserved());
    }

    @Test
    public void keepsTypesWhosePrefixNoRegistryKnows() {
        List<NamespaceInfo> list = NamespaceInventory.build(map(), map(),
                Collections.singletonList(new TypeEntry("x:y", "x", null, false)), Collections.emptyList());
        NamespaceInfo x = find(list, "x");
        assertEquals(State.IN_USE, x.getState());
        assertTrue(x.getModules().isEmpty());
    }

    @Test
    public void tellsPrefixesUsedOnlyByItemDefinitions() {
        List<NamespaceInfo> list = NamespaceInventory.build(map("j", "http://www.jahia.org/jahia/1.0", "jnt", "http://www.jahia.org/jahia/nt/1.0"),
                map("j", "http://www.jahia.org/jahia/1.0", "jnt", "http://www.jahia.org/jahia/nt/1.0"),
                Collections.singletonList(new TypeEntry("jnt:page", "jnt", "default", false)),
                Arrays.asList(new ItemEntry("j"), new ItemEntry("j"), new ItemEntry("jcr"), new ItemEntry(null)));
        NamespaceInfo j = find(list, "j");
        assertEquals(State.PROPERTIES_ONLY, j.getState());
        assertEquals(2, j.getItemCount());
        assertEquals(State.IN_USE, find(list, "jnt").getState());
        assertEquals(0, find(list, "jnt").getItemCount());
    }
}
