export const STATES = ['URI_MISMATCH', 'DEFINITIONS_ONLY', 'PROPERTIES_ONLY', 'NO_NODE_TYPE', 'IN_USE'];

const FORMULA_START = /^[=+\-@\t\r]/;

export const csvCell = value => {
    let text = value === null || value === undefined ? '' : String(value);
    if (FORMULA_START.test(text)) {
        text = `'${text}`;
    }
    return `"${text.replaceAll('"', '""')}"`;
};

export const uriOf = ns => ns.definitionsUri ?? ns.repositoryUri ?? '';

export const matches = (ns, query) => {
    const q = query.trim().toLowerCase();
    if (!q) {
        return true;
    }
    return [ns.prefix, ns.definitionsUri, ns.repositoryUri, ...ns.modules, ...ns.nodeTypes]
        .some(v => v && v.toLowerCase().includes(q));
};

export const toCsv = (namespaces, headers) => {
    const lines = [headers.map(csvCell).join(',')];
    for (const ns of namespaces) {
        lines.push([
            ns.prefix,
            ns.definitionsUri,
            ns.repositoryUri,
            ns.reserved ? 'true' : 'false',
            ns.state,
            ns.modules.join(' '),
            ns.nodeTypes.length,
            ns.mixinCount,
            ns.itemCount,
            ns.nodeTypes.join(' ')
        ].map(csvCell).join(','));
    }
    return `﻿${lines.join('\r\n')}\r\n`;
};

const stripTypename = ({__typename, ...rest}) => rest;

export const toJson = (namespaces, generatedAt) => JSON.stringify({
    generatedAt,
    namespaces: namespaces.map(stripTypename)
}, null, 2);

export const fileName = (extension, date) => `namespace-browser-server-${date.toISOString().slice(0, 10)}.${extension}`;

export const download = (content, type, name) => {
    const url = URL.createObjectURL(new Blob([content], {type}));
    const link = Object.assign(document.createElement('a'), {href: url, download: name});
    document.body.appendChild(link);
    link.click();
    link.remove();
    setTimeout(() => URL.revokeObjectURL(url), 0);
};
