import React from 'react';
import PropTypes from 'prop-types';
import {useQuery} from '@apollo/client';
import {useTranslation} from 'react-i18next';
import {Chip, DataTable, Loader, Typography} from '@jahia/moonstone';
import {DETAILS_QUERY} from './namespaces.gql';
import styles from './NamespaceBrowser.module.css';

const NS = 'namespace-browser';

const uiLanguage = i18nLanguage => globalThis.jahia?.reduxStore?.getState?.()?.uilang || i18nLanguage || 'en';

const Text = ({children, caption}) => (
    <div className={styles.cellText}>
        <Typography variant={caption ? 'caption' : 'body'}>{children}</Typography>
    </div>
);

Text.propTypes = {children: PropTypes.node, caption: PropTypes.bool};

const Section = ({title, count, children}) => (
    <section className={styles.detailsSection}>
        <Typography component="h3" variant="subheading" weight="bold">{`${title} (${count})`}</Typography>
        {children}
    </section>
);

Section.propTypes = {title: PropTypes.string.isRequired, count: PropTypes.number.isRequired, children: PropTypes.node};

const Table = ({data, columns, t}) => (
    <div className={styles.tableBox}>
        <DataTable
            className={styles.nestedTable}
            primaryKey="rowId"
            data={data}
            columns={columns}
            enablePagination={data.length > 10}
            defaultItemsPerPage={10}
            itemsPerPageOptions={[10, 25, 50]}
            i18n={{itemsPerPage: t(`${NS}:pagination.itemsPerPage`), of: t(`${NS}:pagination.of`)}}
        />
    </div>
);

Table.propTypes = {data: PropTypes.array.isRequired, columns: PropTypes.array.isRequired, t: PropTypes.func.isRequired};

const moduleColumns = t => [
    {
        key: 'name',
        label: t(`${NS}:details.module`),
        width: 'calc((100% - 300px) * 0.4)',
        render: ({data: m}) => (
            <div className={styles.cellText}>
                <Typography>{m.name}</Typography>
                {m.name !== m.id && <Typography variant="caption">{m.id}</Typography>}
            </div>
        )
    },
    {key: 'version', label: t(`${NS}:details.version`), width: '140px', render: ({data: m}) => <Text>{m.version || t(`${NS}:details.core`)}</Text>},
    {
        key: 'state',
        label: t(`${NS}:column.state`),
        width: '160px',
        render: ({data: m}) => (m.state ? <Chip color={m.state === 'STARTED' ? 'success' : 'warning'} label={m.state}/> : <Text>{t(`${NS}:details.core`)}</Text>)
    },
    {
        key: 'sites',
        label: t(`${NS}:details.sites`),
        width: 'calc((100% - 300px) * 0.6)',
        render: ({data: m}) => <Text>{m.sites.length > 0 ? m.sites.join(', ') : t(`${NS}:details.noSite`)}</Text>
    }
];

const typeColumns = t => [
    {
        key: 'name',
        label: t(`${NS}:details.nodeType`),
        width: 'calc((100% - 180px) * 0.35)',
        render: ({data: nt}) => (
            <div className={styles.cellText}>
                <Typography>{nt.name}</Typography>
                {nt.label && <Typography variant="caption">{nt.label}</Typography>}
            </div>
        )
    },
    {key: 'module', label: t(`${NS}:details.module`), width: 'calc((100% - 180px) * 0.25)', render: ({data: nt}) => <Text>{nt.module || t(`${NS}:modules.none`)}</Text>},
    {
        key: 'mixin',
        label: t(`${NS}:details.kind`),
        width: '180px',
        render: ({data: nt}) => (
            <div className={styles.chips}>
                <Chip label={nt.mixin ? t(`${NS}:details.mixin`) : t(`${NS}:details.primary`)}/>
                {nt.abstractType && <Chip label={t(`${NS}:details.abstract`)}/>}
            </div>
        )
    },
    {key: 'supertypes', label: t(`${NS}:details.supertypes`), width: 'calc((100% - 180px) * 0.4)', render: ({data: nt}) => <Text caption>{nt.supertypes.join(', ')}</Text>}
];

const itemColumns = t => [
    {key: 'name', label: t(`${NS}:details.item`), width: 'calc((100% - 160px) * 0.35)', render: ({data: it}) => <Text>{it.name}</Text>},
    {
        key: 'kind',
        label: t(`${NS}:details.kind`),
        width: '160px',
        render: ({data: it}) => <Chip label={t(`${NS}:details.itemKind.${it.kind}`)}/>
    },
    {key: 'declaringType', label: t(`${NS}:details.declaringType`), width: 'calc((100% - 160px) * 0.35)', render: ({data: it}) => <Text>{it.declaringType}</Text>},
    {key: 'module', label: t(`${NS}:details.module`), width: 'calc((100% - 160px) * 0.3)', render: ({data: it}) => <Text>{it.module || t(`${NS}:modules.none`)}</Text>}
];

export const NamespaceDetails = ({prefix}) => {
    const {t, i18n} = useTranslation(NS);
    const {data, loading, error} = useQuery(DETAILS_QUERY, {variables: {prefix, language: uiLanguage(i18n?.language)}});

    if (loading) {
        return <div className={styles.center}><Loader size="small"/></div>;
    }
    if (error) {
        return <div role="alert"><Typography>{t(`${NS}:details.error`, {message: error.message})}</Typography></div>;
    }
    const details = data.namespaceBrowserNamespaceDetails;
    const modules = details.modules.map(m => ({...m, rowId: m.id}));
    const nodeTypes = details.nodeTypes.map(nt => ({...nt, rowId: nt.name}));
    const items = details.items.map((it, i) => ({...it, rowId: `${it.declaringType}/${it.name}/${it.kind}/${i}`}));

    return (
        <div className={styles.details}>
            <Section title={t(`${NS}:details.modules`)} count={modules.length}>
                {modules.length > 0 ? <Table data={modules} columns={moduleColumns(t)} t={t}/> : <Typography>{t(`${NS}:details.noModule`)}</Typography>}
            </Section>
            <Section title={t(`${NS}:details.nodeTypes`)} count={nodeTypes.length}>
                {nodeTypes.length > 0 ? <Table data={nodeTypes} columns={typeColumns(t)} t={t}/> : <Typography>{t(`${NS}:details.noNodeType`)}</Typography>}
            </Section>
            <Section title={t(`${NS}:details.items`)} count={items.length}>
                <Typography variant="caption">{t(`${NS}:details.itemsHelp`)}</Typography>
                {items.length > 0 ? <Table data={items} columns={itemColumns(t)} t={t}/> : <Typography>{t(`${NS}:details.noItem`)}</Typography>}
            </Section>
        </div>
    );
};

NamespaceDetails.propTypes = {prefix: PropTypes.string.isRequired};
