<!-- @formatter:off -->
<!-- noinspection -->
<!-- Prevents auto format, for JetBrains IDE File > Settings > Editor > Code Style (Formatter Tab) > Turn formatter on/off with markers in code comments  -->

<!-- This file is automatically generate by logchange tool 🌳 🪓 => 🪵 -->
<!-- Visit https://github.com/logchange/logchange and leave a star 🌟 -->
<!-- !!! ⚠️ DO NOT MODIFY THIS FILE, YOUR CHANGES WILL BE LOST ⚠️ !!! -->


[3.1.5] - 2026-12-28
--------------------


[3.1.4] - 2026-12-28
--------------------

### Fixed (2 changes)

- When the database does not respond or the pool has no free connection, `hofund_connection` reports `0` within 2 s. Previously the check waited as long as the connection pool (30 s by default in HikariCP), so Prometheus gave up on the scrape and all metrics of the application disappeared. !215 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)
- A release starts also when the `release` branch is created from a squashed release pull request. !211 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)

### Other (2 changes)

- CI builds keep the Maven cache between version bumps, so they download less from Maven Central and fail less often with 429. !212 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)
- README says in the first sentence what hofund does and links to the documentation. !214 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)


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


[3.1.2] - 2026-12-27
--------------------

### Dependency updates (9 changes)

- Upgraded io.github.git-commit-id:git-commit-id-maven-plugin from 10.0.1 to 10.0.2 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded io.github.git-commit-id:git-commit-id-maven-plugin from 10.0.2 to 10.1.1 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded org.apache.maven.plugins:maven-source-plugin from 3.4.0 to 3.5.0 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded org.springframework.boot:spring-boot-dependencies from 4.1.2 to 4.2.0 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded org.springframework.boot:spring-boot-dependencies from 4.2.0 to 4.2.1 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded org.springframework.boot:spring-boot-maven-plugin from 4.1.2 to 4.2.0 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded org.springframework.boot:spring-boot-maven-plugin from 4.2.0 to 4.2.1 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded renovatebot/github-action from v46.3.13 to v48.0.1 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded renovatebot/github-action from v48.0.1 to v48.0.4 ([logchange-bot](team@logchange.dev) @logchange-bot)


[3.1.1] - 2026-11-15
--------------------


[3.1.0] - 2026-08-21
--------------------

### Added (1 change)

- Introduced `SimpleHofundQueueConnection` and `AbstractHofundBasicQueueConnection` for testing queue, topic and message broker connections. Hofund stays free of any messaging client: the application supplies a `QueueProbe`, hofund maps it to UP/DOWN, handles `CheckingStatus`, the `HOFUND_CONNECTION_<TARGET>_DISABLED` environment variable and the logging. !175 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)

### Fixed (1 change)

- A `HofundConnectionsProvider` returning `null`, or a list containing `null`, no longer breaks metric binding. Such an entry used to reach the meters and fail the whole binding with a `NullPointerException`, taking every other connection down with it; it is now skipped and logged. !175 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)

### Dependency updates (9 changes)

- Upgraded org.springframework.boot:spring-boot-dependencies from 4.0.1 to 4.0.2 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded org.springframework.boot:spring-boot-dependencies from 4.0.2 to 4.0.3 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded org.springframework.boot:spring-boot-maven-plugin from 4.0.1 to 4.0.2 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded org.springframework.boot:spring-boot-maven-plugin from 4.0.2 to 4.0.3 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded renovatebot/github-action from v44.2.4 to v44.2.6 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded renovatebot/github-action from v44.2.6 to v46.0.1 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded renovatebot/github-action from v46.0.1 to v46.0.2 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded renovatebot/github-action from v46.0.2 to v46.1.2 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded renovatebot/github-action from v46.1.2 to v46.1.3 ([logchange-bot](team@logchange.dev) @logchange-bot)


[3.0.1] - 2026-01-18
--------------------

### Dependency updates (7 changes)

- Upgraded org.apache.maven.plugins:maven-source-plugin from 3.3.1 to 3.4.0 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded org.sonatype.central:central-publishing-maven-plugin from 0.9.0 to 0.10.0 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded org.springframework.boot:spring-boot-dependencies from 4.0.0 to 4.0.1 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded org.springframework.boot:spring-boot-maven-plugin from 4.0.0 to 4.0.1 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded renovatebot/github-action from v44.0.3 to v44.0.4 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded renovatebot/github-action from v44.0.4 to v44.0.5 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded renovatebot/github-action from v44.0.5 to v44.2.4 ([logchange-bot](team@logchange.dev) @logchange-bot)


[3.0.0] - 2025-11-21
--------------------

### Important notes

- **Do not use Hofund 3.X.X with Spring Boot version less than 4.0.0!**

