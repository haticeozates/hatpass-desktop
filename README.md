# HatPass

HatPass is a desktop application for selling event tickets, written in Java with Swing. It started as a course project (CEN302 Software Project Development) and was later cleaned up for this portfolio.

There are two roles. Users browse events and buy, view and cancel tickets. Administrators manage events, stock, promo codes and sales reports.

> **No real payment is taken.** A purchase only creates a ticket record on the local computer.

![Events and purchase panel](docs/screenshots/02-events-purchase.png)

## Features

**User**

- Browse events as cards showing category, venue, date, starting price and remaining stock
- Search by name or venue, filter by category or show only events on sale
- Past and sold-out events are labelled
- Buy Standard or VIP tickets with quantity, extras (meal, fast track) and a promo code. The price breakdown updates as you choose.
- My Tickets: order history, receipt download, cancelling upcoming orders
- Account: change password, switch language, delete account

**Administrator**

- Overview of revenue, tickets sold, stock and upcoming events
- Add, edit and restock events
- Create, activate and deactivate promo codes
- Sales report with cancelled orders kept for audit, CSV export
- Demo data reset (demo mode only)

The interface is available in English and Turkish.

## Technologies

- Java 17
- Swing with [FlatLaf](https://github.com/JFormDesigner/FlatLaf) 3.7.1
- Maven
- JUnit Jupiter 6.0.3 (63 tests)
- Java serialization for local storage, PBKDF2 password hashing from the JDK

## Getting Started

Requirements: JDK 17 or later and Maven 3.9 or later.

Build and run the tests:

```bash
git clone https://github.com/haticeozates/hatpass-desktop.git
cd hatpass-desktop
mvn verify
```

Start in demo mode with sample events and the demo accounts:

```bash
java -cp "target/classes:$HOME/.m2/repository/com/formdev/flatlaf/3.7.1/flatlaf-3.7.1.jar" com.cen302.eticket.app.Main --demo
```

On Windows, use `;` instead of `:` between the two class path entries.

The Maven exec plugin is also configured. It needs network access the first time it runs and was not tested on the build machine:

```bash
mvn compile exec:java -Dexec.args=--demo
```

| Role | Username | Password |
| --- | --- | --- |
| Admin | `admin` | `admin123` |
| User | `user` | `user123` |

Without `--demo` the application starts empty and asks you to create an administrator on first launch. New passwords need at least 12 characters.

Data is stored in the user's application data folder (`~/Library/Application Support/HatPass` on macOS, `%APPDATA%\HatPass` on Windows, `~/.local/share/hatpass` on Linux). Demo data is kept separately in a `demo` subfolder. Use `-Dhatpass.dataDir=/absolute/path` to choose another folder.

## Screenshots

| | |
| --- | --- |
| ![Login](docs/screenshots/01-login.png) | ![My Tickets](docs/screenshots/03-my-tickets.png) |
| Login | My Tickets |
| ![Admin overview](docs/screenshots/04-admin-overview.png) | ![Event management](docs/screenshots/05-admin-events.png) |
| Admin overview | Event management |
| ![Coupons](docs/screenshots/06-admin-coupons.png) | ![Sales report](docs/screenshots/07-admin-sales.png) |
| Coupons | Sales report |

The screenshots show the demo data after a few purchases and one cancellation made through the application.

## Design Patterns

- **Singleton**: `Messages` holds the active language and text catalogue.
- **Strategy**: `PricingStrategy` with `StandardPricingStrategy` and `VipPricingStrategy`.
- **Proxy**: `AdminServiceProxy` checks admin rights and the signed-in user before calling `TicketService`.
- **Command**: `PurchaseTicketCommand` and `CancelTicketCommand`.
- **Observer**: `StockSubject` and `StockObserver` refresh the screens when stock changes.
- **Factory**: `TableFactory` and `UiComponents` build tables and common controls.

The code is split into `ui`, `service`, `domain` and `persistence` packages.

## Project Structure

```text
src/main/java/com/cen302/eticket/
  app/          entry point
  domain/       events, orders, users, promo codes
  i18n/         English and Turkish texts
  persistence/  data folder, storage, demo data
  security/     password hashing
  service/      ticket, account, report and receipt services
  ui/           Swing screens and components
src/test/java/  JUnit tests
docs/screenshots/
```

## Third-Party Software

See [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md).
