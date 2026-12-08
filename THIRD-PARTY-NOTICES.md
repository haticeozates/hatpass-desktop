# Third-Party Notices

HatPass does not bundle third-party binaries. Maven downloads the following dependencies at build time.

| Component | Version | Use | License |
| --- | --- | --- | --- |
| [FlatLaf](https://github.com/JFormDesigner/FlatLaf) | 3.7.1 | Swing look and feel (runtime) | Apache License 2.0 |
| [JUnit Jupiter](https://junit.org/) | 6.0.3 | Unit tests (test only) | Eclipse Public License 2.0 |
| [Checkstyle](https://checkstyle.org/) | 10.26.1 | Code style report with the built-in `google_checks.xml` (build only) | LGPL 2.1 |

Maven plugins used during the build (compiler, surefire, checkstyle, exec) are Apache Software Foundation or MojoHaus projects under the Apache License 2.0.
