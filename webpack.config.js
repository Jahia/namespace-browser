const path = require('path');
const {CleanWebpackPlugin} = require('clean-webpack-plugin');
const CopyWebpackPlugin = require('copy-webpack-plugin');
const ModuleFederationPlugin = require('webpack/lib/container/ModuleFederationPlugin');
const getModuleFederationConfig = require('@jahia/webpack-config/getModuleFederationConfig');
const packageJson = require('./package.json');

const output = path.resolve(__dirname, 'src/main/resources/javascript/apps/');

module.exports = (env, argv) => ({
    entry: {
        main: path.resolve(__dirname, 'src/javascript/index')
    },
    output: {
        path: output,
        filename: 'namespace-browser.bundle.js',
        chunkFilename: '[name].namespace-browser.[chunkhash:6].js'
    },
    resolve: {
        mainFields: ['module', 'main'],
        extensions: ['.mjs', '.js', '.jsx', '.json']
    },
    module: {
        rules: [
            {
                test: /\.m?js$/,
                type: 'javascript/auto'
            },
            {
                test: /\.jsx?$/,
                include: [path.join(__dirname, 'src')],
                use: {
                    loader: 'babel-loader',
                    options: {
                        presets: [
                            ['@babel/preset-env', {modules: false, targets: {chrome: '80', edge: '80', firefox: '78', safari: '14'}}],
                            '@babel/preset-react'
                        ],
                        plugins: ['@babel/plugin-syntax-dynamic-import']
                    }
                }
            },
            {
                test: /\.module\.css$/,
                include: [path.join(__dirname, 'src')],
                use: [
                    'style-loader',
                    // css-loader 7 defaults to named exports, which leaves `import styles from` undefined
                    {loader: 'css-loader', options: {modules: {
                        namedExport: false,
                        exportLocalsConvention: 'as-is',
                        localIdentName: 'nsb-[local]-[hash:base64:5]'
                    }}}
                ]
            }
        ]
    },
    plugins: [
        new ModuleFederationPlugin(getModuleFederationConfig(packageJson, {
            shared: {
                'react-redux': {singleton: true, import: false},
                redux: {singleton: true, import: false}
            }
        })),
        new CleanWebpackPlugin({cleanOnceBeforeBuildPatterns: [`${output}/**/*`], verbose: false}),
        // app-shell finds the remote through the "jahia.remotes" key of this copy
        new CopyWebpackPlugin({patterns: [{from: './package.json', to: ''}]})
    ],
    mode: argv.mode === 'production' ? 'production' : 'development',
    devtool: argv.mode === 'production' ? 'source-map' : 'eval-source-map'
});
