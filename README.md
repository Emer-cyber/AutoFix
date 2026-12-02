# AutoFix Pro

Sistema web para gestionar un taller automotriz. Proyecto de Desarrollo de Aplicaciones Web, cuarto ciclo, Diseño y Desarrollo de Software, Tecsup Arequipa.

## Problema y alcance

Centraliza clientes, vehículos, solicitudes de citas, asignación de técnicos, órdenes de trabajo, mano de obra y almacén. El cliente consulta su atención con placa y documento del titular. El personal trabaja con una sesión JWT y permisos aplicados en el servidor.

## Arquitectura hexagonal

El dominio y la aplicación son Java puro: no importan Spring, JPA ni infraestructura. Spring Boot compone los servicios y sus adaptadores en `BeanConfig`.

```mermaid
flowchart LR
    UI[Interfaz Bootstrap] --> REST[Adaptadores REST]
    REST --> ENTRADA[Puertos de entrada]
    ENTRADA --> CASOS[Servicios de aplicación]
    CASOS --> SALIDA[Puertos de salida]
    ADAPTADORES[Adaptadores JPA y seguridad] -. implementan .-> SALIDA
    ADAPTADORES --> DB[(H2 / PostgreSQL)]
```

- `dominio/modelo`: entidades de negocio, estados, movimientos y respuestas del portal.
- `dominio/puerto/entrada`: contratos de los casos de uso.
- `dominio/puerto/salida`: contratos de persistencia, códigos y seguridad.
- `aplicacion/servicio`: coordinación y reglas de negocio.
- `infraestructura/adaptador/entrada/rest`: HTTP, DTOs y validaciones de entrada.
- `infraestructura/adaptador/salida`: JPA, mapeadores, JWT y BCrypt.
- `infraestructura/configuracion`: composición, permisos y decoración transaccional.

`CasosDeUsoTransaccionales` abre una transacción en la entrada al caso de uso. Las llamadas internas comparten esa transacción. Si falla el guardado de una orden, su movimiento o su stock, el conjunto se revierte. Los bloqueos de filas serializan consumos concurrentes y operaciones sobre un vehículo. El núcleo sigue independiente de Spring.

## Tecnologías

Java 21, Spring Boot 3.3.5, Spring MVC, Spring Data JPA/Hibernate, Spring Security, JWT, BCrypt, Bean Validation, OpenAPI/Swagger y JUnit 5. Frontend con Bootstrap 5.3.3, JavaScript por módulos de responsabilidad y CSS adaptable. Las fuentes, iconos y librerías visuales se sirven localmente.

## Ejecutar

Requiere JDK 21 y Maven 3.9 o superior. Desde la carpeta del proyecto:

```powershell
mvn clean verify
java -jar target/autofixpro-0.0.1-SNAPSHOT.jar
```

- Aplicación: http://localhost:8080
- Swagger: http://localhost:8080/swagger-ui/index.html
- Contrato OpenAPI: http://localhost:8080/api-docs

La base H2 se conserva en `data/autofixprodb.mv.db`. El esquema se actualiza de forma aditiva. No elimines `data/` para recompilar. La consola H2 está desactivada. El secreto JWT admite la variable `AUTOFIX_JWT_SECRET`; la configuración incluida permite la demostración local.

Para el perfil PostgreSQL opcional:

```powershell
docker compose up -d
java -jar target/autofixpro-0.0.1-SNAPSHOT.jar --spring.profiles.active=postgres
```

## Cuentas de demostración y permisos

| Usuario | Contraseña de demostración | Función |
|---|---|---|
| admin | admin123 | Administración y flujo completo |
| mecanico | mecanico123 | Consulta, diagnóstico, servicios, consumo de repuestos y finalización |
| cajero | cajero123 | Recepción, clientes, vehículos, citas y entrega |

ADMIN y JEFE_TALLER gestionan datos maestros y almacén. Solo ADMIN puede crear cuentas del personal mediante `/api/v1/autenticacion/usuarios`. El registro público únicamente admite CLIENTE. Los perfiles y registros nunca devuelven el hash de contraseña.

El portal del cliente pide placa y DNI/RUC. La demostración incluida usa `V7A-456` y `72458912`. El botón de placa demo completa ambos datos. La opción «Recordar sesión» usa almacenamiento persistente solo cuando está marcada; en caso contrario, la sesión dura en la pestaña.

## Flujo de la presentación

