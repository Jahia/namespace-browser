package org.jahia.community.namespacebrowser.graphql;

import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;
import graphql.annotations.annotationTypes.GraphQLNonNull;
import graphql.annotations.annotationTypes.GraphQLTypeExtension;
import org.jahia.community.namespacebrowser.model.NamespaceDetails;
import org.jahia.community.namespacebrowser.model.NamespaceInfo;
import org.jahia.community.namespacebrowser.service.PlatformNamespaces;
import org.jahia.modules.graphql.provider.dxm.BaseGqlClientException;
import org.jahia.modules.graphql.provider.dxm.DXGraphQLProvider;
import org.jahia.modules.graphql.provider.dxm.DataFetchingException;
import org.jahia.modules.graphql.provider.dxm.security.GraphQLRequiresPermission;
import org.jahia.services.content.JCRSessionFactory;
import org.jahia.utils.LanguageCodeConverters;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.RepositoryException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * The namespace queries of the Server Settings screen. Both need the server admin permission and read
 * the repository with the caller's own session, never a system session. Stateless.
 */
@GraphQLTypeExtension(DXGraphQLProvider.Query.class)
public final class NamespaceBrowserQueryExtension {

    private static final Logger logger = LoggerFactory.getLogger(NamespaceBrowserQueryExtension.class);
    private static final int MAX_PREFIX_LENGTH = 128;

    private NamespaceBrowserQueryExtension() {
    }

    /**
     * Lists every namespace prefix the platform knows, sorted by prefix.
     *
     * @return one entry per prefix of the loaded definitions, of the repository, or of a node type
     * @throws DataFetchingException when the repository's registry cannot be read
     */
    @GraphQLField
    @GraphQLName("namespaceBrowserNamespaces")
    @GraphQLNonNull
    @GraphQLDescription("Every JCR namespace prefix of the platform, with its URIs and the node types and modules using it; needs the server admin permission")
    @GraphQLRequiresPermission("admin")
    public static List<GqlNamespace> namespaceBrowserNamespaces() {
        try {
            List<GqlNamespace> out = new ArrayList<>();
            for (NamespaceInfo info : PlatformNamespaces.list(JCRSessionFactory.getInstance().getCurrentUserSession())) {
                out.add(new GqlNamespace(info));
            }
            return out;
        } catch (RepositoryException e) {
            logger.warn("Could not read the namespace registry of the repository: {}", e.toString());
            throw new DataFetchingException("The namespace registry of the repository could not be read");
        }
    }

    /**
     * Reads the node types, the item definitions and the modules of one namespace.
     *
     * @param prefix   the prefix, empty for the default namespace
     * @param language the language of the node type labels ({@code en}, {@code zh_CN})
     * @return the details of the namespace
     * @throws BaseGqlClientException when no registry knows the prefix
     * @throws DataFetchingException  when the repository cannot be read
     */
    @GraphQLField
    @GraphQLName("namespaceBrowserNamespaceDetails")
    @GraphQLNonNull
    @GraphQLDescription("The node types, item definitions and modules of one namespace; needs the server admin permission")
    @GraphQLRequiresPermission("admin")
    public static GqlNamespaceDetails namespaceBrowserNamespaceDetails(
            @GraphQLName("prefix") @GraphQLNonNull @GraphQLDescription("The prefix, empty for the default namespace") String prefix,
            @GraphQLName("language") @GraphQLDescription("Language of the node type labels, English when absent") String language) {
        if (prefix.length() > MAX_PREFIX_LENGTH) {
            throw new BaseGqlClientException("Unknown namespace prefix", null, Collections.emptyMap());
        }
        Locale locale = language == null || language.isEmpty() ? Locale.ENGLISH : LanguageCodeConverters.languageCodeToLocale(language);
        try {
            NamespaceDetails details = PlatformNamespaces.details(JCRSessionFactory.getInstance().getCurrentUserSession(), prefix, locale);
            if (details == null) {
                throw new BaseGqlClientException("Unknown namespace prefix", null, Collections.emptyMap());
            }
            return new GqlNamespaceDetails(details);
        } catch (RepositoryException e) {
            logger.warn("Could not read the details of namespace {}: {}", prefix, e.toString());
            throw new DataFetchingException("The details of the namespace could not be read");
        }
    }
}
