import {gql} from '@apollo/client';

export const NAMESPACES_QUERY = gql`
    query NamespaceBrowserNamespaces {
        namespaceBrowserNamespaces {
            prefix
            definitionsUri
            repositoryUri
            reserved
            modules
            nodeTypes
            mixinCount
            itemCount
            state
        }
    }
`;

export const DETAILS_QUERY = gql`
    query NamespaceBrowserNamespaceDetails($prefix: String!, $language: String) {
        namespaceBrowserNamespaceDetails(prefix: $prefix, language: $language) {
            prefix
            nodeTypes {
                name
                label
                module
                mixin
                abstractType
                supertypes
            }
            items {
                name
                kind
                declaringType
                module
            }
            modules {
                id
                name
                version
                state
                sites
            }
        }
    }
`;
