# 🪶 App Indígenas

Aplicación de escritorio para la gestión de registros de comunidades indígenas y sus usuarios, desarrollada en **Java 17** con **Swing**, **JPA (EclipseLink)** y **MySQL**.

<p align="center">
  <a href="https://openjdk.org/projects/jdk/17/"><img src="https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 17"></a>
  <a href="https://maven.apache.org/"><img src="https://img.shields.io/badge/Maven-3-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white" alt="Maven"></a>
  <a href="https://docs.oracle.com/javase/tutorial/uiswing/"><img src="https://img.shields.io/badge/Swing-GUI-007396?style=for-the-badge&logo=java&logoColor=white" alt="Swing"></a>
  <a href="https://www.formdev.com/flatlaf/"><img src="https://img.shields.io/badge/FlatLaf-3.2-2C2255?style=for-the-badge&logo=jetbrains&logoColor=white" alt="FlatLaf"></a>
  <a href="https://www.eclipse.org/eclipselink/"><img src="https://img.shields.io/badge/EclipseLink-JPA_2.7-1E4B8F?style=for-the-badge&logo=eclipse&logoColor=white" alt="EclipseLink"></a>
  <a href="https://www.mysql.com/"><img src="https://img.shields.io/badge/MySQL-8.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white" alt="MySQL"></a>
  <a href="https://netbeans.apache.org/"><img src="https://img.shields.io/badge/NetBeans-IDE-1B6AC6?style=for-the-badge&logo=apachenetbeanside&logoColor=white" alt="NetBeans"></a>
</p>

---

## ✨ Características

- 🔐 **Login con control de roles:** `ADMIN` accede al panel administrativo y `usuario` a la vista de consulta.
- 🧾 **CRUD de indígenas:** listar, agregar, editar y eliminar registros.
- 👥 **Gestión de usuarios:** crear, editar, listar y eliminar usuarios, asignando roles.
- 🌙 **Modo oscuro global:** se aplica a todas las pantallas y paneles, con estado compartido entre ventanas.
- 🖼️ **Login ilustrado:** conserva sus imágenes propias mientras el resto de los paneles usa fondos limpios.
- 🪟 **Ventanas nativas:** decoración estándar del sistema, sin botones personalizados de minimizar/maximizar/cerrar.

---

## 🧰 Tecnologías usadas

