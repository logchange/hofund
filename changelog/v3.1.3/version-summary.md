<!-- @formatter:off -->
<!-- noinspection -->
<!-- Prevents auto format, for JetBrains IDE File > Settings > Editor > Code Style (Formatter Tab) > Turn formatter on/off with markers in code comments  -->

<!-- This file is automatically generate by logchange tool 🌳 🪓 => 🪵 -->
<!-- Visit https://github.com/logchange/logchange and leave a star 🌟 -->
<!-- !!! ⚠️ DO NOT MODIFY THIS FILE, YOUR CHANGES WILL BE LOST ⚠️ !!! -->


[3.1.3] - 2026-12-27
--------------------

### Fixed (3 changes)

- An application without embedded Tomcat (Jetty, WebFlux on Netty, no web server) no longer fails at startup with `required a bean of type HofundWebServerInfoProvider`. Without a `HofundWebServerInfoProvider` the `hofund_webserver_info` metric is now skipped, and all other metrics are still registered. !208 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)
- An application with embedded Tomcat can now define its own `HofundWebServerInfoProvider` without `@Primary`. It replaces the Tomcat one, instead of failing at startup with `required a single bean, but 2 were found`. !208 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)
- Releases are published to Maven Central again. Versions 3.1.1 and 3.1.2 are not in Maven Central, use 3.1.3 instead. !206 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)

### Security (1 change)

- GitHub Actions workflows for build, release and dependency updates run with a read-only `GITHUB_TOKEN`. !209 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)

### Other (1 change)

- `.sdkmanrc` uses the full version of Temurin JDK 21, because SDKMAN no longer resolves `21-tem` to a current build. !207 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)


