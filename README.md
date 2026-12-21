<div align="center">

<img src="docs/banner.png" alt="Matchwear: kit store management for football clubs" width="100%" />

<br />

![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/Swing-Desktop%20UI-1B7F4B?style=for-the-badge)
![MySQL](https://img.shields.io/badge/MySQL-8-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Architecture](https://img.shields.io/badge/MVC%20%2B%20DAO-Architecture-0F241A?style=for-the-badge)

**A desktop app to run a football kit store: shirts, tracksuits, customers and orders, all in one place.**

[Features](#features) · [Screenshots](#screenshots) · [Getting started](#getting-started) · [Architecture](#architecture) · [Database](#database)

</div>

---

<img src="docs/screenshots/dashboard.png" alt="Matchwear dashboard showing the shirts module" width="100%" />

<sub>Screenshots use sample data. The interface is in Spanish.</sub>

## Features

| | |
|---|---|
| **Sign in and sign up** | Credential check on login, and a sign-up form that adapts its fields to the chosen role (customer or employee) |
| **Shirts** | Full CRUD with search by team and stock control |
| **Tracksuits** | Full CRUD with a filter by type (training or casual) |
| **Orders** | Orders with several product lines, saved in a single atomic transaction |
| **Customers and users** | List, edit and delete registered users |
| **Adaptive dashboard** | Sidebar modules, a table with a live record count and a detail card whose form changes with each module |
| **Light and dark themes** | Switch from the *Tema* menu; every open window updates instantly |
| **Keyboard shortcuts** | `Ctrl+N` new, `Ctrl+S` save, `Delete` removes the selected row |

## Screenshots

<table>
  <tr>
    <td width="50%"><img src="docs/screenshots/login.png" alt="Login screen with a football pitch brand panel" /></td>
    <td width="50%"><img src="docs/screenshots/dashboard-dark.png" alt="Dashboard in dark mode" /></td>
  </tr>
  <tr>
    <td align="center"><sub>Login: the brand sits in the centre circle</sub></td>
    <td align="center"><sub>Dark mode</sub></td>
  </tr>
  <tr>
    <td width="50%"><img src="docs/screenshots/dashboard-empty.png" alt="Dashboard before choosing a module" /></td>
    <td width="50%"><img src="docs/screenshots/sign-up.png" alt="Sign-up form" /></td>
  </tr>
  <tr>
    <td align="center"><sub>Empty state before choosing a module</sub></td>
    <td align="center"><sub>Sign-up form, adapted to the role</sub></td>
  </tr>
</table>

## Visual identity

*Matchwear* is the kit a team walks out in. The whole interface is built with **plain Swing and no external UI libraries**: the `view.ui` package holds the theme and every custom component.

![Pitch green](https://img.shields.io/badge/%231B7F4B-Pitch%20green-1B7F4B?style=flat-square)
![Stadium night](https://img.shields.io/badge/%230F241A-Stadium%20night-0F241A?style=flat-square)
![Yellow card](https://img.shields.io/badge/%23F2C230-Yellow%20card-F2C230?style=flat-square)
![Red card](https://img.shields.io/badge/%23C2343C-Red%20card-C2343C?style=flat-square)
![Chalk](https://img.shields.io/badge/%23F3F6F2-Chalk-F3F6F2?style=flat-square)

| Element | Decision |
|---|---|
| **Pitch** | The login panel and the sidebar are a pitch seen from above: mowed-grass stripes and chalk lines (centre circle, boxes, halfway line) drawn with Java2D |
| **Colours** | Pitch green for the main action, stadium night for the pitch, yellow card for warnings, red card for deleting |
| **Type** | [Oswald](https://github.com/googlefonts/OswaldFont), condensed like shirt numbers and scoreboards, for the brand and titles; Segoe UI (or the best available sans-serif) for everything else |
| **Scoreboard** | Each module shows its record count as a stadium scoreboard |
| **Logo** | A shirt with the number 10 and a yellow-card collar, drawn in code; it is also the window icon |
| **Actions** | Compact icon-only buttons (new, save, delete) with tooltips; delete stays outlined until hovered so it is never the default gesture |
| **Accessibility** | Visible keyboard focus, accessible names on icon buttons, readable contrast in both themes |

## Getting started

### Requirements

| Tool | Version |
|---|---|
| Java JDK | 17 or newer |
| MySQL Server | 8.0 |
| JDBC driver | mysql-connector-j 8.x |
| IDE | VS Code (Java Extension Pack), IntelliJ IDEA or Eclipse |

### 1. Create the database

Start MySQL (port `3306` by default) and run the SQL script from the [Database](#database) section in MySQL Workbench, DBeaver or the terminal. It creates the `proyecto_java` schema with 7 tables.

### 2. Configure the connection

Edit `src/db/ConexionDB.java` if your setup is different:

```java
private static final String URL  = "jdbc:mysql://localhost:3306/proyecto_java";
private static final String USER = "root";
private static final String PASS = "admin";
```

### 3. Add the JDBC driver

- **VS Code:** put the `.jar` in a `lib/` folder (it is picked up by `.vscode/settings.json`) or add it under *Java Projects → Referenced Libraries*.
- **IntelliJ IDEA:** `File → Project Structure → Libraries → + → From Maven` and search for `com.mysql:mysql-connector-j`.
- **Eclipse:** download the `.jar` from [dev.mysql.com](https://dev.mysql.com/downloads/connector/j/), then `Build Path → Add External Archives`.

### 4. Run

Run `src/Main.java`. The login window opens.

### 5. First sign-in

The database starts empty, so create a user first: click **Regístrate**, choose the **EMPLEADO** role, fill in the form and click **Crear cuenta**. Then sign in with those credentials.

```mermaid
flowchart LR
    L[Login] -->|valid credentials| D[Dashboard]
    L -->|no account yet| R[Sign up]
    R -->|CLIENTE| RC[Address + phone]
    R -->|EMPLEADO| RE[Job title + hire date]
    D --> C[Customers]
    D --> S[Shirts]
    D --> T[Tracksuits]
    D --> O[Orders]
    D --> U[Users]
```

## Architecture

The app follows **MVC** with a **DAO** layer, and data always flows in one direction:

```
View  →  Controller  →  DAO  →  MySQL
```

- **Model** (`model`, `dto`): domain entities and transfer objects for JOIN queries.
- **View** (`view`): passive Swing windows with no business logic. `view.ui` holds the theme and components.
- **Controller** (`controller`): handles view events and coordinates the DAOs.
- **DAO** (`dao`): one interface and one implementation per entity, so controllers depend on the contract, not the SQL.

**Technical highlights**

- `PreparedStatement` everywhere: no query concatenates user input.
- `try-with-resources` for every `Connection`, `PreparedStatement` and `ResultSet`.
- Manual transactions (`setAutoCommit(false)`, `commit`, `rollback`) for inserts that touch several tables.
- Batch inserts for order lines, and DTOs to keep JOIN results apart from the domain model.
- Java 17 features such as switch expressions and records.

<details>
<summary><b>Project structure</b></summary>

```
src/
 ├── Main.java                        Entry point: installs the theme and opens the login on the EDT
 ├── db/
 │    └── ConexionDB.java             JDBC connection to MySQL
 ├── model/                           Domain POJOs
 │    ├── Usuario.java                Base user
 │    ├── Cliente.java                Customer: shipping address and phone
 │    ├── Empleado.java               Employee: job title and hire date
 │    ├── Camiseta.java               Shirt
 │    ├── Chandal.java                Tracksuit
 │    ├── Pedido.java                 Order header
 │    └── LineaPedido.java            Order line
 ├── dto/                             Transfer objects for JOIN queries
 │    ├── PedidoDetalleDTO.java
 │    ├── LineaPedidoDetalleDTO.java
 │    └── ClienteResumenDTO.java
 ├── dao/                             Data access: interface + implementation per entity
 │    ├── UsuarioDAO / UsuarioDAOImpl
 │    ├── CamisetaDAO / CamisetaDAOImpl
 │    ├── ChandalDAO / ChandalDAOImpl
 │    └── PedidoDAO / PedidoDAOImpl
 ├── controller/
 │    ├── LoginController.java
 │    ├── RegistroController.java
 │    └── DashboardController.java
 └── view/
      ├── LoginView.java
      ├── RegistroView.java
      ├── DashboardView.java
      └── ui/                         Matchwear theme and components
           ├── Tema.java              Light and dark palettes, fonts
           ├── Boton.java             Buttons: primary, secondary, danger, nav, link, icon-only
           ├── Campos.java            Text, password and combo fields
           ├── Paneles.java           Pitch, scoreboard, panels, table and scroll bars
           ├── Iconos.java            Logo and icons drawn with Java2D
           └── fuentes/               Oswald (SIL OFL 1.1)
```

</details>

## Database

Users use **joined table inheritance**: shared fields live in `usuarios`, and `clientes` and `empleados` extend it with the same primary key. Order lines are **polymorphic**: `tipo_producto` says whether `id_producto` points to a shirt or a tracksuit, and the DAO layer enforces that link.

```mermaid
erDiagram
    USUARIOS ||--o| CLIENTES : "is a"
    USUARIOS ||--o| EMPLEADOS : "is a"
    CLIENTES ||--o{ PEDIDOS : places
    PEDIDOS ||--|{ LINEAS_PEDIDO : contains
    CAMISETAS ||--o{ LINEAS_PEDIDO : "CAMISETA lines"
    CHANDALES ||--o{ LINEAS_PEDIDO : "CHANDAL lines"

    USUARIOS {
        int id PK
        string username
        string email
        string nombre
        string apellidos
        string dni
        enum rol
    }
    CLIENTES {
        int id PK
        string direccion_envio
        string telefono_contacto
    }
    EMPLEADOS {
        int id PK
        string puesto
        date fecha_contratacion
    }
    CAMISETAS {
        int id PK
        string equipo
        string temporada
        string talla
        string dorsal_nombre
        decimal precio
        int stock_disponible
    }
    CHANDALES {
        int id PK
        string equipo
        string temporada
        string talla
        enum tipo
        decimal precio
        int stock_disponible
    }
    PEDIDOS {
        int id PK
        int id_cliente FK
        datetime fecha_compra
        decimal precio_total
    }
    LINEAS_PEDIDO {
        int id PK
        int id_pedido FK
        enum tipo_producto
        int id_producto
        int cantidad
        decimal precio_unidad
        decimal subtotal
    }
```

<details>
<summary><b>SQL script</b></summary>

```sql
CREATE DATABASE IF NOT EXISTS proyecto_java;
USE proyecto_java;

-- Base table
CREATE TABLE usuarios (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    username  VARCHAR(50)  NOT NULL UNIQUE,
    password  VARCHAR(255) NOT NULL,
    email     VARCHAR(100) NOT NULL UNIQUE,
    nombre    VARCHAR(50)  NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    dni       VARCHAR(20)  NOT NULL UNIQUE,
    rol       ENUM('CLIENTE', 'EMPLEADO') NOT NULL
);

-- Child table: customers
CREATE TABLE clientes (
    id                INT          PRIMARY KEY,
    direccion_envio   VARCHAR(255) NOT NULL,
    telefono_contacto VARCHAR(20)  NOT NULL,
    FOREIGN KEY (id) REFERENCES usuarios(id) ON DELETE CASCADE
);

-- Child table: employees
CREATE TABLE empleados (
    id                 INT          PRIMARY KEY,
    puesto             VARCHAR(100) NOT NULL,
    fecha_contratacion DATE         NOT NULL,
    FOREIGN KEY (id) REFERENCES usuarios(id) ON DELETE CASCADE
);

-- Main product: shirts
CREATE TABLE camisetas (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    equipo           VARCHAR(100)  NOT NULL,
    temporada        VARCHAR(20)   NOT NULL,
    talla            VARCHAR(10)   NOT NULL,
    dorsal_nombre    VARCHAR(100),
    precio           DECIMAL(10,2) NOT NULL,
    stock_disponible INT           NOT NULL DEFAULT 0
);

-- Second product: tracksuits
CREATE TABLE chandales (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    equipo            VARCHAR(100)  NOT NULL,
    temporada         VARCHAR(20)   NOT NULL,
    talla             VARCHAR(10)   NOT NULL,
    tipo              ENUM('ENTRENAMIENTO', 'CASUAL') NOT NULL,
    incluye_chaqueta  BOOLEAN       NOT NULL DEFAULT TRUE,
    incluye_pantalon  BOOLEAN       NOT NULL DEFAULT TRUE,
    precio            DECIMAL(10,2) NOT NULL,
    stock_disponible  INT           NOT NULL DEFAULT 0
);

-- Order header
CREATE TABLE pedidos (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    id_cliente   INT           NOT NULL,
    fecha_compra DATETIME      DEFAULT CURRENT_TIMESTAMP,
    precio_total DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    FOREIGN KEY (id_cliente) REFERENCES clientes(id) ON DELETE CASCADE
);

-- Order lines (polymorphic N:M)
CREATE TABLE lineas_pedido (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    id_pedido     INT           NOT NULL,
    tipo_producto ENUM('CAMISETA', 'CHANDAL') NOT NULL,
    id_producto   INT           NOT NULL,
    cantidad      INT           NOT NULL,
    precio_unidad DECIMAL(10,2) NOT NULL,
    subtotal      DECIMAL(10,2) GENERATED ALWAYS AS (cantidad * precio_unidad) STORED,
    FOREIGN KEY (id_pedido) REFERENCES pedidos(id) ON DELETE CASCADE
);
```

</details>

## Roadmap

- [ ] Hash passwords before storing them (BCrypt or PBKDF2)
- [ ] Read database credentials from environment variables
- [ ] Search and filters in every module
- [ ] Export orders to CSV

## Author

Made by **Lorena Mártir Moreno**, web development student (DAW) at IES Francisco Ayala, Granada.

[![GitHub](https://img.shields.io/badge/GitHub-lorenaMartir22-181717?style=flat-square&logo=github)](https://github.com/lorenaMartir22)

## Credits

- **Oswald** font © The Oswald Project Authors, licensed under the [SIL Open Font License 1.1](src/view/ui/fuentes/OFL.txt).
