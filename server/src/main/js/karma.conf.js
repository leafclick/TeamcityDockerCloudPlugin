
const webpackConfig = require('./webpack.config.js');
// A custom Chrome/Chromium executable can be provided with the CHROME_BIN environment variable (the Chromium build
// bundled with puppeteer does not run on recent Linux distributions anymore).
process.env.CHROME_BIN = process.env.CHROME_BIN || require('puppeteer').executablePath();

webpackConfig.devtool = 'inline-source-map';

module.exports = function(config) {
    config.set({
        browsers: ['ChromeHeadlessNoSandbox'],
        customLaunchers: {
            ChromeHeadlessNoSandbox: {
                base: 'ChromeHeadless',
                flags: ['--no-sandbox']
            }
        },
        frameworks: ['jasmine'],
        reporters: ['progress', 'junit', 'teamcity'],
        files: [
            'node_modules/jquery/dist/jquery.js',
            'karma-global.js',
            'lib/*.test.js',
            'lib_shared/*.test.js'
        ],

        preprocessors: {
            '+(lib|lib_shared)/*.js': [ 'webpack', 'sourcemap' ]
        },

        webpack: webpackConfig,

        junitReporter: {
            outputDir: 'test-results/karma'
        }
    });
};
