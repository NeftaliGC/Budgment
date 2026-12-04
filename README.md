# Budgment

Android app for tracking personal expenses and budgets. All data stays on the device (SQLite): no cloud accounts and no central backend. The only network access is to fetch currency exchange rates.

Available on Google Play (currently in closed testing).

## ✨ Features

- **Authentication** — Sign-up and sign-in with a hashed password (PBKDF2), email validation, and acceptance of the terms and privacy policy
- **App lock** — PIN, fingerprint, or face unlock
- **Accounts** — Cash, debit, credit, savings, and investment, with type-specific fields (credit limit, statement and payment days)
- **Categories** — Expense and income categories with icons, colors, and subcategories
- **Transactions** — Create, edit, search, and filter; expenses cannot exceed the available balance
- **Receipt photos** — Attach photos to transactions
- **Transfers** — Between your own accounts
- **Recurring transactions** — With manual confirmation before they are recorded
- **Budgets** — Global or per category, renewing weekly, monthly, or yearly
- **Savings goals** — Progress tracking
- **Statistics** — Expense and income charts
- **Notifications** — In-app inbox, alerts when a budget nears its limit, and a reminder to log expenses
- **Multi-currency** — Automatic conversion between 7 currencies (MXN, USD, EUR, CAD, GBP, JPY, CHF) and a display currency selector
- **Backup** — Encrypted backup file to back up and restore, compatible with Android Auto Backup
- **Export** — Transactions to CSV
- **Personalization** — Light, dark, or system theme; Spanish, English, German, or French

## 🌐 Website

Project website and privacy policy (in Spanish): <https://neftaligc.github.io/Budgment/>, published with GitHub Pages from the [`docs/`](docs/) folder.

## 📝 Changelog

The version history lives in [`docs/changelog.md`](docs/changelog.md) and is published at <https://neftaligc.github.io/Budgment/changelog/>. It is generated with [git-cliff](https://git-cliff.org/) from the commit messages.

To install git-cliff:

```bash
cargo install git-cliff
git cliff --version
```

To regenerate the changelog after committing:

```bash
./tools/generate_changelog.sh
```

When closing a release, create the tag and pass it to the script so the `Unreleased` section becomes that version:

```bash
git tag -a v1.1.0 -m "v1.1.0"
./tools/generate_changelog.sh --tag v1.1.0
```

## 🛠️ Tech stack

- **Language:** Kotlin
- **UI:** Jetpack Compose + Material 3
- **Architecture:** MVVM
- **Dependency injection:** Hilt
- **Persistence:** Room (on SQLite)
- **Navigation:** Navigation Compose
- **Exchange rates:** Frankfurter API (Retrofit)
- **Background work:** WorkManager

## 📐 Data model

The full database schema is documented in [`docs/budgment_schema.dbml`](docs/budgment_schema.dbml) ([DBML](https://dbml.dbdiagram.io/) format). It covers users, accounts, categories, transactions, transfers, budgets, recurring transactions, goals, tags, attachments, and exchange-rate history.

## 🗺️ Roadmap

1. Technical foundations and architecture
2. Data model and persistence layer (Room)
3. MVP: users, accounts, categories, and transactions
4. Budgets and reports
5. Transfers, recurring transactions, and goals
6. Security and encrypted backup
7. Extras: attachments, multi-currency, and languages
8. Polish, testing, and release

> Current status: phase 8. Version 1.1.0 is in closed testing on Google Play, ahead of the production release.

## 🚀 Running the project

### Requirements
- Android Studio (latest stable)
- JDK 21
- Android SDK — minSdk 24 / targetSdk 37

### Steps
1. Clone the repository:
   ```bash
   git clone https://github.com/NeftaliGC/Budgment.git
   ```
2. Open it in Android Studio and wait for the Gradle sync to finish.
3. Run the app on an emulator or a physical device with **Run**.

## 📁 Project structure

```
app/
  ├─ data/          # Room (entities, DAOs, migrations), repositories, backup, attachments, session, remote API
  ├─ di/            # Hilt modules (Database, Repository, Network, Session)
  ├─ notifications/ # Alerts and reminders (WorkManager)
  ├─ security/      # App lock
  ├─ ui/            # Compose screens and components
  └─ MainActivity.kt, BudgmentApp.kt
docs/                          # GitHub Pages site (Jekyll)
  ├─ index.html                # Home page
  ├─ politica-de-privacidad.md # Privacy policy → /privacidad/
  ├─ changelog.md              # Changelog → /changelog/
  └─ budgment_schema.dbml
tools/                         # Scripts (changelog, migration checks)
```

## 🤝 Contributing

For now this is a personal project under active development. Feel free to open an issue to report a bug or suggest an idea. If the project opens up to code contributions, this section will be updated with a guide; all contributions will be licensed under the project's GPLv3 license.

## 📄 License

Copyright (C) 2026 Fabian Neftaly Guia Cruz

Budgment is free software: you can redistribute it and/or modify it under the terms of the [GNU General Public License](LICENSE) as published by the Free Software Foundation, version 3 of the License.

This program is distributed in the hope that it will be useful, but **WITHOUT ANY WARRANTY**; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the [GNU General Public License](LICENSE) for more details.

### Additional permission under GNU GPL version 3 section 7

If you modify this Program, or any covered work, by linking or combining it with the Google Play Billing Library, Google Play services, or other Google Play libraries (or a modified version of those libraries), containing parts covered by terms that are not free software licenses, the licensor of this Program grants you additional permission to convey the resulting work. When you convey this Program, you may keep or remove this additional permission.

### Trademark

The license covers the code, not the brand. The name "Budgment", its logo, and its icon may not be used in derivative versions without permission. See [`TRADEMARK.md`](TRADEMARK.md).

## 👤 Author

Fabian Neftaly Guia Cruz