1. Explicar el problema del taller y mostrar los puertos, servicios y adaptadores de un caso de uso.
2. Consultar la placa demo como cliente y mostrar el estado y el historial.
3. Agendar una atención de un vehículo nuevo con documento real de prueba y fecha futura.
4. Ingresar como administrador, abrir Agenda de citas y confirmar fecha y hora.
5. Pulsar «Recibir y abrir orden». La cita queda ATENDIDA y vinculada a una única OT.
6. Asignar un mecánico, cargar mano de obra y consumir un repuesto.
7. Abrir «Movimientos» en almacén y mostrar el descuento, saldo, responsable y referencia a la orden.
8. Finalizar la orden, entregar el vehículo e imprimir su resumen o guardarlo como PDF desde el navegador.
9. Volver al portal con la placa y el documento de ese cliente para mostrar la entrega en el historial.
10. Mostrar las pruebas y demostrar que una operación sin sesión o con un rol incorrecto se rechaza.

Para dos integrantes, uno puede explicar recepción/citas y frontend; el otro, órdenes/inventario y persistencia. Ambos deben poder seguir un caso de uso de extremo a extremo.

## Reglas verificadas

- Códigos únicos basados en identificadores persistentes: no se reinician con la JVM.
- Kilometraje no negativo y nunca inferior al registrado, incluso en edición general.
- Una OT activa por vehículo; citas pendientes o confirmadas no duplicadas.
- Confirmación de citas con fecha y hora válidas; conversión a OT idempotente.
- Stock suficiente y descuento, auditoría y orden dentro de una única transacción.
- Servicios y repuestos requieren un técnico asignado; un intento rechazado conserva el estado, los cargos y el inventario.
- Entrega únicamente después de finalizar; órdenes finalizadas no admiten cargos adicionales.
- «Trabajos en curso» suma órdenes activas; el histórico entregado se muestra separado.
- Datos del usuario escapados en el HTML dinámico; impresión creada con nodos de texto.

Los repuestos existentes reciben un movimiento explícito de saldo de apertura al activar la auditoría. No se reconstruyen movimientos históricos que no fueron registrados.

## Pruebas

```powershell
mvn test
```

Con Node.js instalado, las pruebas de frontend se ejecutan con `node --test src/test/js/frontend.test.cjs`. Verifican escape de texto, almacenamiento de sesión, KPI, acciones por rol, filtros combinados y etiquetas legibles en la ficha y el historial. `js/etiquetas.js` comparte los nombres de estados y especialidades entre el portal, el taller y la orden imprimible.

La suite Java incluye negocio, autenticación, permisos, privacidad, odómetro, combustible, citas, idempotencia, rollback de inventario, consumo concurrente y dependencia de capas.

La colección `postman/collections/autofix-flujo-final.postman_collection.json` prueba HTTP real y crea datos. Ejecútala sobre una base aislada, no sobre los datos del taller:

```powershell
java -jar target/autofixpro-0.0.1-SNAPSHOT.jar --server.port=8081 --spring.datasource.url=jdbc:h2:file:./target/demo-validacion
```

En otra terminal:

```powershell
postman collection run postman/collections/autofix-flujo-final.postman_collection.json --env-var baseUrl=http://localhost:8081 --no-report-events
```

La colección recorre solicitud, confirmación, recepción, técnico, servicio, consumo, movimiento, finalización, entrega y consulta del cliente. Reiniciar la misma base aislada permite repetirla y comprobar la continuidad de las referencias.

## Verificación de esta entrega

Verificada localmente con H2: 21 pruebas Java y 8 pruebas de frontend aprobadas. El recorrido HTTP ampliado de 25 solicitudes y 43 aserciones se ejecutó satisfactoriamente en una base aislada, incluyendo el rechazo de servicios y repuestos sin técnico y la conservación del estado, los cargos y el stock. La continuidad de las referencias tras reiniciar la aplicación se comprobó en la revisión anterior del flujo. Se revisaron el tablero, la agenda, la solicitud de citas, los permisos de mecánico, el libro de movimientos, el portal móvil de 390 px y la orden imprimible. Las etiquetas de estados y especialidades se comprobaron nuevamente en el portal, la ficha, el historial y la impresión después de esta corrección.

Los datos originales del taller se conservaron y las cantidades de stock se compararon con la copia anterior. La cuenta y los datos creados por las pruebas HTTP pertenecen a una base aislada fuera de `data/`.
