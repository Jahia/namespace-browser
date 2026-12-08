import React, {useEffect, useMemo, useRef, useState} from 'react';
import PropTypes from 'prop-types';
import {useQuery} from '@apollo/client';
import {useTranslation} from 'react-i18next';
import {
    Button,
    Chip,
    DataTable,
    Download,
    Dropdown,
    Header,
    LayoutContent,
    Loader,
    Pagination,
    Reload,
    SearchInput,
    Typography
} from '@jahia/moonstone';
import {NAMESPACES_QUERY} from './namespaces.gql';
import {NamespaceDetails} from './NamespaceDetails';
import {STATES, download, fileName, matches, toCsv, toJson, uriOf} from './report';
import styles from './NamespaceBrowser.module.css';

const NS = 'namespace-browser';
const ALL = 'ALL';
const STATE_COLORS = {
    URI_MISMATCH: 'warning',
    DEFINITIONS_ONLY: 'warning',
    PROPERTIES_ONLY: 'default',
    NO_NODE_TYPE: 'default',
    IN_USE: 'success'
};

const PrefixCell = ({ns, t}) => (
    <div className={styles.cellText}>
        <Typography weight="bold">{ns.prefix === '' ? t(`${NS}:prefix.default`) : ns.prefix}</Typography>
        {ns.reserved && <span title={t(`${NS}:prefix.reservedHelp`)}><Chip label={t(`${NS}:prefix.reserved`)}/></span>}
    </div>
);

PrefixCell.propTypes = {ns: PropTypes.object.isRequired, t: PropTypes.func.isRequired};

const UriCell = ({ns, t}) => {
    if (ns.state === 'URI_MISMATCH') {
        return (
            <div className={styles.cellText}>
                <Typography variant="caption">{t(`${NS}:uri.definitions`, {uri: ns.definitionsUri})}</Typography>
                <Typography variant="caption">{t(`${NS}:uri.repository`, {uri: ns.repositoryUri})}</Typography>
            </div>
        );
    }
    return <div className={styles.cellText}><Typography>{uriOf(ns) || t(`${NS}:uri.empty`)}</Typography></div>;
};

UriCell.propTypes = {ns: PropTypes.object.isRequired, t: PropTypes.func.isRequired};

const TypesCell = ({ns, t}) => (
    <div className={styles.cellText}>
        <Typography>{`${ns.nodeTypes.length}`}</Typography>
        {ns.mixinCount > 0 && <Typography variant="caption">{t(`${NS}:types.mixins`, {count: ns.mixinCount})}</Typography>}
        {ns.itemCount > 0 && <Typography variant="caption">{t(`${NS}:types.items`, {count: ns.itemCount})}</Typography>}
    </div>
);

TypesCell.propTypes = {ns: PropTypes.object.isRequired, t: PropTypes.func.isRequired};

// A details row renders the expanded namespace in its first cell (CSS stretches it over the row) and
// nothing in the others.
const renderDetails = ({data}) => <div className={styles.detailsRow}><NamespaceDetails prefix={data.prefix}/></div>;
const detailsFirst = render => context => (context.data.isDetails ? renderDetails(context) : render(context));
const mainOnly = render => context => (context.data.isDetails ? null : render(context));

