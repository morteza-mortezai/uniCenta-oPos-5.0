# uniCenta oPOS — Open Source Point of Sale

[![Java](https://img.shields.io/badge/java-11-orange?logo=openjdk)](https://openjdk.org/)
[![Maven](https://img.shields.io/badge/maven-build-blue?logo=apachemaven)](https://maven.apache.org/)
[![JavaFX](https://img.shields.io/badge/javafx-11-green?logo=java)](https://openjfx.io/)
[![License: GPL v3](https://img.shields.io/badge/license-GPL%20v3-blue.svg)](https://www.gnu.org/licenses/gpl-3.0)
[![codecov](https://codecov.io/gh/geertvanzoest/unicenta-opos/graph/badge.svg)](https://codecov.io/gh/geertvanzoest/unicenta-opos)

Commercial-grade open source point of sale system for retail and hospitality. Used by thousands of retailers, bars, cafés, restaurants and shops worldwide.

> **Fork status**: this is a fork of [uniCenta oPOS](https://sourceforge.net/projects/unicentaopos/) (version 5.0) for customizations by [HSC Jeka](https://www.hscjeka.nl/).

## Overview

uniCenta oPOS is an enterprise-level point of sale system with a touch-friendly interface, built in Java 11 with JavaFX. It supports multiple databases and payment methods, and is fully configurable for both retail and hospitality environments.

## Core features

| Module | Description |
| ------ | ----------- |
| **Sales** | Touch-friendly sales screen, receipts, discounts, returns |
| **Inventory** | Products, categories, attributes, bundles, suppliers |
| **Customers** | Customer management, loyalty, debt management, prepaid |
| **Employees** | Roles, permissions, cash drawer close per employee |
| **Reporting** | JasperReports-based reports (sales, inventory, VAT) |
| **Restaurant mode** | Table management, guests, Remote Order Display, kitchen tickets |
| **Payments** | Cash, debit card, vouchers, multi-payment, WooCommerce |
| **APIs** | Customer API, Order API, Product API, WooCommerce integration |

## Tech stack

| Layer | Technology |
| ----- | ---------- |
| **Language** | Java 11 |
| **UI** | JavaFX 11, Swing, FlatLaf (modern look & feel) |
| **Build** | Maven |
| **Database** | MariaDB, MySQL, PostgreSQL, Apache Derby, SQLite |
| **Reporting** | JasperReports 6.4 |
| **Charts** | JFreeChart |
| **Barcodes** | Barcode4J (EAN, UPC) |
| **Hardware** | JavaPOS (printers, cash drawers, scales, scanners) |
| **Serial** | RxTx (serial ports) |
| **Logging** | Logback/SLF4J |

## Supported platforms

- Windows
- Linux (Debian/Ubuntu)
- macOS

## Getting started

### Requirements

- A full JDK, version 11 or newer (the build and startup are verified with JDK 21). A headless JRE is not enough: the GUI needs `libawt_xawt.so`, otherwise startup aborts with `java.awt.HeadlessException`.
- Maven 3.6+
- A database. Embedded Apache Derby works out of the box; MariaDB, MySQL, PostgreSQL and SQLite are also supported (create a schema named `unicentaopos`).

### Build

```bash
git clone git@github.com:geertvanzoest/unicenta-opos.git
cd unicenta-opos
mvn clean package
```

### Run

Always start the application through the generated launch scripts. They add the `--add-opens` flags required on Java 17+ (WebLaF/XStream use reflection on JDK internals) and put `locales/` and `reports/` on the classpath:

```bash
cd target
./start.sh     # Linux / macOS
start.bat      # Windows
```

`start.sh` uses `$JAVA_HOME/bin/java` when `JAVA_HOME` is set, and otherwise falls back to `java` on your `PATH`:

```bash
export JAVA_HOME="$HOME/.jdks/temurin-21"   # example: a JDK with GUI support
./start.sh
```

On first start a database configuration wizard is shown; the connection settings are stored in `~/unicentaopos.properties`.

> If you get `Permission denied`, the scripts are missing their executable bit (this happens when a checkout or archive does not preserve file modes). Fix it with `chmod +x start.sh configure.sh`, or run them through the shell: `sh start.sh`.

> Note: `java -jar ./target/unicentaopos.jar` starts the main class, but without the `--add-opens` flags and the `locales/` and `reports/` classpath entries it will fail or show an incomplete UI. Use `start.sh` / `start.bat` instead.

### Configuration

The configuration tool lets you edit database connections, station settings, printers and payment types:

```bash
cd target
./configure.sh   # Linux / macOS
configure.bat    # Windows
```

### Tests

```bash
mvn test                                        # All tests
mvn test -Dtest=ClassName                       # A single test class
open target/site/jacoco/index.html              # Coverage report (after mvn test)
```

## Project structure

```text
src/
├── main/
│   ├── java/com/unicenta/
│   │   ├── pos/           # POS core modules (sales, forms, panels)
│   │   ├── basic/         # Base classes and utilities
│   │   ├── beans/         # UI components (JavaBeans)
│   │   ├── data/          # Database access and data models
│   │   ├── editor/        # Editors for products, customers, etc.
│   │   ├── format/        # Formatting and conversion
│   │   └── orderpop/      # Remote Order Display
│   └── resources/
│       └── com/unicenta/  # Reports, templates, localizations
├── other/
│   ├── Configs/           # Payment configurations
│   ├── Templates/         # Receipt templates (US variants)
│   ├── license/           # License file
│   └── Windows|Linux|Mac_OS_X/  # Platform-specific libraries
├── scripts/               # Start and configuration scripts
└── test/                  # Unit tests
```

## Upstream

- **Website**: <https://unicenta.com>
- **Source code (original)**: <https://sourceforge.net/projects/unicentaopos/>
- **Changelog**: <https://unicenta.com/support/changelog-unicenta-opos/>

## License

This project is licensed under the [GNU General Public License v3.0](LICENSE) — see the LICENSE file for details.

Copyright 2009-2023 uniCenta. Fork modifications by HSC Jeka.