| Tecnología | Uso en el proyecto | Enlace |
| --- | --- | --- |
| **Java 17** | Lenguaje y plataforma principal | [openjdk.org](https://openjdk.org/projects/jdk/17/) |
| **Swing** | Interfaz gráfica de escritorio | [Documentación Swing](https://docs.oracle.com/javase/tutorial/uiswing/) |
| **FlatLaf 3.2** | Look & Feel moderno y temas IntelliJ | [formdev.com/flatlaf](https://www.formdev.com/flatlaf/) |
| **JPA 2.2 + EclipseLink 2.7** | Mapeo objeto-relacional y persistencia | [eclipse.org/eclipselink](https://www.eclipse.org/eclipselink/) |
| **MySQL 8 + Connector/J** | Base de datos relacional | [dev.mysql.com](https://dev.mysql.com/doc/connector-j/en/) |
| **Maven** | Construcción y gestión de dependencias | [maven.apache.org](https://maven.apache.org/) |
| **AbsoluteLayout (NetBeans)** | Posicionamiento absoluto en formularios Swing | [NetBeans Matisse](https://netbeans.apache.org/) |
| **FS-FactorySystem (JAR local)** | Componentes visuales personalizados (`JEImagePanel`, `JPanelRound`, `JPanelTransparente`, campos con placeholder) | [`lib/`](lib/) |
| **JasperReports 3.5.3** | Dependencia declarada para reportes | [jasperreports.com](https://community.jaspersoft.com/project/jasperreports-library) |

---

## 🏗️ Arquitectura

La aplicación sigue una separación por capas: la interfaz Swing delega la lógica en `Controladora`, esta en `ControladoraPersistencia` y finalmente en los controladores JPA que hablan con MySQL mediante EclipseLink.

```mermaid
flowchart TB
    subgraph UI["🖥️ Capa de presentación (Swing)"]
        L[LoginInicial]
        BI[BdIndigenas]
        BU[BdUsuarios]
        CR[CrearUsu]
        ED[EditarUsu]
        PA[PantallaAgregar]
        PE[PantallaEditar]
        PU[PantallaUsuarios]
        T[Tema / PanelImagen]
    end

    subgraph LOGIC["🧠 Lógica de negocio"]
        C[Controladora]
    end

    subgraph PERSIST["🗄️ Persistencia"]
        CP[ControladoraPersistencia]
        JPA[Controladoras JPA<br/>Indigenas / Rol / User]
        EL[EclipseLink JPA]
    end

    DB[(🐬 MySQL<br/>indigenas_berastegui)]

    UI --> C
    C --> CP
    CP --> JPA
    JPA --> EL
    EL --> DB
```

### Modelo de datos

```mermaid
erDiagram
    ROL ||--o{ USER : "agrupa"
    ROL {
        int id PK
        string nombreRol
        string descripcion
    }
    USER {
        int id PK
        string nombreUsu
        string contrasenia
        int fk_rol FK
    }
    INDIGENAS {
        int id PK
        int numeroDoc
        string tipoDoc
        string nombre
        string apellido
        string fecha_nac
    }
```

### Navegación por roles

```mermaid
flowchart LR
    App([🚀 AppIndigenas]) --> Login[LoginInicial]
    Login -->|ADMIN| BI[BdIndigenas]
    Login -->|usuario| PU[PantallaUsuarios]
    BI --> PA[PantallaAgregar]
    BI --> PE[PantallaEditar]
    BI --> BU[BdUsuarios]
    BU --> CR[CrearUsu]
    BU --> ED[EditarUsu]
    BI -->|🌙 toggle| T[Tema global]
```

---

## 🧭 Decisiones tomadas

- **Java + Swing + FlatLaf** para una aplicación de escritorio liviana, con apariencia moderna y sin depender de un navegador.
- **JPA/EclipseLink con `RESOURCE_LOCAL`** como capa de persistencia, usando `persistence.xml` y generación automática del esquema (`schema-generation.database.action=create`).
- **Arquitectura en capas:** `igu` (vistas Swing) → `logica.Controladora` → `persistencia.ControladoraPersistencia` → controladores JPA.
- **Roles y navegación diferenciada:** el rol `ADMIN` gestiona indígenas y usuarios; el rol `usuario` accede solo a la consulta.
- **Contraseñas:** los campos de contraseña usan `getPassword()` (`char[]`) en lugar de `getText()` para no exponer la clave como `String` en los formularios.
- **Modo oscuro centralizado en `Tema`:** guarda los colores originales de cada componente y los aplica/restaura en todas las ventanas, manteniendo el estado al navegar entre pantallas.
- **`PanelImagen` para el login:** aplica un velo oscuro sobre las imágenes del login cuando el modo oscuro está activo; el resto de paneles usa fondos planos sin imágenes de fondo.
- **Decoración nativa de ventanas:** se eliminaron los botones personalizados de minimizar/maximizar/cerrar y los archivos `.form` de NetBeans para simplificar el mantenimiento.
- **Componentes propios de UI** (`JPanelRound`, `JPanelTransparente`, campos con placeholder) provistos por el JAR local `FS-FactorySystem`.
- **Limpieza del repositorio:** `.gitignore` excluye `target/`, `.idea`, `.vscode`, `.atl` y `*.form`; `.gitattributes` normaliza los finales de línea.
- **Calidad y trabajo en equipo:** `master` protegida con PR obligatorio, al menos 1 revisión, historial lineal, conversaciones resueltas y eliminación automática de ramas al mergear.

> ⚠️ **Nota:** las credenciales de MySQL están actualmente en `persistence.xml`. Se recomienda moverlas a variables de entorno y rotar la contraseña antes de publicar el proyecto en producción.

---

## 🚀 Cómo ejecutar

### Requisitos

- ☕ Java 17
- 📦 Maven 3.8+
- 🐬 MySQL 8 en `localhost:3306`
- 🗄️ Base de datos `indigenas_berastegui`

### Pasos

1. Clonar el repositorio:
   ```bash
   git clone https://github.com/JimsimroDev/Crud-completo-con-Java-y-Mysql.git
   cd Crud-completo-con-Java-y-Mysql
   ```
2. Configurar la conexión en `src/main/resources/META-INF/persistence.xml`.
3. Compilar:
   ```bash
   mvn compile
   ```
4. Ejecutar la clase principal `com.kejhoma.appindigenas.AppIndigenas` desde tu IDE (NetBeans, IntelliJ, VS Code) o con Maven.

---

## 📁 Estructura del proyecto

```text
src/main/java/com/kejhoma/appindigenas/
├── AppIndigenas.java            # Punto de entrada y Look & Feel
├── logica/                      # Entidades y reglas de negocio
│   ├── Controladora.java
│   ├── Indigenas.java
│   ├── Rol.java
│   └── User.java
├── perisntencia/                # Controladores JPA y persistencia
│   ├── IndigenasJpaController.java
│   ├── RolJpaController.java
│   ├── UserJpaController.java
│   └── exceptions/
│       └── ControladoraPersistencia.java
└── igu/                         # Vistas Swing
    ├── LoginInicial.java
    ├── BdIndigenas.java
    ├── BdUsuarios.java
    ├── CrearUsu.java
    ├── EditarUsu.java
    ├── PantallaAgregar.java
    ├── PantallaEditar.java
    ├── PantallaUsuarios.java
    ├── PanelImagen.java
    └── Tema.java
src/main/resources/
├── META-INF/persistence.xml     # Configuración de JPA/MySQL
└── img/                         # Iconos e imágenes del login
```

---

## 👨‍💻 Autor

<p align="center">
  <a href="https://github.com/JimsimroDev"><img src="https://img.shields.io/badge/GitHub-JimsimroDev-181717?style=for-the-badge&logo=github&logoColor=white" alt="GitHub"></a>
  <a href="https://github.com/JimsimroDev/Crud-completo-con-Java-y-Mysql"><img src="https://img.shields.io/badge/Repo-Crud__Java__MySQL-2ea44f?style=for-the-badge&logo=git&logoColor=white" alt="Repositorio"></a>
</p>

<p align="center"><strong>Hecho con ❤️ por <a href="https://github.com/JimsimroDev">JimsimroDev</a></strong></p>
