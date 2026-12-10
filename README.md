# TeamCity Docker Cloud Plugin

[![Join the chat at https://gitter.im/TeamcityDockerCloudPlugin/Lobby](https://badges.gitter.im/TeamcityDockerCloudPlugin/Lobby.svg)](https://gitter.im/TeamcityDockerCloudPlugin/Lobby?utm_source=badge&utm_medium=badge&utm_campaign=pr-badge&utm_content=badge)
[![status](https://tc.var.run/app/rest/builds/buildType:TeamCityDockerCloudPlugin_Main/statusIcon)](https://tc.var.run/viewType.html?buildTypeId=TeamCityDockerCloudPlugin_Main&guest=1)
[![coverage](https://tc.var.run/vr_static/dkcld_plugin_coverage_latest.svg)](https://tc.var.run/viewLog.html?buildId=lastSuccessful&buildTypeId=TeamCityDockerCloudPlugin_Main&tab=coverage_idea&guest=1)
[![license](https://img.shields.io/badge/license-Apache%20License%202.0-blue.svg?style=flat)](http://www.apache.org/licenses/LICENSE-2.0)

This plugin leverages the TeamCity Cloud API in order to start and dispose TeamCity agents hosted in Docker 
containers on demand. Containers can be configured, and tested, directly from the TeamCity configuration interface.
This cloud provider also has built-in support for Official TeamCity agent images, and resolve them automatically
according to your TeamCity version.

## Requirements
- TeamCity 2026.3 or greater (built against the TeamCity 2026.3 Open API).
- Java 21 or greater for the TeamCity server and build agents (already required by TeamCity itself).
- A Docker daemon accessible through either TCP, Unix Socket, or Windows name pipe and supporting the remote API v1.24 
(Engine version 1.12.x) or greater.

Browser requirements are the same than TeamCity itself (IE9+ or recent version of Firefox/Chrome/Safari/Opera/Edge).

## Quick start
1. Upload the plugin archive using the "_Administration_ | _Plugin List_" section of your TeamCity instance, or copy it
to the _plugins_ subfolder in the TeamCity Data Directory.
2. Access the cloud configuration page for your project ("_Administration_ | &lt;_Your Project_&gt; | _Cloud Profiles_") and add a new cloud profile using _Docker_ as Cloud type.
3. Configure the access settings to your Docker instance.
4. Register and configure a Docker image hosting the build agent. You can test the image directly from the same configuration page.

By default, the [official TeamCity agent images](https://hub.docker.com/r/jetbrains/teamcity-agent/) will be used. These
images are usable without any additional configuration, but you may need to tune the container settings a little depending on your build requirements.

### Agent plugin pre-installation
TeamCity only distributes plugins to authorized agents, while cloud agents are authorized automatically only once
TeamCity matched them with their cloud instance, which requires the agent part of this plugin. To break this cycle,
the plugin copies its agent part into each agent container before starting it. This requires the agent plugins
directory to be declared as a volume in the image: `/opt/buildagent/plugins` (official Linux images and images derived
from them) or `C:/BuildAgent/plugins`. For other images, or when using Docker Swarm, the plugin is not pre-installed and
new agents must be authorized manually (or the agent part of the plugin must be baked into the image).

## News
For the latest information on the development of the plugin, and access to preview versions, visit the project's Gitter [chatroom](https://gitter.im/TeamcityDockerCloudPlugin/Lobby).

## Build
This project uses Gradle [Kotlin](https://kotlinlang.org/) scripts to build and package the plugin. Building requires
a JDK 21 or newer, as well as [Node.js](https://nodejs.org/) and [Yarn 1.x](https://classic.yarnpkg.com/) for the web
frontend (a custom Yarn executable can be specified with <code>-Pyarn.exec.path=...</code>).
To create the plugin archive simply run the <code>tcdist</code> task using the provided gradle wrapper:

```bash
./gradlew tcdist
```

The JavaScript unit tests (<code>testDockerCloudJS</code> task) run in a headless Chrome. The Chromium build bundled with
the legacy Puppeteer dependency no longer starts on recent Linux distributions: point the <code>CHROME_BIN</code>
environment variable to a recent Chrome or Chromium executable instead.

For more information about building and testing please check the [Wiki](https://github.com/JeanRev/TeamcityDockerCloudPlugin/wiki).

## License
Unless otherwise specified in their header, all files are distributed under the Apache License 2.0.

## Acknowledgments
This plugin bundles the following third-party libraries:
- [Jersey](https://jersey.java.net/), the JAX-RS reference implementation, along with the _Apache HttpClient_ connector
([CDDL License](https://glassfish.java.net/public/CDDLv1.0.html)).
- [Jackson](http://wiki.fasterxml.com/JacksonHome), a fast and lightweight JSON processor ([Apache License](http://www.apache.org/licenses/LICENSE-2.0)).
- [Apache HttpComponents](http://hc.apache.org/httpcomponents-client-ga/) Java HTTP client ([Apache License](http://www.apache.org/licenses/LICENSE-2.0)).
- [junixsocket](https://github.com/kohlschutter/junixsocket), Unix domain sockets for Java ([Apache License](http://www.apache.org/licenses/LICENSE-2.0)).
- [OpenJDK Nashorn](https://github.com/openjdk/nashorn), a JavaScript engine for the JVM ([GPL v2 with Classpath Exception](https://openjdk.org/legal/gplv2+ce.html)).
- [xterm.js](http://xtermjs.org/), a terminal front in Javascript ([MIT License](https://opensource.org/licenses/MIT))
- [clipboard.js](https://clipboardjs.com/), clipboard manager for Javascript ([MIT License](https://opensource.org/licenses/MIT))
- [ua-parser.js](http://faisalman.github.io/ua-parser-js/), a lightweight User-Agent parser for Javascript ([MIT License](https://opensource.org/licenses/MIT)).
- [base64js](https://github.com/beatgammit/base64-js/), a base64 encoder/decoder in Javascript ([MIT License](https://opensource.org/licenses/MIT)).

In addition, the [docker-java](https://github.com/docker-java/docker-java) library was also a source of inspiration.

Lot of thanks to the respective authors of these software.
<table>
<tr>
<td style="border: none; vertical-align:middle;">
<a href="https://www.puzzle.ch" target="_blank">
<img src="https://tc.var.run/vr_static/puzzle.png"> 
</a>
</td>
<td style="border: none; vertical-align:middle;">
This software has been built thanks to the unfailing support of my company
(<a href="https://www.puzzle.ch">Puzzle ITC</a>) to Open Source projects. Kudos to them.</div>
</td>
</table>
