<p align="center">
  <img src="src/main/resources/org/example/doggofetch/images/icon/icon-128.png" width="96" alt="DogGoFetch logo">
</p>

<h1 align="center">DogGoFetch</h1>

<p align="center">
  A desktop warehouse management app for tracking products, stock levels and suppliers,<br>
  built with <b>Java 21</b>, <b>JavaFX</b> and <b>MySQL</b>.
</p>

<p align="center">
  <img src="docs/screenshots/sign-in.jpg" alt="DogGoFetch sign-in screen over an animated top-down warehouse" width="900">
</p>

---

## Contents

- [Features](#features)
- [Screenshots](#screenshots)
- [Roles and permissions](#roles-and-permissions)
- [Tech stack](#tech-stack)
- [Getting started](#getting-started)
- [Project structure](#project-structure)
- [Database](#database)
- [Troubleshooting](#troubleshooting)
- [Roadmap](#roadmap)
- [Team](#team)
- [License](#license)

---

## Features

**Products**
- **All Products**: every product with its SKU, quantity, shelf location, supplier and category, with live search across all of them
- **Add, Edit and Remove Product**: forms with validation and a confirmation step before anything is deleted
- **Stock Overview**: bar charts of units per product, units per category or products per category. Anything under 10 units is shown in red and listed under the chart
- Running totals: number of products, units in stock, and how many are running low

**Suppliers**
- **All, Add, Edit and Remove Supplier**, with full contact details
- Each supplier shows the products it provides
- A supplier can't be removed while products still come from them, so no product is left without a supplier

**Users and sign-in**
- Secure sign-in. Passwords are stored as salted PBKDF2 hashes, never as plain text
- Two roles, **Admin** and **Staff** (see [Roles and permissions](#roles-and-permissions))
- Sign out returns to the sign-in screen

**Setup and experience**
- A first-run screen connects the app to your MySQL database, creates the tables and loads sample data
- Clear, plain-language messages when something goes wrong (for example, "MySQL isn't responding on this computer…")
- Animated top-down warehouse on the sign-in screen, drawn live in code
- Custom app icon and bundled Barlow fonts

---

## Screenshots

| Products (Admin) | Suppliers |
|---|---|
| ![All Products tab signed in as an Admin](docs/screenshots/products-admin.png) | ![All Suppliers tab showing the products each supplier provides](docs/screenshots/suppliers.png) |

| Products (Staff, no Users menu) | Sign-in |
|---|---|
| ![All Products tab signed in as Staff, without the Users menu](docs/screenshots/products-staff.png) | ![Sign-in screen](docs/screenshots/sign-in.jpg) |

---

## Roles and permissions

Every account is either an **Admin** or **Staff**. The signed-in name and role appear in the top-right corner of the app.

| Area | What you can do | Admin | Staff |
|---|---|:---:|:---:|
| **Products** | View and search all products | ✅ | ✅ |
| | Add, edit and remove products | ✅ | ✅ |
| | Stock Overview charts | ✅ | ✅ |
| **Suppliers** | View all suppliers and what they provide | ✅ | ✅ |
| | Add, edit and remove suppliers | ✅ | ✅ |
| **Users** | See the Users menu | ✅ | ❌ hidden |
| | View all users | ✅ | ❌ |
| | Add users and choose their role | ✅ | ❌ |
| | Edit users (name, username, role, reset password) | ✅ | ❌ |
| | Remove users | ✅ | ❌ |
| **Account** | Sign out / quit | ✅ | ✅ |

**Safeguards**
- The **last Admin** can't be removed or changed to Staff, so the team can't lock itself out.
- You can't remove **your own** account or your own Admin role while signed in. Another Admin has to do it.
- Staff never see the Users menu, and the user screens refuse to open for them.

---

## Tech stack

| Layer | Technology |
|---|---|
| Language | Java 21 (Gradle toolchain) |
| UI | JavaFX 21 (controls, Canvas animation, charts), custom CSS theme |
| Database | MySQL Community Server via JDBC (MySQL Connector/J 9.4) |
| Data access | DAO interfaces + table classes using `PreparedStatement` |
| Security | Salted PBKDF2-HMAC-SHA256 password hashing (JDK only) |
| Build | Gradle 8.13 wrapper, Java Platform Module System |
| Fonts | Barlow and Barlow Condensed (SIL Open Font License) |
| Tools | IntelliJ IDEA, Git, GitHub |

---

## Getting started

### 1. Prerequisites

- **JDK 21**. IntelliJ can download it under *File → Project Structure → SDK*.
- **MySQL Community Server** from [dev.mysql.com/downloads/mysql](https://dev.mysql.com/downloads/mysql/). During setup, run it as a Windows service and set a root password.

### 2. Create the database and an app user

Open the MySQL command-line client as root:

```bash
"C:\Program Files\MySQL\MySQL Server <version>\bin\mysql.exe" -u root -p
```

Then run this, choosing your own password:

```sql
CREATE DATABASE doggofetch;
CREATE USER 'doggo'@'localhost' IDENTIFIED BY 'your-strong-password';
GRANT ALL PRIVILEGES ON doggofetch.* TO 'doggo'@'localhost';
FLUSH PRIVILEGES;
```

You don't need to create any tables. The app creates them on first run.

### 3. Clone and run

```bash
git clone https://github.com/MikeOpima/DogGoFetch.git
cd DogGoFetch
./gradlew run          # Windows: gradlew.bat run
```

**In IntelliJ:** open the project and run **`Launcher`**, not `HelloApplication`. Starting a JavaFX `Application` class directly fails with *"JavaFX runtime components are missing"*.

### 4. First run

1. The **Connect your database** screen appears. Enter the database name (`doggofetch`), the username (`doggo`) and your password.
2. Select **Test connection**, then **Save and continue**.
3. DogGoFetch creates the tables and loads sample data: 8 categories, 11 suppliers and 9 products, each matched to a sensible supplier and category.
4. Sign in with the starter Admin account:

   | Username | Password |
   |---|---|
   | `admin1` | `******` |

5. **Change that password right away** under *Users → All Users*.

Your database details are saved to `config.txt` in the project folder. It holds a password, so it's listed in `.gitignore`. Never commit it.

---

## Project structure

```
src/main/java/org/example/doggofetch/
├── Launcher.java              ← start the app from here
├── HelloApplication.java      ← window, database setup screen, start-up flow
├── UserCheck.java             ← sign-in screen and current user
├── IndexPane.java             ← main window: app bar, menus, sections (role-aware)
├── ConfigAddSampleData.java   ← sample data for a new database
├── database/                  ← connection (Database) and schema / column names (DBConst)
├── dao/                       ← DAO interfaces
├── tables/                    ← DAO implementations (PreparedStatement queries)
├── pojo/                      ← Product, Supplier, Category, User, Order, Inventory
├── security/                  ← PasswordUtil (PBKDF2 hashing)
├── tabs/
│   ├── product/               ← All / Add / Edit / Remove Product, Stock Overview
│   ├── supplier/              ← All / Add / Edit / Remove Supplier
│   └── user/                  ← All / Add / Remove User (Admin only)
└── ui/                        ← shared UI: tables, forms, dialogs, branding,
                                  animated warehouse background

src/main/resources/org/example/doggofetch/
├── css/main.css               ← theme
├── fonts/barlow/              ← bundled fonts + OFL licence
└── images/                    ← app icon (16–256 px), logo.png, logo.svg
```

---

## Database

Six tables, created automatically on first run (`database/DBConst.java`):

| Table | Purpose | Key relationships |
|---|---|---|
| `Product` | Name, SKU, quantity, shelf location | → `Supplier`, → `Category` |
| `Supplier` | Company and contact details | ← `Product` |
| `Category` | Product categories | ← `Product` |
| `User` | Username, name, hashed password, role (`Admin` / `Staff`) | ← `Orders` |
| `Orders` | Order date, quantity, status | → `User` |
| `Inventory` | Reserved for future stock tracking | — |

All queries use `PreparedStatement` parameters, so typed input can never change a query (no SQL injection).

---

## Troubleshooting

| Message | Cause | Fix |
|---|---|---|
| *MySQL isn't responding on this computer* | The MySQL service isn't running | Start it: *Win + R → `services.msc` → MySQL… → Start* |
| *The username or password wasn't accepted* | Wrong database user or password | Check the details from step 2, or re-run the SQL |
| *There's no database called …* | The database wasn't created | `CREATE DATABASE doggofetch;` |
| *JavaFX runtime components are missing* | The app was started from `HelloApplication` | Run `Launcher`, or `./gradlew run` |
| *That username and password don't match* (sign-in) | Wrong app login | Use an account from the Users area, or the starter Admin on a new database |

---

## Roadmap

- [ ] Orders and cart: record orders and reduce stock automatically
- [ ] Automated tests (JUnit 5) and a GitHub Actions build
- [ ] Runnable installer (jpackage) and a tagged release
- [ ] Finer Staff permissions (for example, Admin-only deletes)
- [ ] Barcode scanning and CSV / PDF export

---

## Team

Built by a team of three Computer Programming students at St. Clair College, Windsor (Feb–Apr 2026):

| Developer | Areas |
|---|---|
| **Mike O.** | Database and data-access layer: six-table schema, DDL and column constants, Category DAO, Supplier and Cart panes |
| **Kat K.** | Application shell and start-up flow, product tabs, sample data, statistics, styling |
| **Hania C.** | Users and Orders data access, User model, user management tabs |

**Nov–Dec 2026, by Mike O.:** bug fixes (login, SQL injection, product and category IDs, broken update queries), finished Remove/Edit screens, Admin/Staff roles, matched sample data, and the redesigned interface. This work was developed with AI assistance (Claude).

---

## License

This project is released under the **MIT License**.

Bundled fonts: Barlow and Barlow Condensed © The Barlow Project Authors, licensed under the SIL Open Font License 1.1 (`src/main/resources/org/example/doggofetch/fonts/barlow/OFL.txt`).
