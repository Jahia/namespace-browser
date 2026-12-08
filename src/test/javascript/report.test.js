import {describe, expect, it} from 'vitest';
import {readFileSync} from 'node:fs';
import {csvCell, fileName, matches, toCsv, toJson} from '../../javascript/NamespaceBrowser/report';

const ns = {
    __typename: 'NamespaceBrowserNamespace',
    prefix: 'jnt',
    definitionsUri: 'http://www.jahia.org/jahia/nt/1.0',
    repositoryUri: 'http://www.jahia.org/jahia/nt/1.0',
    reserved: false,
    modules: ['default', 'system-jahia'],
    nodeTypes: ['jnt:page', 'jnt:text'],
    mixinCount: 0,
    state: 'IN_USE'
};

const keys = (obj, prefix = '') => Object.entries(obj).flatMap(([k, v]) =>
    (v && typeof v === 'object' ? keys(v, `${prefix}${k}.`) : [`${prefix}${k}`]));

describe('report', () => {
    it('quotes cells and neutralises formulas', () => {
        expect(csvCell('a"b')).toBe('"a""b"');
        expect(csvCell('=SUM(A1)')).toBe('"\'=SUM(A1)"');
        expect(csvCell(null)).toBe('""');
    });

    it('writes a CSV with BOM, CRLF and one row per namespace', () => {
        const csv = toCsv([ns, {...ns, prefix: 'jmix'}], ['prefix']);
        expect(csv.startsWith('﻿"prefix"\r\n"jnt",')).toBe(true);
        expect(csv.split('\r\n')).toHaveLength(4);
    });

    it('writes JSON without __typename', () => {
        const json = JSON.parse(toJson([ns], '2026-12-08T00:00:00.000Z'));
        expect(json.generatedAt).toBe('2026-12-08T00:00:00.000Z');
        expect(json.namespaces[0].__typename).toBeUndefined();
        expect(json.namespaces[0].prefix).toBe('jnt');
    });

    it('searches prefix, URI, module and node type', () => {
        expect(matches(ns, 'JNT:TEXT')).toBe(true);
        expect(matches(ns, 'system-jahia')).toBe(true);
        expect(matches(ns, 'acme')).toBe(false);
        expect(matches(ns, '  ')).toBe(true);
    });

    it('names files after the feature and the day', () => {
        expect(fileName('csv', new Date('2026-12-08T10:00:00Z'))).toBe('namespace-browser-server-2026-12-08.csv');
    });

    it('ships the same keys in every locale', () => {
        const read = lang => JSON.parse(readFileSync(new URL(`../../main/resources/javascript/locales/${lang}.json`, import.meta.url)));
        expect(keys(read('fr')).sort()).toEqual(keys(read('en')).sort());
    });
});