export const NamespaceBrowser = () => {
    const {t} = useTranslation(NS);
    const {data, loading, error, refetch} = useQuery(NAMESPACES_QUERY, {fetchPolicy: 'network-only'});
    const [query, setQuery] = useState('');
    const [state, setState] = useState(ALL);
    const [page, setPage] = useState(1);
    const [perPage, setPerPage] = useState(25);
    const [expanded, setExpanded] = useState([]);
    const filterRef = useRef(null);

    // Moonstone's Dropdown takes no aria-label: its listbox would be named after the selected value
    useEffect(() => {
        filterRef.current?.querySelector('[role="listbox"]')?.setAttribute('aria-label', t(`${NS}:filter.state`));
    });

    const namespaces = useMemo(() => data?.namespaceBrowserNamespaces ?? [], [data]);
    const visible = useMemo(
        () => namespaces.filter(ns => (state === ALL || ns.state === state) && matches(ns, query)),
        [namespaces, state, query]
    );
    const pageRows = visible.slice((page - 1) * perPage, page * perPage).map(ns => ({
        ...ns,
        rowId: `ns:${ns.prefix}`,
        subRows: [{...ns, rowId: `details:${ns.prefix}`, isDetails: true}]
    }));
    const toggle = id => setExpanded(current => (current.includes(id) ? current.filter(r => r !== id) : [...current, id]));
    const rowProps = ({id, data: row, meta}) => (row.isDetails ? {} : {
        'aria-expanded': meta.isExpanded,
        onKeyDown: e => {
            if ((e.key === 'Enter' || e.key === ' ') && e.target === e.currentTarget) {
                e.preventDefault();
                toggle(id);
            }
        }
    });
    const typeCount = namespaces.reduce((sum, ns) => sum + ns.nodeTypes.length, 0);
    const mismatches = namespaces.filter(ns => ns.state === 'URI_MISMATCH').length;
    const isReady = !loading && !error && namespaces.length > 0;

    const exportCsv = () => {
        const headers = ['prefix', 'definitionsUri', 'repositoryUri', 'reserved', 'state', 'modules', 'nodeTypeCount', 'mixinCount', 'itemCount', 'nodeTypes'];
        download(toCsv(namespaces, headers), 'text/csv;charset=utf-8', fileName('csv', new Date()));
    };
    const exportJson = () => {
        const now = new Date();
        download(toJson(namespaces, now.toISOString()), 'application/json', fileName('json', now));
    };

    const stateOptions = [ALL, ...STATES].map(value => ({
        value,
        label: value === ALL ? t(`${NS}:filter.all`) : t(`${NS}:state.${value}`)
    }));

    const columns = [
        {key: 'prefix', label: t(`${NS}:column.prefix`), width: '180px', render: detailsFirst(({data: ns}) => <PrefixCell ns={ns} t={t}/>)},
        {key: 'definitionsUri', label: t(`${NS}:column.uri`), width: 'calc((100% - 520px) * 0.55)', render: mainOnly(({data: ns}) => <UriCell ns={ns} t={t}/>)},
        {
            key: 'modules',
            label: t(`${NS}:column.modules`),
            width: 'calc((100% - 520px) * 0.45)',
            render: mainOnly(({data: ns}) => (
                <div className={styles.cellText}>
                    <Typography>{ns.modules.length > 0 ? ns.modules.join(', ') : t(`${NS}:modules.none`)}</Typography>
                </div>
            ))
        },
        {key: 'nodeTypes', label: t(`${NS}:column.types`), width: '120px', render: mainOnly(({data: ns}) => <TypesCell ns={ns} t={t}/>)},
        {
            key: 'state',
            label: t(`${NS}:column.state`),
            width: '220px',
            render: mainOnly(({data: ns}) => (
                <span title={t(`${NS}:stateHelp.${ns.state}`)}>
                    <Chip color={STATE_COLORS[ns.state]} label={t(`${NS}:state.${ns.state}`)}/>
                </span>
            ))
        }
    ];

    const renderContent = () => {
        if (loading) {
            return <div className={styles.center}><Loader size="big"/></div>;
        }
        if (error) {
            return <div role="alert"><Typography>{t(`${NS}:error`, {message: error.message})}</Typography></div>;
        }
        return (
            <>
                <Typography>{t(`${NS}:intro`)}</Typography>
                <Typography>{t(`${NS}:summary`, {namespaces: namespaces.length, types: typeCount})}</Typography>
                {mismatches > 0 && <Typography weight="bold">{t(`${NS}:mismatchSummary`, {count: mismatches})}</Typography>}
                <div className={styles.toolbar}>
                    <div className={styles.search}>
                        <SearchInput
                            value={query}
                            placeholder={t(`${NS}:filter.search`)}
                            aria-label={t(`${NS}:filter.search`)}
                            onChange={e => {
                                setQuery(e.target.value);
                                setPage(1);
                            }}
                            onClear={() => {
                                setQuery('');
                                setPage(1);
                            }}
                        />
                    </div>
                    <div ref={filterRef}>
                        <Dropdown
                            className={styles.stateFilter}
                            data={stateOptions}
                            value={state}
                            label={stateOptions.find(o => o.value === state)?.label}
                            onChange={(e, option) => {
                                setState(option?.value ?? ALL);
                                setPage(1);
                            }}
                        />
                    </div>
                    <Typography variant="caption">{t(`${NS}:filter.shown`, {shown: visible.length, total: namespaces.length})}</Typography>
                </div>
                {visible.length === 0 ? (
                    <Typography>{t(`${NS}:filter.noMatch`)}</Typography>
                ) : (
                    <>
                        <div className={styles.tableBox}>
                            <DataTable
                                className={styles.table}
                                isStructured
                                primaryKey="rowId"
                                data={pageRows}
                                columns={columns}
                                expandedRows={expanded}
                                rowProps={rowProps}
                                enablePagination={false}
                                onExpandChange={setExpanded}
                            />
                        </div>
                        <div className={styles.paginationBox}>
                            <Pagination
                                className={styles.pagination}
                                currentPage={page}
                                totalOfItems={visible.length}
                                itemsPerPage={perPage}
                                itemsPerPageOptions={[25, 50, 100]}
                                label={{itemsPerPage: t(`${NS}:pagination.itemsPerPage`), of: t(`${NS}:pagination.of`)}}
                                onPageChange={setPage}
                                onItemsPerPageChange={n => {
                                    setPerPage(n);
                                    setPage(1);
                                }}
                            />
                        </div>
                    </>
                )}
            </>
        );
    };

    return (
        <div className={styles.root} data-namespace-browser="panel">
            <LayoutContent
                hasPadding
                header={(
                    <Header
                        title={t(`${NS}:title`)}
                        mainActions={[
                            <Button key="refresh" size="big" variant="ghost" icon={<Reload/>} label={t(`${NS}:action.refresh`)} isDisabled={loading} onClick={() => refetch()}/>,
                            <Button key="csv" size="big" icon={<Download/>} label={t(`${NS}:action.exportCsv`)} isDisabled={!isReady} onClick={exportCsv}/>,
                            <Button key="json" size="big" icon={<Download/>} label={t(`${NS}:action.exportJson`)} isDisabled={!isReady} onClick={exportJson}/>
                        ]}
                    />
                )}
            >
                <div className={styles.card}>{renderContent()}</div>
            </LayoutContent>
        </div>
    );
};
