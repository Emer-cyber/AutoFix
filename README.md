# 🚗 AutoFix Pro - Sistema Integral de Taller Mecánico & Órdenes de Trabajo

Plataforma web empresarial en **Spring Boot 3 / Java 21** bajo **Arquitectura Hexagonal (Puertos y Adaptadores)** para la administración integral de talleres automotrices, recepción vehicular, asignación de personal técnico según especialidad, catálogo de repuestos con control de stock en almacén y ciclo de vida de Órdenes de Trabajo (OT).

Proyecto desarrollado para el **4to Semestre - Tecsup Arequipa**.

---

## 🛠️ Tecnologías y Arquitectura

* **Backend:** Spring Boot 3.3.5 / Java 21 LTS
* **Arquitectura:** **Arquitectura Hexagonal Estricta (Ports & Adapters)**
  * `dominio`: Modelos POJO puros (`OrdenTrabajo`, `Repuesto`, `Vehiculo`, `Cliente`, `Mecanico`), puertos de entrada (`UseCase`) y salida (`RepositoryPort`). Cero acoplamiento a frameworks.
  * `aplicacion`: Servicios de aplicación puros (`OrdenTrabajoService`, `RepuestoService`, `VehiculoService`, etc.) instanciados explícitamente en `BeanConfig.java`.
  * `infraestructura`: Controladores REST, DTOs con Bean Validation, entidades JPA/Hibernate, repositorios Spring Data, adaptadores de persistencia y Spring Security.
* **Base de Datos:** H2 Database persistente en archivo local / compatible con PostgreSQL.
* **Documentación Interactiva:** Swagger OpenAPI 3 en `/swagger-ui/index.html`.
* **Frontend:** HTML5, CSS3, JavaScript Asíncrono, Bootstrap 5.3, FontAwesome 6, Google Fonts (`Plus Jakarta Sans`), Tablero Kanban interactivo y diseño automotriz responsivo.
* **Pruebas:** JUnit 5 con suite unitaria de lógica de negocio (`AutoFixProFlujoTest`).

---

## 👥 Estructura de Sustentación para 2 Integrantes

| Integrante | Rol en la Sustentación | Responsabilidades y Módulos |
| :--- | :--- | :--- |
| **Integrante 1 (Operativo & Taller)** | **Líder de Órdenes & Almacén** | • **Tablero Kanban**: Ciclo de vida de la OT (`Recepción` $\rightarrow$ `Diagnóstico` $\rightarrow$ `En Reparación` $\rightarrow$ `Finalizado` $\rightarrow$ `Entregado`).<br>• **Control de Almacén**: Descuento automático de inventario al vincular repuestos a la orden.<br>• **Liquidación de Costos**: Recálculo automático ($\text{Mano de Obra} + \text{Repuestos}$).<br>• **Alertas de Stock**: Filtrado en tiempo real de repuestos con $\text{stock} \le \text{stockMinimo}$. |
| **Integrante 2 (Flota & Soporte)** | **Líder de Clientes, Vehículos & Personal** | • **Recepción Vehicular & Clientes**: Validación de placa única y DNI/RUC.<br>• **Control de Kilometraje**: Regla que prohíbe reducir el odómetro vehicular.<br>• **Personal Técnico**: Roster de mecánicos por especialidad automotriz y toggle de disponibilidad.<br>• **Historial Clínico por Placa**: Búsqueda histórica de todos los mantenimientos asociados a un automóvil. |

---

## 📋 Requisitos Previos

* **Java JDK 21** o superior instalado y configurado en el `PATH`.
* **Apache Maven 3.9+** (o usar Maven Wrapper).
* **Navegador web moderno** (Chrome, Edge, Firefox).

---

## 🚀 Cómo Ejecutar el Proyecto Localmente

1. **Clonar el repositorio:**
   ```bash
   git clone https://github.com/Emer-cyber/FutbolScout.git
   cd FutbolScout
   ```

2. **Compilar y empaquetar con Maven:**
   ```bash
   mvn clean package -DskipTests
   ```

3. **Ejecutar la suite de pruebas unitarias:**
   ```bash
   mvn test -Dtest=AutoFixProFlujoTest
   ```

4. **Iniciar la aplicación:**
   ```bash
   java -jar target/futbolscout-0.0.1-SNAPSHOT.jar
   ```

5. **Acceder en el navegador:**
   * 🖥️ **Plataforma Web del Taller:** [http://localhost:8080](http://localhost:8080)
   * 📘 **Swagger OpenAPI:** [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
   * 🗄️ **Consola H2:** [http://localhost:8080/h2-console](http://localhost:8080/h2-console) (JDBC: `jdbc:h2:file:./data/futbolscoutdb`)

---

## 🔌 Endpoints REST Principales (Swagger)

* `/api/v1/ordenes-trabajo`: Apertura, asignación de mecánicos, carga de mano de obra y consumo de repuestos.
* `/api/v1/repuestos`: Catálogo, reabastecimiento directo, despacho y alertas de stock bajo.
* `/api/v1/vehiculos`: Registro vehicular, actualización de odómetro y búsqueda por placa.
* `/api/v1/clientes`: Directorio de clientes con DNI o RUC.
* `/api/v1/mecanicos`: Personal técnico con especialidades y disponibilidad en boxes.
