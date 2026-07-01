# Tienda — Arquitectura de Microservicios

Proyecto Semestral de Arquitectura de Microservicios — DSY1103 Desarrollo FullStack 1.

## Contexto / Dominio del proyecto

Sistema de e-commerce ("Tienda") compuesto por 10 microservicios independientes,
comunicados entre sí mediante REST (WebClient), y expuestos a través de un
API Gateway (Spring Cloud Gateway) como punto de entrada único.

## Integrantes

- Nombre Apellido 1
- Nombre Apellido 2
- Nombre Apellido 3

> ⚠️ Reemplaza esta lista con los nombres reales del equipo antes de entregar.

## Microservicios implementados

| # | Microservicio | Puerto | Responsabilidad |
|---|---|---|---|
| 1 | usuario-service | 8081 | Registro y gestión de usuarios |
| 2 | producto-service | 8082 | Catálogo de productos y stock |
| 3 | carritoo-service | 8083 | Carrito de compras |
| 4 | pagos-service | 8084 | Registro y validación de pagos |
| 5 | pedido-service | 8085 | Creación y gestión de pedidos |
| 6 | inventario-service | 8086 | Movimientos de stock (entradas/salidas) |
| 7 | envio-service | 8087 | Generación y tracking de envíos |
| 8 | notificacion-service | 8088 | Notificaciones a usuarios (email/SMS/push) |
| 9 | resena-service | 8089 | Reseñas y calificaciones de productos |
| 10 | cupon-service | 8090 | Cupones de descuento |

**API Gateway**: puerto **9090** — punto de entrada único a todos los servicios.

## Rutas principales del Gateway

| Ruta | Redirige a |
|---|---|
| `/usuarios/**` | usuario-service (8081) |
| `/productos/**` | producto-service (8082) |
| `/carritos/**` | carritoo-service (8083) |
| `/pagos/**` | pagos-service (8084) |
| `/pedidos/**` | pedido-service (8085) |
| `/movimientos/**` | inventario-service (8086) |
| `/envios/**` | envio-service (8087) |
| `/notificaciones/**` | notificacion-service (8088) |
| `/resenas/**` | resena-service (8089) |
| `/cupones/**` | cupon-service (8090) |

## Documentación Swagger (por servicio)

Cada microservicio expone su documentación en:
`http://localhost:<puerto>/swagger-ui/index.html`

Ejemplo: `http://localhost:8081/swagger-ui/index.html` para usuario-service.

## Comunicación entre microservicios (reglas de negocio)

- **carritoo-service → producto-service**: valida que la cantidad solicitada no supere el stock disponible antes de agregar al carrito.
- **pedido-service → usuario-service**: valida que el usuario exista antes de crear el pedido.
- **pagos-service → pedido-service**: valida que el monto del pago coincida con el total del pedido.
- **envio-service → pagos-service**: solo genera el envío si el pedido tiene un pago con estado `APROBADO`.
- **inventario-service → producto-service**: valida que el producto exista antes de registrar un movimiento, y no permite salidas de stock sin inventario suficiente.

## Instrucciones de ejecución local

### Requisitos
- Java 21
- MySQL corriendo en `localhost:3306` (usuario `root`, contraseña vacía o `root` según el servicio — revisar cada `application.properties`)
- Maven (o usar el wrapper `./mvnw` incluido en cada carpeta)

### Pasos
1. Asegúrate de que MySQL esté corriendo. Las bases de datos se crean automáticamente (`createDatabaseIfNotExist=true`).
2. Levanta cada microservicio en una terminal distinta, en este orden sugerido (no es estrictamente necesario, pero evita errores de conexión al probar comunicación entre servicios):

```bash
cd usuario-service && ./mvnw spring-boot:run
cd producto-service && ./mvnw spring-boot:run
cd carritoo-service && ./mvnw spring-boot:run
cd pagos-service && ./mvnw spring-boot:run
cd pedido-service && ./mvnw spring-boot:run
cd inventario-service && ./mvnw spring-boot:run
cd envio-service && ./mvnw spring-boot:run
cd notificacion-service && ./mvnw spring-boot:run
cd resena-service && ./mvnw spring-boot:run
cd cupon-service && ./mvnw spring-boot:run
cd gateway && ./mvnw spring-boot:run
```

3. Verifica que el Gateway (puerto 9090) enrute correctamente probando, por ejemplo:
   `GET http://localhost:9090/usuarios`

### Ejecutar los tests unitarios
Dentro de cada carpeta de servicio:
```bash
./mvnw test
```

## Estructura de cada microservicio (patrón CSR)

```
src/main/java/com/tienda/<servicio>/
 ├── controller/    → maneja las peticiones REST
 ├── service/       → lógica de negocio
 ├── repository/    → acceso a datos (JpaRepository)
 ├── model/         → entidades JPA
 ├── exception/     → GlobalExceptionHandler + ErrorResponse
 └── config/        → OpenApiConfig (Swagger)
```

## Pendiente antes de la entrega final

- [ ] Reemplazar los nombres del equipo en este README
- [ ] Verificar usuario/contraseña de MySQL en cada `application.properties`
- [ ] Compilar y correr los 10 servicios juntos, revisar que no haya errores
- [ ] Ejecutar todos los tests y confirmar que pasan (`./mvnw test` en cada servicio)
- [ ] Desplegar en un entorno remoto (Railway, Render u otro) si la pauta lo exige
- [ ] Subir a un repositorio de GitHub público, con commits técnicos y distribuidos entre los integrantes
- [ ] Dar acceso al docente y a los miembros del equipo en el repositorio
