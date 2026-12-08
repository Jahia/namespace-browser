package org.jahia.community.namespacebrowser.graphql;

import org.jahia.modules.graphql.provider.dxm.DXGraphQLExtensionsProvider;
import org.osgi.service.component.annotations.Component;

/**
 * Registers this bundle with graphql-dxm-provider so its {@code @GraphQLTypeExtension} classes are
 * scanned. Marker component, no state.
 */
@Component(service = DXGraphQLExtensionsProvider.class, immediate = true)
public class NamespaceBrowserGraphQLExtensionsProvider implements DXGraphQLExtensionsProvider {
}