### Added (1 change)

- Introduced new property `hofund.enabled` to disable Hofund in tests. !146 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)

### Changed (1 change)

- Spring Boot 4.0 support added !146 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)


[2.10.4] - 2025-11-21
---------------------

### Dependency updates (10 changes)

- Upgraded actions/checkout from v5 to v6 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded com.squareup.okhttp3:mockwebserver from 5.2.1 to 5.3.0 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded com.squareup.okhttp3:mockwebserver from 5.3.0 to 5.3.2 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded org.springframework.boot:spring-boot-dependencies from 3.5.7 to 3.5.8 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded org.springframework.boot:spring-boot-maven-plugin from 3.5.7 to 3.5.8 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded renovatebot/github-action from v43.0.18 to v43.0.19 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded renovatebot/github-action from v43.0.19 to v43.0.20 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded renovatebot/github-action from v43.0.20 to v44.0.0 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded renovatebot/github-action from v44.0.0 to v44.0.2 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded renovatebot/github-action from v44.0.2 to v44.0.3 ([logchange-bot](team@logchange.dev) @logchange-bot)


[2.10.3] - 2025-10-26
---------------------

### Dependency updates (11 changes)

- Upgraded com.squareup.okhttp3:mockwebserver from 5.1.0 to 5.2.0 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded com.squareup.okhttp3:mockwebserver from 5.2.0 to 5.2.1 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded mcr.microsoft.com/devcontainers/java from 1 to 3 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded org.jacoco:jacoco-maven-plugin from 0.8.13 to 0.8.14 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded org.springframework.boot:spring-boot-dependencies from 3.5.6 to 3.5.7 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded org.springframework.boot:spring-boot-maven-plugin from 3.5.6 to 3.5.7 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded qcastel/github-actions-maven-release from v1.12.43 to v1.12.44 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded renovatebot/github-action from v43.0.14 to v43.0.15 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded renovatebot/github-action from v43.0.15 to v43.0.16 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded renovatebot/github-action from v43.0.16 to v43.0.17 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded renovatebot/github-action from v43.0.17 to v43.0.18 ([logchange-bot](team@logchange.dev) @logchange-bot)


[2.10.2] - 2025-10-01
---------------------

### Fixed (1 change)

- Fix calling too many times HofundConnection constructor !123 #122 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)

### Dependency updates (6 changes)

- Upgraded org.sonatype.central:central-publishing-maven-plugin from 0.8.0 to 0.9.0 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded org.springframework.boot:spring-boot-dependencies from 3.5.5 to 3.5.6 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded org.springframework.boot:spring-boot-maven-plugin from 3.5.5 to 3.5.6 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded renovatebot/github-action from v43.0.9 to v43.0.10 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded renovatebot/github-action from v43.0.10 to v43.0.11 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded renovatebot/github-action from v43.0.11 to v43.0.14 ([logchange-bot](team@logchange.dev) @logchange-bot)


[2.10.1] - 2025-08-30
---------------------

### Added (2 changes)

- Add validation to reject URLs ending with `/prometheus` !108 #98 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)
- Allow disabling connection checks for specific targets using environment variables. Set environment variable named `HOFUND_CONNECTION_<TARGET>_DISABLED` (where `<TARGET>` is the uppercase value of the target name) is set to either `true` (case-insensitive) or `1`. For example, to disable connection checks for a target named "payment-api", you would set the environment variable `HOFUND_CONNECTION_PAYMENT_API_DISABLED=true`. !109 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)

### Fixed (1 change)

- Display "DOWN" status for broken connections in connections table !114 #48 ([Junie by JetBrains](https://github.com/jetbrains-junie) @jetbrains-junie[bot])

### Dependency updates (4 changes)

- Upgraded actions/setup-java from v4 to v5 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded org.springframework.boot:spring-boot-dependencies from 3.5.4 to 3.5.5 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded renovatebot/github-action from v43.0.7 to v43.0.8 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded renovatebot/github-action from v43.0.8 to v43.0.9 ([logchange-bot](team@logchange.dev) @logchange-bot)


[2.10.0] - 2025-08-17
---------------------

### Added (2 changes)

- Added Version abstraction to compare projects versions. !103 #92 ([Mateusz Witkowski](https://github.com/witx98) @witx98)
- Added required version chek that will log error when current version of target application is less than required. !107 #92 ([Mateusz Witkowski](https://github.com/witx98) @witx98)

### Dependency updates (3 changes)

- Upgraded actions/checkout from v4 to v5 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded renovatebot/github-action from v43.0.5 to v43.0.6 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded renovatebot/github-action from v43.0.6 to v43.0.7 ([logchange-bot](team@logchange.dev) @logchange-bot)


