import React from 'react';
import i18next from 'i18next';
import {registry} from '@jahia/ui-extender';
import {Code} from '@jahia/moonstone';
import {NamespaceBrowser} from './NamespaceBrowser/NamespaceBrowser';

export default function registerNamespaceBrowser() {
    registry.add('callback', 'namespaceBrowser', {
        targets: ['jahiaApp-init:60'],
        callback: async () => {
            await i18next.loadNamespaces('namespace-browser');
            registry.add('adminRoute', 'namespaceBrowser', {
                targets: ['administration-server-configuration:60'],
                requiredPermission: 'admin',
                icon: <Code/>,
                label: 'namespace-browser:menu',
                isSelectable: true,
                render: () => <NamespaceBrowser/>
            });
        }
    });
}
