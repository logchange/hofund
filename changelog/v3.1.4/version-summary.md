<!-- @formatter:off -->
<!-- noinspection -->
<!-- Prevents auto format, for JetBrains IDE File > Settings > Editor > Code Style (Formatter Tab) > Turn formatter on/off with markers in code comments  -->

<!-- This file is automatically generate by logchange tool 🌳 🪓 => 🪵 -->
<!-- Visit https://github.com/logchange/logchange and leave a star 🌟 -->
<!-- !!! ⚠️ DO NOT MODIFY THIS FILE, YOUR CHANGES WILL BE LOST ⚠️ !!! -->


[3.1.4] - 2026-12-28
--------------------

### Fixed (2 changes)

- When the database does not respond or the pool has no free connection, `hofund_connection` reports `0` within 2 s. Previously the check waited as long as the connection pool (30 s by default in HikariCP), so Prometheus gave up on the scrape and all metrics of the application disappeared. !215 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)
- A release starts also when the `release` branch is created from a squashed release pull request. !211 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)

### Other (2 changes)

- CI builds keep the Maven cache between version bumps, so they download less from Maven Central and fail less often with 429. !212 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)
- README says in the first sentence what hofund does and links to the documentation. !214 ([Peter Zmilczak](https://github.com/marwin1991) @marwin1991)


