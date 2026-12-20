<div align="center">

# Matchkit

**Todo el material del club, en su sitio.**

Gestión de una tienda de equipaciones de fútbol: camisetas, chándales, clientes y pedidos.

Aplicación de escritorio en Java (Swing) con arquitectura MVC, patrón DAO y MySQL.

![Java](https://img.shields.io/badge/Java-17-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/Swing-UI-1B7F4B?style=flat-square)
![MySQL](https://img.shields.io/badge/MySQL-8-4479A1?style=flat-square&logo=mysql&logoColor=white)
![MVC](https://img.shields.io/badge/Arquitectura-MVC%20%2B%20DAO-13211A?style=flat-square)

</div>

![Panel principal de Matchkit](docs/capturas/dashboard.png)

<p align="center">
  <img src="docs/capturas/login.png" width="49%" alt="Pantalla de inicio de sesión" />
  <img src="docs/capturas/dashboard-oscuro.png" width="49%" alt="Panel en modo oscuro" />
</p>

<sub>Las capturas usan datos de ejemplo.</sub>

---

## Identidad visual

El *match kit* es la equipación con la que un equipo sale a jugar. Matchkit es donde la tienda tiene controlado todo ese material: camisetas, chándales, clientes y pedidos. La interfaz está hecha en **Swing puro, sin librerías externas**: el paquete `view.ui` define el tema y los componentes.

| Elemento | Decisión |
|---|---|
| Césped | La barra lateral y la pantalla de inicio son un campo visto desde arriba: franjas de césped segado y líneas de cal (círculo central, áreas, medio campo) dibujadas con Java2D |
| Colores | Verde césped para la acción principal, "noche de estadio" para el campo, amarillo tarjeta para avisos y rojo tarjeta para borrar |
| Tipografía | [Oswald](https://github.com/googlefonts/OswaldFont), condensada como los dorsales y los marcadores, para la marca y los títulos; Segoe UI (o la mejor sans-serif disponible) para el resto |
| Marcador | El número de registros de cada módulo se muestra como un marcador de estadio |
| Logo | Una camiseta con el 10 y el cuello en amarillo tarjeta, dibujada en código; también es el icono de las ventanas |
| Acciones | Botones compactos solo con icono en la ficha (nuevo, guardar, eliminar), con el nombre al pasar el ratón; eliminar se rellena de rojo solo al pasar por encima |
| Atajos | `Ctrl+N` nuevo, `Ctrl+S` guardar y `Supr` eliminar (con la tabla seleccionada) |
| Temas | Claro y oscuro, se cambian en el menú **Tema** sin reiniciar la ventana |

---|---|
| Colores | Verde césped para la acción principal, "noche de estadio" en la barra lateral, amarillo tarjeta para avisos y rojo tarjeta para borrar |
| Temas | Claro y oscuro, se cambian en el menú **Tema** sin reiniciar la ventana |
| Tipografía | Segoe UI en Windows (o la mejor sans-serif disponible) |
| Iconos | Dibujados con Java2D: se ven nítidos a cualquier tamaño y cambian de color con el tema |
| Componentes | Botones, campos con texto de ejemplo, desplegables, tabla con filas alternas y barras de desplazamiento finas |

---

## 1. Descripción General del Proyecto

### Dominio elegido
El proyecto consiste en una **aplicación de escritorio** desarrollada en Java para la gestión integral de una **tienda de ropa deportiva de fútbol**. La tienda comercializa dos tipos de productos: camisetas de equipos y chándales (de entrenamiento o casual).

### Objetivo de la aplicación
Proporcionar una herramienta de gestión interna que permita a empleados y administradores:

- Registrar y autenticar usuarios con distintos roles (Cliente / Empleado).
- Gestionar el catálogo de productos (camisetas y chándales) con control de stock.
- Registrar pedidos de clientes compuestos por uno o varios productos.
- Consultar listados completos con información cruzada de clientes, productos y pedidos.

### Funcionalidades principales

| Funcionalidad | Descripción |
|---|---|
| Login | Autenticación de usuarios con validación de credenciales |
| Registro dinámico | Formulario que adapta sus campos según el rol elegido (Cliente / Empleado) |
| Gestión de Camisetas | CRUD completo con búsqueda por equipo y control de stock |
| Gestión de Chándales | CRUD completo con filtro por tipo (Entrenamiento / Casual) |
| Gestión de Pedidos | Creación de pedidos con múltiples líneas de producto y transacción atómica |
| Gestión de Usuarios | Listado, modificación y eliminación de usuarios registrados |
| Dashboard adaptativo | Barra lateral de módulos, tabla con contador de registros y ficha CRUD dinámica |
| Tema claro / oscuro | Cambio de tema desde el menú, aplicado al momento en todas las ventanas |

---

## 2. Arquitectura y Estructura del Proyecto

### Arquitectura MVC (Modelo - Vista - Controlador)

La aplicación sigue estrictamente el patrón **MVC**, separando responsabilidades en tres capas:

- **Modelo (`model`, `dto`):** representa los datos y entidades del dominio.
- **Vista (`view`):** contiene las ventanas Swing, sin lógica de negocio.
- **Controlador (`controller`):** gestiona los eventos de la vista y coordina las operaciones con la capa DAO.

La comunicación entre capas sigue siempre la dirección:

```
Vista → Controlador → DAO → Base de Datos
```

### Patrón DAO (Data Access Object)

Cada entidad de base de datos tiene:

- Una **interfaz** (`EntidadDAO`) que define el contrato de operaciones.
- Una **implementación concreta** (`EntidadDAOImpl`) que ejecuta las consultas SQL usando `PreparedStatement` y `try-with-resources`.

Esto permite que los controladores dependan de la interfaz, no de la implementación concreta, facilitando el mantenimiento y la escalabilidad.

### Estructura de paquetes

```
src/
 ├── Main.java                        — Punto de entrada (lanza LoginView en el EDT)
 │
 ├── db/
 │    └── ConexionDB.java             — Gestión de la conexión JDBC a MySQL
 │
 ├── model/                           — POJOs de dominio
 │    ├── Usuario.java                — Clase base con atributos comunes
 │    ├── Cliente.java                — Hereda de Usuario; añade dirección y teléfono
 │    ├── Empleado.java               — Hereda de Usuario; añade puesto y fecha contratación
 │    ├── Camiseta.java               — Entidad principal de producto
 │    ├── Chandal.java                — Segunda entidad de producto
 │    ├── Pedido.java                 — Cabecera del pedido
 │    └── LineaPedido.java            — Línea de detalle de un pedido
 │
 ├── dto/                             — Objetos de transferencia para consultas con JOIN
 │    ├── PedidoDetalleDTO.java       — Pedido + datos del cliente
 │    ├── LineaPedidoDetalleDTO.java  — Línea + descripción del producto
 │    └── ClienteResumenDTO.java      — Datos planos de cliente para vistas
 │
 ├── dao/                             — Capa de acceso a datos
 │    ├── UsuarioDAO.java             — Interfaz
 │    ├── UsuarioDAOImpl.java         — Implementación con transacción manual
 │    ├── CamisetaDAO.java            — Interfaz
 │    ├── CamisetaDAOImpl.java
 │    ├── ChandalDAO.java             — Interfaz
 │    ├── ChandalDAOImpl.java
 │    ├── PedidoDAO.java              — Interfaz
 │    └── PedidoDAOImpl.java          — Inserción por batch + UNION JOIN
 │
 ├── controller/                      — Lógica de negocio y eventos
 │    ├── LoginController.java
 │    ├── RegistroController.java
 │    └── DashboardController.java
 │
 └── view/                            — Ventanas Swing
      ├── LoginView.java
      ├── RegistroView.java
      ├── DashboardView.java
      └── ui/                         — Tema y componentes de Matchkit
           ├── Tema.java              — Paletas clara y oscura, tipografía
           ├── Boton.java             — Botones (principal, secundario, peligro, navegación, enlace)
           ├── Campos.java            — Campos de texto, contraseña y desplegable
           ├── Paneles.java           — Césped, marcador, paneles, tabla y barras de desplazamiento
           ├── Iconos.java            — Logo e iconos dibujados con Java2D
           └── fuentes/               — Oswald (licencia SIL OFL 1.1, ver OFL.txt)
```

### Decisiones técnicas destacadas

- **Java 17+** con uso de switch expressions y `var` donde aplica.
- **`PreparedStatement` exclusivo:** ninguna consulta concatena variables de usuario.
- **`try-with-resources`** en todos los bloques que abren `Connection`, `PreparedStatement` o `ResultSet`.
- **Transacciones manuales** (`setAutoCommit(false)` + `commit` + `rollback`) en inserciones que afectan a varias tablas.
- **DTOs** para desacoplar los resultados de consultas JOIN del modelo de dominio.
- Las vistas son **completamente pasivas**: no contienen lógica de negocio.

---

## 3. Modelo de Base de Datos

### Diagrama de tablas y relaciones

```
usuarios (tabla base)
    │
    ├──▶ clientes  (id FK → usuarios.id, ON DELETE CASCADE)
    └──▶ empleados (id FK → usuarios.id, ON DELETE CASCADE)

camisetas ──┐
            ├──▶ lineas_pedido (tipo_producto + id_producto, integridad gestionada en DAO)
chandales ──┘
                    │
                    └──▶ pedidos (id_pedido FK, ON DELETE CASCADE)
                                │
                                └──▶ clientes (id_cliente FK, ON DELETE CASCADE)
```

### Herencia: Joined Table Inheritance

Se aplica el patrón **Joined Table Inheritance**: los atributos comunes a todo usuario se almacenan en `usuarios`, y los específicos de cada subtipo en tablas hijas (`clientes`, `empleados`) que comparten la misma clave primaria.

```
usuarios          clientes              empleados
─────────         ────────────          ──────────────────
id (PK)    ◀──── id (PK, FK)    id (PK, FK) ────▶ id (PK)
username          direccion_envio       puesto
password          telefono_contacto     fecha_contratacion
email
nombre
apellidos
dni
rol (ENUM)
```

### Pedidos con múltiples productos (diseño polimórfico)

Para soportar pedidos con camisetas y chándales mezclados, se usa una tabla `lineas_pedido` con los campos `tipo_producto` (ENUM) e `id_producto` (INT), que apunta a `camisetas` o `chandales` según el valor del ENUM. La integridad referencial en este caso se gestiona en la capa DAO.

### Script SQL completo

```sql
CREATE DATABASE IF NOT EXISTS proyecto_java;
USE proyecto_java;

-- Tabla Base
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

-- Tabla Hija: clientes
CREATE TABLE clientes (
    id                INT          PRIMARY KEY,
    direccion_envio   VARCHAR(255) NOT NULL,
    telefono_contacto VARCHAR(20)  NOT NULL,
    FOREIGN KEY (id) REFERENCES usuarios(id) ON DELETE CASCADE
);

-- Tabla Hija: empleados
CREATE TABLE empleados (
    id                 INT          PRIMARY KEY,
    puesto             VARCHAR(100) NOT NULL,
    fecha_contratacion DATE         NOT NULL,
    FOREIGN KEY (id) REFERENCES usuarios(id) ON DELETE CASCADE
);

-- Entidad Principal: camisetas
CREATE TABLE camisetas (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    equipo           VARCHAR(100)  NOT NULL,
    temporada        VARCHAR(20)   NOT NULL,
    talla            VARCHAR(10)   NOT NULL,
    dorsal_nombre    VARCHAR(100),
    precio           DECIMAL(10,2) NOT NULL,
    stock_disponible INT           NOT NULL DEFAULT 0
);

-- Segunda entidad de producto: chandales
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

-- Cabecera del pedido
CREATE TABLE pedidos (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    id_cliente   INT           NOT NULL,
    fecha_compra DATETIME      DEFAULT CURRENT_TIMESTAMP,
    precio_total DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    FOREIGN KEY (id_cliente) REFERENCES clientes(id) ON DELETE CASCADE
);

-- Líneas de pedido (relación N:M polimórfica)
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

---

## 4. Instrucciones de Instalación y Ejecución

### Requisitos previos

| Herramienta | Versión mínima |
|---|---|
| Java JDK | 17 |
| MySQL Server | 8.0 |
| IDE recomendado | IntelliJ IDEA / Eclipse |
| Conector JDBC | mysql-connector-j 8.x |

### Paso 1 — Configurar la base de datos

1. Inicia tu servidor MySQL (por defecto en el puerto `3306`, como indica `ConexionDB.java`).
2. Abre un cliente MySQL (MySQL Workbench, DBeaver o terminal).
3. Copia y ejecuta el **script SQL completo** del apartado anterior.
4. Verifica que se han creado las 7 tablas en el esquema `proyecto_java`.

### Paso 2 — Configurar la conexión

Abre el archivo `src/db/ConexionDB.java` y ajusta los parámetros si tu entorno es distinto:

```java
private static final String URL  = "jdbc:mysql://localhost:3306/proyecto_java";
private static final String USER = "root";
private static final String PASS = "admin";
```

### Paso 3 — Añadir el conector JDBC al proyecto

**En IntelliJ IDEA:**
1. `File` → `Project Structure` → `Libraries` → `+` → `From Maven`.
2. Busca `mysql:mysql-connector-j:8.x.x` y añádelo.

**En Eclipse:**
1. Descarga el `.jar` desde [dev.mysql.com/downloads/connector/j](https://dev.mysql.com/downloads/connector/j/).
2. Click derecho sobre el proyecto → `Build Path` → `Add External Archives`.
3. Selecciona el `.jar` descargado.

### Paso 4 — Compilar y ejecutar

1. Abre el proyecto en tu IDE.
2. Localiza la clase `src/Main.java`.
3. Ejecuta el método `main`.
4. Se abrirá la ventana de **Login**.

### Paso 5 — Primer acceso

Como la base de datos está vacía, primero debes registrar un usuario:

1. En la pantalla de Login, pulsa **Regístrate**.
2. Selecciona el rol **EMPLEADO**, rellena todos los campos y pulsa **Crear cuenta**.
3. Vuelve al inicio de sesión y entra con las credenciales recién creadas.
4. Accederás al **Dashboard principal** con todos los módulos disponibles.

### Estructura de navegación de la aplicación

```
Login
 ├── [Credenciales correctas] ──▶ Dashboard
 │                                  ├── Clientes
 │                                  ├── Camisetas  (CRUD completo)
 │                                  ├── Chándales  (CRUD completo)
 │                                  ├── Pedidos
 │                                  └── Usuarios
 └── [¿No tienes cuenta?] ──▶ Registro
                                  ├── Rol CLIENTE  (dirección + teléfono)
                                  └── Rol EMPLEADO (puesto + fecha contratación)
```

---

## Créditos

- Fuente **Oswald** © The Oswald Project Authors, bajo licencia [SIL Open Font License 1.1](src/view/ui/fuentes/OFL.txt).