[2.9.0] - 2025-08-06
--------------------

### Added (1 change)

- Added new connection type: queue. !101 #92 ([Mateusz Witkowski](https://github.com/witx98) @witx98)


[2.8.0] - 2025-08-05
--------------------

### Added (1 change)

- Added fetching current version of target application in hofund connection. !95 #92 ([Mateusz Witkowski](https://github.com/witx98) @witx98)

### Dependency updates (5 changes)

- Upgraded com.squareup.okhttp3:mockwebserver from 4.12.0 to 5.1.0 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded org.springframework.boot:spring-boot-dependencies from 3.5.3 to 3.5.4 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded renovatebot/github-action from v43.0.1 to v43.0.3 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded renovatebot/github-action from v43.0.3 to v43.0.4 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded renovatebot/github-action from v43.0.4 to v43.0.5 ([logchange-bot](team@logchange.dev) @logchange-bot)


[2.7.3] - 2025-06-25
--------------------

### Fixed (1 change)

- Fixed problem with failing an application at startup when an exception during testing connection other than IOException. !88 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)


[2.7.2] - 2025-06-24
--------------------

### Fixed (1 change)

- Fixed problem with duplicated datasource (to the same database with same user). !86 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)

### Dependency updates (2 changes)

- Upgraded renovatebot/github-action from v42.0.6 to v43.0.0 ([logchange-bot](team@logchange.dev) @logchange-bot)
- Upgraded renovatebot/github-action from v43.0.0 to v43.0.1 ([logchange-bot](team@logchange.dev) @logchange-bot)


[2.7.1] - 2025-06-20
--------------------

### Fixed (1 change)

- Fixed problem with node collision, when application has two database (f.e Postgres and Oracle) with same name. !81 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)


[2.7.0] - 2025-06-15
--------------------

### Added (1 change)

- Added ability to define icons displayed in grafana dashboard. !73 [available icons](https://grafana.com/docs/grafana/latest/visualizations/node-graph/#node-parameters) ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)

### Removed (1 change)

- Removed dependency to lombok !67 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)

### Fixed (1 change)

- Fixed problem with graph edge, when application has two database (f.e Postgres and Oracle) with same name. !67 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)


[2.6.2] - 2025-05-06
--------------------

### Changed (1 change)

- Removed dependency to `oshi-core` to fix warning `Use --enable-native-access=ALL-UNNAMED to avoid a warning for callers in this module`. !71 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)

### Fixed (1 change)

- Fixed printing connections table when `List<HofundConnectionsProvider>` is empty list !71 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)


[2.6.1] - 2025-04-16
--------------------

### Fixed (1 change)

- Change `PreparedStatement` to close after testing connection. !69 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)


[2.6.0] - 2025-04-15
--------------------

### Fixed (1 change)

- Fixed problem with graph edge, when application has two database (f.e Postgres and Oracle) with same name. !65 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)


[2.5.0] - 2025-04-14
--------------------

### Changed (1 change)

- Changed maven deployment configuration. Updated modules descriptions. !62 !63 !64 #61 ([Mateusz Witkowski](https://github.com/witx98) @witx98)

### Fixed (1 change)

- Fixed problem with graph edge, when application has two database (f.e Postgres and Oracle) with same name. !65 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)


[2.4.0] - 2024-11-27
--------------------

### Added (1 change)

- Added support for H2 datasource type !56 ([Mateusz Witkowski](https://github.com/witx98) @witx98)

### Fixed (1 change)

- Fixed an issue with registering hofund.node, caused by inconsistent sets of tag keys across different connection types !58 !59 #57 ([Mateusz Witkowski](https://github.com/witx98) @witx98)


[2.3.0] - 2024-11-20
--------------------

### Added (2 changes)

- Added vendor information about db connection !50 #3 ([Mateusz Witkowski](https://github.com/witx98) @witx98)
- Added more precise OS metrics !52 #31 ([Mateusz Witkowski](https://github.com/witx98) @witx98)


[2.2.0] - 2024-07-16
--------------------

### Added (1 change)

- Added request headers and ability to define it during testing connection using `AbstractHofundBasicHttpConnection` !45 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)

### Changed (1 change)

- Sorting connections tabel by type !45 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)


[2.1.0] - 2024-07-14
--------------------

### Added (2 changes)

- Added `SimpleHofundHttpConnection` to simplified configuration of HTTP connections and added ability to override `getRequestMethod()` in `AbstractHofundBasicHttpConnection` to allow using `POST` method. !42 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)
- Added `HofundConnectionsTable` to allow printing HofundConnection to terminal during booting up. !43 #26 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)


[2.0.0] - 2024-06-30
--------------------

### Changed (1 change)

- Adjust project for Spring Boot 3.3 and Java 17. Hofund-Core still is based on Java 8. !33 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)


