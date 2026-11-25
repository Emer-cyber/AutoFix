# ⚽ FutbolScout - Plataforma de Gestión de Torneos y Scouting Deportivo

Plataforma web profesional para gestión de campeonatos de fútbol formativo/juvenil, seguimiento de talentos deportivos (*scouting*), arbitraje en vivo y tablas de posiciones automatizadas con algoritmo Round-Robin.

---

## 🚀 Tecnologías y Arquitectura

* **Backend:** Spring Boot 3.3.5 / Java 21
* **Arquitectura:** **Arquitectura Hexagonal (Puertos y Adaptadores)**
  * `dominio`: Modelos POJO puros, contratos de repositorios y casos de uso (0 dependencias de framework).
  * `aplicacion`: Servicios de orquestación de negocio.
  * `infraestructura`: Controladores REST, JPA/Hibernate, Spring Security JWT, adaptadores web y configuración.
* **Seguridad:** Autenticación JWT con roles diferenciados (`ORGANIZADOR`, `ARBITRO`, `VISOR`).
* **Base de Datos:** H2 Database persistente en archivo / PostgreSQL.
* **Documentación API:** Swagger / OpenAPI 3.0 en `/swagger-ui.html`.
* **Frontend:** HTML5, CSS3, JavaScript modular, Bootstrap 5.3, FontAwesome 6, Google Fonts (`Bebas Neue`), diseño deportivo estilo Matchday Broadcast.

---

## 📋 Requisitos Previos

* **Java JDK 21** o superior instalado y configurado en el `PATH`.
* **Apache Maven 3.9+** (o usar Maven Wrapper).
* **Navegador web moderno** (Chrome, Edge, Firefox).

---

## 🛠️ Cómo Ejecutar el Proyecto Localmente

1. **Clonar el repositorio:**
   ```bash
   git clone https://github.com/Emer-cyber/FutbolScout.git
   cd FutbolScout
   ```

2. **Compilar y empaquetar con Maven:**
   ```bash
   mvn clean package -DskipTests
   ```

3. **Iniciar la aplicación:**
   ```bash
   java -jar target/futbolscout-0.0.1-SNAPSHOT.jar
   ```

4. **Abrir en el navegador:**
   * Aplicación Web: [http://localhost:8080](http://localhost:8080)
   * Swagger OpenAPI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

---

## 👥 Cuentas de Acceso y Roles de Prueba

| Rol | Usuario | Contraseña | Capacidades |
| :--- | :--- | :--- | :--- |
| **Organizador** | `organizador` | `admin123` | Crear torneos, registrar clubes y futbolistas, generar fixture Round-Robin |
| **Árbitro** | `arbitro` | `arbitro123` | Iniciar partidos, registrar goles, tarjetas, faltas y finalizar encuentros |
| **Scout / Visor** | `scout` | `scout123` | Explorar futbolistas en el radar y agregarlos a su lista de seguimiento |
| **Público / Invitado** | *(Sin sesión)* | *(Ninguna)* | Consultar la tabla de posiciones y estadísticas de cualquier torneo |

---

## 📁 Estructura del Proyecto

```
FutbolScout/
├── src/
│   ├── main/
│   │   ├── java/com/futbolscout/
│   │   │   ├── dominio/            # Modelos puros, puertos de entrada y salida
│   │   │   ├── aplicacion/         # Servicios de aplicación y lógica de negocio
│   │   │   └── infraestructura/    # Controladores REST, JPA, Spring Security, Swagger
│   │   └── resources/
│   │       ├── application.yml     # Configuración de base de datos y JWT
│   │       └── static/             # Frontend web (index.html, app.js, style.css, img/)
│   └── test/                       # Pruebas unitarias
├── docker-compose.yml              # Configuración opcional para PostgreSQL
├── pom.xml                         # Dependencias Maven y configuración del build
└── README.md
```