[1.0.2] - 2024-06-26
--------------------

### Fixed (1 change)

- Fixed problem with missing missing url setting when building 'HofundConnection' from 'AbstractHofundBasicHttpConnection' and added missing 'micrometer-registry-prometheus-simpleclient' dependency. !34 ([Mateusz Piekarczyk](https://github.com/Athi) @Athi)


[1.0.1] - 2024-02-22
--------------------

### Fixed (1 change)

- Fixed problem with missing bean of type `HofundDefaultGitInfoProperties`. !29 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)


[1.0.0] - 2024-02-21
--------------------

### Added (3 changes)

- Added new metric `hofund_os_info` with information about name, version arch of the os running application. !23 #22 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)
- Added new metric `hofund_java_info` with information about version, vendor and jvm which is running application. !23 #22 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)
- Added new metric `hofund_web_server_info` with information about type and version of web server. !27 #26 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)

### Changed (1 change)

- Simplified configuration of metric `hofund_git_info` by reading values from `git.properties` file instead of defining `hofund.git-info`. You can still use this to define custom values for this metric. !25 #24 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)


[0.6.0] - 2023-02-27
--------------------

### Added (1 change)

- Added inactive connections, in metric `hofund_connection` as `-1.0` value. You can take advantage of this feature by overriding `getCheckingStatus` method in `AbstractHofundBasicHttpConnection` ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)


[0.5.0] - 2023-02-21
--------------------

### Fixed (1 change)

- Fix release on maven central. ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)


[0.4.0] - 2023-02-20
--------------------

### Added (4 changes)

- Added base Grafana dashboard to `grafana-dashboard` directory. ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)
- Added git based information to metrics in `hofund_git_info` !12 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)
- Added yaml based examples in readme !13 #9 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)
- Added your custom connection by extending `AbstractHofundBasicHttpConnection` see README for more details. ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)

### Fixed (1 change)

- Spring Boot 3 compatibility !14 [source](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.0.0-M5-Release-Notes#auto-configuration-registration) ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991) ([LINK](https://github.com/jfoder) @jfoder)

### Configuration changes

| Type: application.properties                                                                                                                                                                                       |
| ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| <ul><li>Added `hofund.git-info.branch` with default value: ``</li><li>Description: Short git commit id, set it to `@git.branch@` and configure `git-commit-id-plugin` see README.md.</li></ul>                     |
| <ul><li>Added `hofund.git-info.build.host` with default value: ``</li><li>Description: Short git commit id, set it to `@git.build.host@` and configure `git-commit-id-plugin` see README.md.</li></ul>             |
| <ul><li>Added `hofund.git-info.build.time` with default value: ``</li><li>Description: Short git commit id, set it to `@git.build.time@` and configure `git-commit-id-plugin` see README.md.</li></ul>             |
| <ul><li>Added `hofund.git-info.commit.id` with default value: ``</li><li>Description: Git commit id, set it to `@git.commit.id@` and configure `git-commit-id-plugin`, see README.md.</li></ul>                    |
| <ul><li>Added `hofund.git-info.commit.id-abbrev` with default value: ``</li><li>Description: Short git commit id, set it to `@git.commit.id.abbrev@` and configure `git-commit-id-plugin` see README.md.</li></ul> |
| <ul><li>Added `hofund.git-info.dirty` with default value: ``</li><li>Description: Short git commit id, set it to `@git.dirty@` and configure `git-commit-id-plugin` see README.md.</li></ul>                       |


[0.3.0] - 2022-08-26
--------------------

### Added (1 change)

- Added new metrics `hofund_node` and `hofund_edge`. ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)

### Changed (1 change)

- Removed status word from metrics `hofund_info_status` and `hofund_connection_status`. ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)


[0.2.0] - 2022-08-22
--------------------

### Added (1 change)

- Auto detection of data sources in spring boot projects and included metrics for oracle connections. !4 #2 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)

### Changed (1 change)

- Changed application name and id in `hofund_info_status` to be always lower case. ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)

### Fixed (1 change)

- Fixed getting database name for postgres datasource when url is with params. ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)


[0.1.0] - 2022-08-16
--------------------

### Added (2 changes)

- Using hofund allows you to specify version and name of your application in prometheus metric. ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)
- Auto detection of data sources in spring boot projects and included metrics for postgres connections. ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)

### Configuration changes

| Type: application.properties                                                                                                                                                                                                        |
| ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| <ul><li>Added `hofund.info.application.name` with default value: ``</li><li>Description: The name of your application, for maven project you can use `@project.name@` and this will set the name from pom.xml</li></ul>             |
| <ul><li>Added `hofund.info.application.version` with default value: ``</li><li>Description: The version of your application, for maven project you can use `@project.version@` and this will set the version from pom.xml</li></ul> |



