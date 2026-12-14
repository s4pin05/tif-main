# Sistema de Ventas - API RESTful con Spring Boot y JWT

Aplicación web backend completa construida con **Spring Boot**, **Spring Data JPA**, **Hibernate**, **MySQL**, **Spring Security** y **JWT**, organizada con la misma estructura de capas y convenciones del proyecto **COMBINADO** (`controller`, `dto`, `model`, `repository`, `service`, `security/config`, `utils` y `exception`).

El dominio se mantiene intacto respecto del esquema de compra y venta de **TIF**: CRUD completo de **Vendedor**, **Comprador**, **Producto** y **VentaDetalles**, con las cuatro reglas solicitadas:

1. Una regla de negocio en un **RequestDTO**.
2. Una regla de negocio en un **ResponseDTO**.
3. Una regla de dominio en una **entidad del modelo**.
4. Una única regla de negocio en la capa **Service**.

Además se incorpora el módulo de seguridad **RBAC + JWT** de COMBINADO:

- Entidades `UserSec`, `Role` y `Permission`.
- Login público en `POST /auth/login`.
- Tokens firmados con `HMAC256`, emisor `UNIVERSIDAD-SEC`, vencimiento a los 30 minutos.
- Autorización por roles con `@PreAuthorize` en cada endpoint.

---

## Índice

1. [Descripción general](#descripción-general)
2. [Tecnologías utilizadas](#tecnologías-utilizadas)
3. [Estructura del proyecto](#estructura-del-proyecto)
4. [Seguridad JWT y RBAC](#seguridad-jwt-y-rbac)
5. [Modelo de datos](#modelo-de-datos)
6. [Las cuatro reglas implementadas](#las-cuatro-reglas-implementadas)
7. [Paso a paso de construcción](#paso-a-paso-de-construcción)
8. [Configuración de MySQL](#configuración-de-mysql)
9. [Ejecución de la aplicación](#ejecución-de-la-aplicación)
10. [Endpoints de la API](#endpoints-de-la-api)
11. [Colección Bruno](#colección-bruno)
12. [Pruebas automatizadas](#pruebas-automatizadas)
13. [Manejo de errores](#manejo-de-errores)
14. [Decisiones de diseño](#decisiones-de-diseño)

---

## Descripción general

El sistema administra el circuito comercial básico de una empresa de ventas:

- **Vendedores**: alta, modificación, baja y consulta de vendedores, con legajo único y porcentaje de comisión.
- **Compradores**: alta, modificación, baja y consulta de clientes, con DNI único y categoría comercial (`MINORISTA` / `MAYORISTA`).
- **Productos**: catálogo con código único, categoría, precio unitario, stock y estado.
- **VentaDetalles**: registración de cada operación de venta. Vincula un comprador, un vendedor y un producto, guarda la cantidad, el precio histórico, el descuento, el medio de pago, las cuotas y el estado del ciclo de vida (`PENDIENTE`, `PAGADA`, `ENTREGADA`, `CANCELADA`).

La API devuelve **JSON** en todas sus respuestas y utiliza códigos HTTP coherentes (`201 Created`, `200 OK`, `204 No Content`, `400 Bad Request`, `401 Unauthorized`, `403 Forbidden`, `404 Not Found`, `409 Conflict`, `500 Internal Server Error`).

---

## Tecnologías utilizadas

| Componente | Tecnología |
|---|---|
| Lenguaje | Java 21 |
| Framework | Spring Boot 4.2.0 |
| Seguridad | Spring Security 7 + JWT (`com.auth0:java-jwt:4.4.0`) |
| Persistencia | Spring Data JPA + Hibernate ORM |
| Base de datos | MySQL 8 |
| Validación | Jakarta Bean Validation (`spring-boot-starter-validation`) |
| Productividad | Project Lombok |
| Build | Apache Maven + Maven Wrapper (`mvnw` / `mvnw.cmd`) |
| Testing | JUnit 5, Mockito, Spring Boot Test |
| Cliente HTTP | Bruno (carpeta `bruno/`) |

---

## Estructura del proyecto

```text
tif/
├── pom.xml
├── mvnw
├── mvnw.cmd
├── README.md
├── bruno/
│   ├── bruno.json
│   ├── collection.bru
│   ├── environments/
│   │   └── Local.bru
│   ├── 01-Autenticacion (Login)/
│   ├── 02-Vendedores/
│   ├── 03-Compradores/
│   ├── 04-Productos/
│   ├── 05-Ventas/
│   ├── 06-Pruebas_Reglas/
│   └── 07-Pruebas_Seguridad/
└── src/
    ├── main/
    │   ├── java/ar/edu/centro8/ps/tif/
    │   │   ├── TifApplication.java          <-- initData de seguridad y dominio
    │   │   ├── controller/
    │   │   │   ├── AuthenticationController.java
    │   │   │   ├── UserController.java
    │   │   │   ├── RoleController.java
    │   │   │   ├── PermissionController.java
    │   │   │   ├── VendedorController.java
    │   │   │   ├── CompradorController.java
    │   │   │   ├── ProductoController.java
    │   │   │   └── VentaDetalleController.java
    │   │   ├── dto/
    │   │   │   ├── AuthLoginRequestDTO.java
    │   │   │   ├── AuthResponseDTO.java
    │   │   │   ├── request/
    │   │   │   │   ├── VendedorRequestDTO.java
    │   │   │   │   ├── CompradorRequestDTO.java
    │   │   │   │   ├── ProductoRequestDTO.java
    │   │   │   │   ├── VentaDetalleRequestDTO.java   <-- Regla de negocio RequestDTO
    │   │   │   │   └── CancelarVentaRequestDTO.java
    │   │   │   └── response/
    │   │   │       ├── VendedorResponseDTO.java
    │   │   │       ├── CompradorResponseDTO.java
    │   │   │       ├── ProductoResponseDTO.java
    │   │   │       ├── VentaDetalleResponseDTO.java  <-- Regla de negocio ResponseDTO
    │   │   │       └── ErrorResponseDTO.java
    │   │   ├── exception/
    │   │   │   ├── ResourceNotFoundException.java
    │   │   │   ├── BusinessException.java
    │   │   │   ├── DomainException.java
    │   │   │   └── GlobalExceptionHandler.java
    │   │   ├── model/
    │   │   │   ├── UserSec.java
    │   │   │   ├── Role.java
    │   │   │   ├── Permission.java
    │   │   │   ├── Vendedor.java
    │   │   │   ├── Comprador.java
    │   │   │   ├── Producto.java
    │   │   │   ├── VentaDetalles.java                <-- Regla de dominio
    │   │   │   └── enums/
    │   │   │       ├── EstadoVenta.java
    │   │   │       ├── MedioPago.java
    │   │   │       └── CategoriaComprador.java
    │   │   ├── repository/
    │   │   │   ├── IUserRepository.java
    │   │   │   ├── IRoleRepository.java
    │   │   │   ├── IPermissionRepository.java
    │   │   │   ├── IVendedorRepository.java
    │   │   │   ├── ICompradorRepository.java
    │   │   │   ├── IProductoRepository.java
    │   │   │   └── IVentaDetalleRepository.java
    │   │   ├── security/
    │   │   │   └── config/
    │   │   │       ├── SecurityConfig.java
    │   │   │       └── filter/
    │   │   │           └── JwtTokenValidator.java
    │   │   ├── service/
    │   │   │   ├── IUserService.java
    │   │   │   ├── UserService.java
    │   │   │   ├── IRoleService.java
    │   │   │   ├── RoleService.java
    │   │   │   ├── IPermissionService.java
    │   │   │   ├── PermissionService.java
    │   │   │   ├── UserDetailsServiceImp.java
    │   │   │   ├── IVendedorService.java
    │   │   │   ├── VendedorService.java
    │   │   │   ├── ICompradorService.java
    │   │   │   ├── CompradorService.java
    │   │   │   ├── IProductoService.java
    │   │   │   ├── ProductoService.java
    │   │   │   ├── IVentaDetalleService.java
    │   │   │   └── VentaDetalleService.java          <-- Única regla de negocio Service
    │   │   └── utils/
    │   │       └── JwtUtils.java
    │   └── resources/
    │       └── application.properties
    └── test/
        └── java/ar/edu/centro8/ps/tif/
            ├── TifApplicationTests.java
            └── ReglasNegocioYDominioTest.java
```

### Convenciones heredadas de COMBINADO

| Capa | Convención |
|---|---|
| **Repository** | Interfaces con prefijo `I`: `IVendedorRepository`, `ICursoRepository`, etc. |
| **Service** | Interfaz `IXService` + implementación `XService` en el mismo paquete `service` (sin subpaquete `impl`). |
| **Controller** | Un controlador por recurso, con `@RestController`, `@RequestMapping`, `@CrossOrigin` y `@PreAuthorize`. |
| **Seguridad** | `security/config/SecurityConfig` y `security/config/filter/JwtTokenValidator`; utilidades en `utils/JwtUtils`. |
| **Precarga** | Bean `initData` dentro de la clase principal `TifApplication`. |
| **DTO de autenticación** | Records `AuthLoginRequestDTO` y `AuthResponseDTO` en el paquete `dto`. |
| **DTO de dominio** | Se conserva la separación `dto/request` y `dto/response` propia de TIF. |

### Responsabilidad de cada capa

| Capa | Responsabilidad |
|---|---|
| **Controller** | Expone los endpoints REST, valida los RequestDTO con `@Valid`, delega en Service, aplica `@PreAuthorize` y define los códigos HTTP. |
| **Service** | Contiene la lógica de aplicación, transacciones, búsquedas, verificación de duplicados y la única regla de negocio de stock. |
| **Repository** | Interfaces de Spring Data JPA con query methods derivados y consultas JPQL. |
| **Model** | Entidades JPA. `VentaDetalles` encapsula la regla de dominio de su ciclo de vida; `UserSec`, `Role` y `Permission` modelan el RBAC. |
| **DTO** | Objetos de transferencia desacoplados de la base de datos. Los DTO de venta contienen las reglas de negocio de entrada y salida. |
| **Security** | Configuración stateless, filtro JWT, autenticación por usuario/contraseña y autorización por roles. |

---

## Seguridad JWT y RBAC

### Modelo de seguridad

```text
  ┌───────────────┐                  ┌───────────────┐
  │   UserSec     │◄───(N)────(M)───►│     Role      │
  └───────────────┘                  └───────────────┘
                                             │
                                           (N)
                                             │
                                           (M)
                                             ▼
                                     ┌───────────────┐
                                     │  Permission   │
                                     └───────────────┘
```

El módulo de seguridad se mantiene **desacoplado** del dominio comercial: no existen claves foráneas entre `users` y las tablas `vendedores`, `compradores`, `productos` o `ventas_detalles`. La relación entre el usuario autenticado y su perfil comercial es lógica, a través del `username` y del `email` del dominio.

### Roles y permisos precargados

| Rol | Permisos |
|---|---|
| `ADMINISTRADOR` | `READ`, `CREATE`, `UPDATE`, `DELETE` |
| `VENDEDOR` | `READ`, `CREATE`, `UPDATE` |
| `COMPRADOR` | `READ` |

### Usuarios precargados (`initData`)

| Usuario | Contraseña | Rol |
|---|:---:|---|
| `admin` | `1234` | `ADMINISTRADOR` |
| `vendedor.lucia` | `1234` | `VENDEDOR` |
| `comprador.sofia` | `1234` | `COMPRADOR` |

Las contraseñas se almacenan cifradas con **BCrypt**.

### Login

```http
POST /auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "1234"
}
```

Respuesta:

```json
{
  "username": "admin",
  "message": "login ok",
  "jwt": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "status": true
}
```

El token debe enviarse en el header `Authorization: Bearer <jwt>` en todas las peticiones protegidas.

### Configuración JWT (`application.properties`)

```properties
security.jwt.private.key=${PRIVATE_KEY:}
security.jwt.user.generator=${USER_GENERATOR:UNIVERSIDAD-SEC}
```

El `JwtUtils` genera un token `HMAC256` con:

- `sub`: nombre de usuario.
- `authorities`: roles (`ROLE_ADMINISTRADOR`, `ROLE_VENDEDOR`, `ROLE_COMPRADOR`) y permisos (`READ`, `CREATE`, etc.).
- `iat`, `exp`, `nbf`, `jti`.
- Vencimiento: **30 minutos**.

---

## Modelo de datos

### Diagrama entidad-relación del dominio

```mermaid
erDiagram
    VENDEDOR ||--o{ VENTA_DETALLE : realiza
    COMPRADOR ||--o{ VENTA_DETALLE : compra
    PRODUCTO ||--o{ VENTA_DETALLE : integra

    VENDEDOR {
        bigint id PK
        varchar nombre
        varchar apellido
        varchar dni UK
        varchar legajo UK
        varchar email
        varchar telefono
        double comision_porcentaje
        boolean activo
    }

    COMPRADOR {
        bigint id PK
        varchar nombre
        varchar apellido
        varchar dni UK
        varchar email
        varchar telefono
        varchar direccion
        varchar categoria
        date fecha_alta
    }

    PRODUCTO {
        bigint id PK
        varchar codigo UK
        varchar nombre
        varchar descripcion
        varchar categoria
        double precio_unitario
        int stock
        boolean activo
    }

    VENTA_DETALLE {
        bigint id PK
        bigint comprador_id FK
        bigint vendedor_id FK
        bigint producto_id FK
        int cantidad
        double precio_unitario
        double descuento_porcentaje
        varchar medio_pago
        int cuotas
        varchar estado
        datetime fecha_venta
        varchar motivo_cancelacion
        varchar observaciones
    }
```

### Entidades y validaciones principales

- **Vendedor**: `dni` y `legajo` únicos; `comisionPorcentaje` entre 0 y 30; `activo` por defecto `true`.
- **Comprador**: `dni` único; `categoria` `MINORISTA` o `MAYORISTA`; `fechaAlta` no futura; si no se envía, se asigna la fecha actual.
- **Producto**: `codigo` único; `precioUnitario > 0`; `stock >= 0`; `activo` por defecto `true`.
- **VentaDetalles**: `cantidad` entre 1 y 100; `descuentoPorcentaje` entre 0 y 30; `cuotas` entre 1 y 24 (con la restricción adicional del RequestDTO); `precioUnitario` se toma del producto al momento de la venta.

### Datos de demostración (`initData`)

Al iniciar con la base vacía se precargan:

- 4 vendedores (`VEN-001` a `VEN-004`).
- 4 compradores (3 con ventas y 1 libre para probar el DELETE).
- 6 productos (`PROD-001` a `PROD-006`; `PROD-006` queda libre para probar el DELETE).
- 5 ventas en estados `PAGADA`, `ENTREGADA`, `PENDIENTE` (dos) y `CANCELADA`.

La precarga del dominio sólo se ejecuta si la tabla `vendedores` está vacía. La precarga de seguridad es idempotente: busca cada permiso, rol y usuario antes de crearlo.

---

## Las cuatro reglas implementadas

### 1. Regla de negocio en el RequestDTO

**Ubicación:** `src/main/java/ar/edu/centro8/ps/tif/dto/request/VentaDetalleRequestDTO.java`

**Regla:** coherencia entre el medio de pago y el plan de cuotas.

- `TARJETA_CREDITO`: admite entre **1 y 12 cuotas**.
- `EFECTIVO`, `TRANSFERENCIA` y `TARJETA_DEBITO`: sólo admiten **1 cuota**.

Se implementa con `@AssertTrue` de Jakarta Validation, por lo que se ejecuta en la capa de entrada, antes de llegar al Service.

```java
@AssertTrue(message = "Regla de Negocio en RequestDTO: la tarjeta de crédito admite entre 1 y 12 cuotas; el efectivo, la transferencia y la tarjeta de débito solo admiten 1 cuota.")
public boolean isCondicionPagoValida() {
    if (medioPago == null || cuotas == null) {
        return true; // La obligatoriedad la controlan @NotNull
    }
    if (medioPago == MedioPago.TARJETA_CREDITO) {
        return cuotas >= 1 && cuotas <= 12;
    }
    return cuotas == 1;
}
```

**Respuesta ante infracción:** `HTTP 400 Bad Request` con el detalle en `details`.

---

### 2. Regla de negocio en el ResponseDTO

**Ubicación:** `src/main/java/ar/edu/centro8/ps/tif/dto/response/VentaDetalleResponseDTO.java`

**Regla:** liquidación económica automática de la venta al construir la respuesta:

1. `subtotalBruto = precioUnitario × cantidad`.
2. `descuentoImporte = subtotalBruto × descuentoPorcentaje / 100`.
3. `subtotalNeto = subtotalBruto − descuentoImporte`.
4. `iva = subtotalNeto × 21%`.
5. `total = subtotalNeto + iva`.
6. `comisionVendedor = subtotalNeto × comisionPorcentaje del vendedor / 100`.
7. `importeCuota = total / cuotas`.
8. `categoriaVenta`: `VENTA MAYOR` (total ≥ 500.000), `VENTA MEDIA` (total ≥ 100.000) o `VENTA MENOR`.
9. `alertaComercial`: si el descuento supera el **20%**, se genera una alerta que exige autorización gerencial.

```java
double subtotalBruto = redondear(precio * cantidad);
double descuentoImporte = redondear(subtotalBruto * descuentoPct / 100.0);
double subtotalNeto = redondear(subtotalBruto - descuentoImporte);
double iva = redondear(subtotalNeto * 0.21);
double total = redondear(subtotalNeto + iva);
double comision = redondear(subtotalNeto * comisionPct / 100.0);
double importeCuota = redondear(total / cuotas);

String categoria = total >= 500000.0 ? "VENTA MAYOR"
        : total >= 100000.0 ? "VENTA MEDIA" : "VENTA MENOR";

String alerta = descuentoPct > 20.0
        ? "Alerta comercial: el descuento del " + descuentoPct + "% supera el límite recomendado del 20%. Requiere autorización gerencial."
        : "Operación dentro de los parámetros comerciales permitidos.";
```

**Ejemplo verificable** (`Regla 2` de Bruno): producto de `$280.000`, cantidad `2`, descuento `5%`, vendedor con comisión `5%`, 6 cuotas:

| Concepto | Importe |
|---|---|
| Subtotal bruto | `$560.000,00` |
| Descuento (5%) | `$28.000,00` |
| Subtotal neto | `$532.000,00` |
| IVA (21%) | `$111.720,00` |
| **Total** | **`$643.720,00`** |
| Comisión vendedor (5%) | `$26.600,00` |
| Importe por cuota | `$107.286,67` |
| Categoría | `VENTA MAYOR` |

---

### 3. Regla de dominio en la entidad del modelo

**Ubicación:** `src/main/java/ar/edu/centro8/ps/tif/model/VentaDetalles.java`

**Regla:** la entidad protege su ciclo de vida. Una venta sólo puede cancelarse si está `PENDIENTE` o `PAGADA`. No puede cancelarse si ya fue `ENTREGADA` ni si ya estaba `CANCELADA`. Además, el motivo es obligatorio. La entidad también controla las transiciones de pago y entrega.

```java
public void cancelar(String motivo) {
    if (this.estado == EstadoVenta.CANCELADA) {
        throw new DomainException("Regla de Dominio: La venta ya se encuentra en estado CANCELADA.");
    }
    if (this.estado == EstadoVenta.ENTREGADA) {
        throw new DomainException("Regla de Dominio: No es posible cancelar una venta que ya fue ENTREGADA.");
    }
    if (motivo == null || motivo.trim().isEmpty()) {
        throw new DomainException("Regla de Dominio: Debe proporcionarse obligatoriamente un motivo para cancelar la venta.");
    }
    this.estado = EstadoVenta.CANCELADA;
    this.motivoCancelacion = motivo.trim();
}
```

Métodos complementarios de la misma entidad:

- `marcarPagada()`: no permite pagar una venta cancelada, ya pagada o ya entregada.
- `marcarEntregada()`: exige que la venta esté `PAGADA` antes de entregarse.

**Respuesta ante infracción:** `HTTP 400 Bad Request` con el mensaje de `DomainException`.

---

### 4. Única regla de negocio en la capa Service

**Ubicación:** `src/main/java/ar/edu/centro8/ps/tif/service/VentaDetalleService.java`

**Regla:** control de stock disponible al crear o actualizar una venta. El stock disponible se calcula como:

```text
stock disponible = stock total del producto − unidades comprometidas en ventas NO canceladas
```

Si la cantidad solicitada supera el disponible, se lanza `BusinessException` y se responde `HTTP 409 Conflict`. En las actualizaciones se excluye la propia venta del cálculo para no descontarla dos veces. Esta es la **única** regla de negocio de la capa Service; el resto de los servicios sólo realizan operaciones CRUD y verificaciones de existencia/duplicados.

```java
private void validarStockDisponible(Producto producto, Integer cantidadSolicitada, Long ventaIdExcluir) {
    Long comprometido = (ventaIdExcluir == null)
            ? ventaDetalleRepository.sumarCantidadComprometida(producto.getId(), EstadoVenta.CANCELADA)
            : ventaDetalleRepository.sumarCantidadComprometidaExcluyendo(
                    producto.getId(), EstadoVenta.CANCELADA, ventaIdExcluir);

    int unidadesComprometidas = comprometido != null ? comprometido.intValue() : 0;
    int stockDisponible = producto.getStock() - unidadesComprometidas;

    if (cantidadSolicitada > stockDisponible) {
        throw new BusinessException(
                "Regla de Negocio (Service): stock insuficiente para el producto " + producto.getCodigo() +
                ". Solicitado: " + cantidadSolicitada + " unidad(es), disponible: " + stockDisponible + " ...");
    }
}
```

La consulta JPQL que suma las unidades comprometidas está en `IVentaDetalleRepository`:

```java
@Query("SELECT COALESCE(SUM(v.cantidad), 0) FROM VentaDetalles v " +
       "WHERE v.producto.id = :productoId AND v.estado <> :estadoCancelada")
Long sumarCantidadComprometida(Long productoId, EstadoVenta estadoCancelada);
```

**Respuesta ante infracción:** `HTTP 409 Conflict` con el detalle de stock total, comprometido y disponible.

---

## Paso a paso de construcción

1. **Análisis del esqueleto inicial**
   - Se revisó el `pom.xml` generado por Spring Initializr (Spring Boot 4.2.0, Java 21).
   - Se verificó la estructura base: `TifApplication`, `application.properties` y el test de contexto.
   - Se comprobó la compilación inicial con `.\mvnw.cmd clean compile`.

2. **Incorporación de dependencias**
   - Se agregó `spring-boot-starter-security` para autenticación y autorización.
   - Se agregó `com.auth0:java-jwt:4.4.0` para la emisión y validación de tokens.
   - Se conservaron `spring-boot-starter-data-jpa`, `spring-boot-starter-webmvc`, `spring-boot-starter-validation`, MySQL, Lombok y los starters de test.
   - Se mantuvo Maven Wrapper para no depender de una instalación global de Maven.

3. **Configuración de MySQL y JWT**
   - Base de datos: `ventas_db`, con `createDatabaseIfNotExist=true`.
   - Usuario y contraseña parametrizables mediante `DB_USERNAME` y `DB_PASSWORD` (por defecto `root` / `1234`).
   - Clave privada y emisor JWT parametrizables mediante `PRIVATE_KEY` y `USER_GENERATOR`.

4. **Definición de enums del dominio**
   - `EstadoVenta`: `PENDIENTE`, `PAGADA`, `ENTREGADA`, `CANCELADA`.
   - `MedioPago`: `EFECTIVO`, `TRANSFERENCIA`, `TARJETA_DEBITO`, `TARJETA_CREDITO`.
   - `CategoriaComprador`: `MINORISTA`, `MAYORISTA`.

5. **Implementación de entidades JPA del dominio**
   - `Vendedor`, `Comprador`, `Producto` y `VentaDetalles`.
   - Restricciones de unicidad (`dni`, `legajo`, `codigo`), nulabilidad y longitudes.
   - Relaciones `@ManyToOne` desde `VentaDetalles` hacia comprador, vendedor y producto.
   - `@PrePersist` para valores por defecto.

6. **Incorporación de la regla de dominio**
   - Se implementaron en `VentaDetalles` los métodos `cancelar`, `marcarPagada` y `marcarEntregada`.
   - Las transiciones inválidas lanzan `DomainException`.

7. **Creación de la capa DTO del dominio**
   - RequestDTO para cada entidad, con validaciones de formato, longitud y rangos.
   - `VentaDetalleRequestDTO` incluye la regla `@AssertTrue` de medio de pago y cuotas.
   - ResponseDTO con mapeo estático `fromEntity(...)`.
   - `VentaDetalleResponseDTO` incluye la liquidación económica, la categoría y la alerta comercial.
   - `ErrorResponseDTO` normaliza las respuestas de error.

8. **Implementación del módulo de seguridad**
   - Entidades `UserSec`, `Role` y `Permission` con relaciones `@ManyToMany`.
   - Repositorios `IUserRepository`, `IRoleRepository` e `IPermissionRepository`.
   - Servicios `UserService`, `RoleService`, `PermissionService` y `UserDetailsServiceImp`.
   - `JwtUtils` para crear y validar tokens.
   - `JwtTokenValidator` para cargar la autenticación desde el header `Authorization`.
   - `SecurityConfig` con política stateless, login público y respuestas JSON para 401/403.
   - `AuthenticationController` con `POST /auth/login`.

9. **Implementación de repositorios del dominio**
   - Interfaces con prefijo `I` que extienden `JpaRepository`.
   - Query methods: `existsByDni`, `existsByLegajo`, `existsByCodigo`, `findByCategoria`, `findByEstado`, etc.
   - Consultas JPQL para sumar unidades comprometidas por producto, con y sin exclusión de una venta.

10. **Desarrollo de servicios CRUD**
    - Interfaces `IVendedorService`, `ICompradorService`, `IProductoService` e `IVentaDetalleService`.
    - Implementaciones `VendedorService`, `CompradorService`, `ProductoService` y `VentaDetalleService`.
    - Verificación de duplicados y existencia de recursos.
    - Mapeo entidad → ResponseDTO dentro de la transacción.

11. **Incorporación de la única regla de negocio en Service**
    - `VentaDetalleService.validarStockDisponible(...)`.
    - Se invoca en `crear(...)` y `actualizar(...)`.

12. **Construcción de la capa Controller**
    - Un controlador REST por entidad, con `@RestController`, `@RequestMapping` y `@CrossOrigin`.
    - CRUD completo y endpoints adicionales de búsqueda.
    - Acciones de venta: `pagar`, `entregar`, `cancelar`.
    - `@PreAuthorize` por rol en cada operación.
    - Uso de `@Valid` en todos los cuerpos de solicitud.

13. **Manejo global de excepciones**
    - `ResourceNotFoundException` → `404`.
    - `BusinessException` → `409`.
    - `DomainException` → `400`.
    - Errores de validación → `400`.
    - `AccessDeniedException` → `403`.
    - `AuthenticationException` → `401`.
    - JSON inválido, enums inválidos y errores de integridad → respuestas controladas.

14. **Precarga de datos**
    - `initData` en `TifApplication` implementa `CommandLineRunner`.
    - Inserta permisos, roles y usuarios de forma idempotente.
    - Inserta vendedores, compradores, productos y ventas sólo si la base está vacía.

15. **Pruebas automatizadas**
    - `ReglasNegocioYDominioTest`: 12 pruebas unitarias que cubren las cuatro reglas.
    - `TifApplicationTests`: prueba de carga del contexto completo con MySQL.

16. **Colección Bruno**
    - Peticiones organizadas en siete carpetas, incluyendo autenticación y pruebas de seguridad.
    - Login con `vars:post-response` para guardar `token_admin`, `token_vendedor` y `token_comprador`.
    - Todas las peticiones protegidas envían `Authorization: Bearer {{token_admin}}`.

17. **Verificación funcional**
    - Ejecución de la aplicación con `.\mvnw.cmd spring-boot:run`.
    - Verificación de login, endpoints CRUD y reglas.
    - Comprobación de respuestas `400`, `401`, `403`, `404` y `409`.

---

## Configuración de la base de datos

El backend funciona con **MySQL/MariaDB o PostgreSQL**. El driver se elige
automáticamente a partir de la URL JDBC.

Valores por defecto (pensados para desarrollo local, en `application.properties`):

```properties
spring.jpa.hibernate.ddl-auto=update
spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/ventas_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC}
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:1234}
```

### Requisitos

- JDK 21 o superior.
- MySQL 8 (o MariaDB) en ejecución en `localhost:3306`, **o** cualquier base
  accesible mediante `DB_URL` (por ejemplo PostgreSQL en Render/Neon).
- Usuario con permisos para crear la base `ventas_db` (o crearla previamente).

### Cambiar credenciales o de motor

Definí variables de entorno antes de arrancar:

```powershell
$env:DB_URL="jdbc:postgresql://HOST:5432/DB?sslmode=require"
$env:DB_USERNAME="usuario"
$env:DB_PASSWORD="clave"
.\mvnw.cmd spring-boot:run
```

En Linux/macOS:

```bash
export DB_URL="jdbc:postgresql://HOST:5432/DB?sslmode=require"
export DB_USERNAME=usuario
export DB_PASSWORD=clave
./mvnw spring-boot:run
```

### Secretos (OAuth y JWT)

Los secretos **no se versionan**. Copiá el archivo de ejemplo y completalo:

```powershell
Copy-Item src/main/resources/application-secret.properties.example src/main/resources/application-secret.properties
```

Ese archivo está en `.gitignore`. También podés usar variables de entorno:
`GH_CLIENT_ID`, `GH_CLIENT_SECRET`, `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET`,
`PRIVATE_KEY`, `FRONTEND_URL` y `COOKIE_SECURE`.

> Si `PRIVATE_KEY` no está definida, la aplicación arranca igual generando una
> clave aleatoria (los JWT dejan de valer al reiniciar). En producción definila.

### Reiniciar la base de datos

`ddl-auto=update` conserva los datos. Para recrear las tablas y volver a ejecutar
la precarga:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--spring.jpa.hibernate.ddl-auto=create"
```

También puede eliminarse manualmente el esquema:

```sql
DROP DATABASE ventas_db;
```

---

## Ejecución de la aplicación

### 1. Compilar y ejecutar pruebas

```powershell
.\mvnw.cmd clean test
```

En Linux/macOS:

```bash
./mvnw clean test
```

### 2. Iniciar el servidor

```powershell
.\mvnw.cmd spring-boot:run
```

La API queda disponible en `http://localhost:8080`. La aplicación arranca sin
configurar OAuth: en ese caso el frontend no muestra los botones de Google/GitHub.

### 3. Login con usuario y contraseña (JWT)

Usuarios precargados (`initData`): `admin`, `vendedor.lucia` y `comprador.sofia`,
todos con contraseña `1234`.

```powershell
curl.exe -s -X POST http://localhost:8080/auth/login `
  -H "Content-Type: application/json" `
  -d '{\"username\":\"admin\",\"password\":\"1234\"}'
```

### 4. Consumir un endpoint protegido

```powershell
curl.exe -s -X GET http://localhost:8080/api/productos `
  -H "Authorization: Bearer <PEGAR_jwt>"
```

### 5. Frontend en desarrollo (Vite)

```powershell
Set-Location src/main/resources/static
npm install
npm run dev
```

Vite queda en `http://localhost:5173` y reenvía `/api`, `/auth`, `/oauth2` y
`/login/oauth2` al backend en `http://localhost:8080` (ver `vite.config.js`).
Para probar OAuth en local, registrá en Google/GitHub el callback
`http://localhost:5173/login/oauth2/code/<google|github>` y mantené los dos
procesos ejecutándose.

---

## Despliegue en Render y Vercel

La aplicación se despliega en dos partes:

- **Render** ejecuta el backend Spring Boot en un contenedor Docker.
- **Vercel** publica el SPA de React y hace de proxy hacia Render.

> Vercel no ejecuta aplicaciones Java/Spring Boot como servidor persistente, por
> eso el backend va en Render.

### 1. Backend en Render

1. Creá el servicio con **New > Blueprint** apuntando a este repositorio (usa
   `render.yaml`) o **New > Web Service** con *Runtime: Docker*.
2. Configurá las variables de entorno (el blueprint las pide):
   - `DB_URL`: URL JDBC de una base **externa** (Render no crea MySQL). Ejemplos:
     - MySQL/MariaDB: `jdbc:mysql://HOST:3306/DB?serverTimezone=UTC&useSSL=true`
     - PostgreSQL: `jdbc:postgresql://HOST:5432/DB?sslmode=require`
   - `DB_USERNAME`, `DB_PASSWORD`
   - `PRIVATE_KEY`: cadena larga y aleatoria.
   - `FRONTEND_URL`: dominio de Vercel, sin barra final (ej. `https://tif.vercel.app`).
   - `COOKIE_SECURE=true`
   - `GH_CLIENT_ID`, `GH_CLIENT_SECRET`, `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` (opcionales).
3. Health check: `/actuator/health`.
4. El plan free se suspende por inactividad: la primera petición puede tardar
   alrededor de 50 segundos.

### 2. Frontend en Vercel

1. Importá el repositorio en Vercel y dejá **Root Directory** en la raíz.
2. El proyecto se configura solo con `vercel.json`:
   - Install: `npm ci --prefix src/main/resources/static`
   - Build: `npm --prefix src/main/resources/static run build`
   - Output: `src/main/resources/static/dist`

   Si Vercel no los toma, cargalos manualmente en *Settings > Build & Development*.
3. **Editá `vercel.json`** y reemplazá `https://tif-lmjq.onrender.com` por la URL
   real de tu servicio de Render (aparece en el dashboard). Volvé a desplegar
   después de cambiarla.
4. En GitHub/Google OAuth, agregá los callbacks:
   - `https://<dominio-vercel>/login/oauth2/code/github`
   - `https://<dominio-vercel>/login/oauth2/code/google`

### 3. Orden recomendado

1. Crear la base externa y cargar `DB_*` en Render.
2. Desplegar el backend y verificar `https://<render>/actuator/health` = `UP`.
3. Actualizar `vercel.json` con la URL de Render y desplegar Vercel.
4. Cargar `FRONTEND_URL` en Render con el dominio final de Vercel y redeploy.
5. Registrar los callbacks OAuth con el dominio de Vercel.

### Problemas típicos

| Síntoma | Causa | Solución |
|---|---|---|
| Render falla al arrancar con `Could not resolve placeholder 'PRIVATE_KEY'` | Falta la variable | Definí `PRIVATE_KEY` |
| `Connection refused` al conectar a MySQL | `DB_URL` sin definir (usa `localhost`) o base no accesible | Definí `DB_URL` con el host externo y probá `Test-NetConnection HOST -Port 3306` |
| Render no conecta a la base | `DB_URL` con `localhost` o host privado | Usá el host público de tu proveedor |
| `redirect_uri_mismatch` | `FRONTEND_URL` no coincide | Cargá el dominio exacto de Vercel, sin `/` final |
| Login OK pero `/api/me` da 401 | El proxy de Vercel apunta a otro backend | Corregí la URL en `vercel.json` y redeploy |
| Vercel falla en `npm ci` | `package-lock.json` desactualizado | `npm install --prefix src/main/resources/static` y commitear el lock |
| La primera petición da 504 y el reintento funciona | Render free estaba dormido (~50 s) | Usá el botón *Reintentar*; para evitarlo, un plan pago o un ping periódico |

---

## Endpoints de la API

Todas las URLs utilizan `http://localhost:8080`. Salvo el login y el inicio de OAuth, los endpoints protegidos requieren el header:

```http
Authorization: Bearer <jwt>
```

### Autenticación (`/auth`)

| Método | Endpoint | Acceso |
|---|---|---|
| `POST` | `/auth/login` | Público |
| `GET` | `/auth/google` | Público; inicia el flujo OAuth de Google |
| `GET` | `/auth/github` | Público; inicia el flujo OAuth de GitHub |

Los endpoints OAuth redirigen a Spring Security (`/oauth2/authorization/{provider}`), que gestiona el callback y la autenticación con el proveedor.

### Usuarios, roles y permisos

| Método | Endpoint | Acceso |
|---|---|---|
| `GET/POST/PUT/DELETE` | `/api/users/**` | Solo `ADMINISTRADOR` |
| `GET/POST/PUT/DELETE` | `/api/roles/**` | Solo `ADMINISTRADOR` |
| `GET/POST/PUT/DELETE` | `/api/permissions/**` | Solo `ADMINISTRADOR` |

### Vendedores (`/api/vendedores`)

| Método | Endpoint | Descripción | Acceso |
|---|---|---|---|
| `POST` | `/api/vendedores` | Crear vendedor | `ADMINISTRADOR` |
| `GET` | `/api/vendedores` | Listar todos | `ADMINISTRADOR`, `VENDEDOR` |
| `GET` | `/api/vendedores/{id}` | Obtener por ID | `ADMINISTRADOR`, `VENDEDOR` |
| `GET` | `/api/vendedores/legajo/{legajo}` | Obtener por legajo | `ADMINISTRADOR`, `VENDEDOR` |
| `GET` | `/api/vendedores/activos` | Listar activos | `ADMINISTRADOR`, `VENDEDOR` |
| `PUT` | `/api/vendedores/{id}` | Actualizar | `ADMINISTRADOR` |
| `DELETE` | `/api/vendedores/{id}` | Eliminar | `ADMINISTRADOR` |

### Compradores (`/api/compradores`)

| Método | Endpoint | Descripción | Acceso |
|---|---|---|---|
| `POST` | `/api/compradores` | Crear comprador | `ADMINISTRADOR` |
| `GET` | `/api/compradores` | Listar todos | `ADMINISTRADOR`, `VENDEDOR` |
| `GET` | `/api/compradores/{id}` | Obtener por ID | `ADMINISTRADOR`, `VENDEDOR` |
| `GET` | `/api/compradores/dni/{dni}` | Obtener por DNI | `ADMINISTRADOR`, `VENDEDOR` |
| `GET` | `/api/compradores/categoria/{categoria}` | Listar por categoría | `ADMINISTRADOR`, `VENDEDOR` |
| `PUT` | `/api/compradores/{id}` | Actualizar | `ADMINISTRADOR` |
| `DELETE` | `/api/compradores/{id}` | Eliminar | `ADMINISTRADOR` |

### Productos (`/api/productos`)

| Método | Endpoint | Descripción | Acceso |
|---|---|---|---|
| `POST` | `/api/productos` | Crear producto | `ADMINISTRADOR` |
| `GET` | `/api/productos` | Listar todos | Todos los roles |
| `GET` | `/api/productos/{id}` | Obtener por ID | Todos los roles |
| `GET` | `/api/productos/codigo/{codigo}` | Obtener por código | Todos los roles |
| `GET` | `/api/productos/categoria/{categoria}` | Listar por categoría | Todos los roles |
| `GET` | `/api/productos/activos` | Listar activos | Todos los roles |
| `PUT` | `/api/productos/{id}` | Actualizar | `ADMINISTRADOR` |
| `DELETE` | `/api/productos/{id}` | Eliminar | `ADMINISTRADOR` |

### Ventas (`/api/ventas`)

| Método | Endpoint | Descripción | Acceso |
|---|---|---|---|
| `POST` | `/api/ventas` | Crear venta (RequestDTO + regla de stock) | `ADMINISTRADOR`, `VENDEDOR` |
| `GET` | `/api/ventas` | Listar todas | Todos los roles |
| `GET` | `/api/ventas/{id}` | Obtener por ID | Todos los roles |
| `GET` | `/api/ventas/comprador/{compradorId}` | Listar por comprador | Todos los roles |
| `GET` | `/api/ventas/vendedor/{vendedorId}` | Listar por vendedor | `ADMINISTRADOR`, `VENDEDOR` |
| `GET` | `/api/ventas/producto/{productoId}` | Listar por producto | Todos los roles |
| `GET` | `/api/ventas/estado/{estado}` | Listar por estado | Todos los roles |
| `PUT` | `/api/ventas/{id}` | Actualizar venta | `ADMINISTRADOR`, `VENDEDOR` |
| `PUT` | `/api/ventas/{id}/pagar` | Registrar pago | `ADMINISTRADOR`, `VENDEDOR` |
| `PUT` | `/api/ventas/{id}/entregar` | Registrar entrega | `ADMINISTRADOR`, `VENDEDOR` |
| `PUT` | `/api/ventas/{id}/cancelar` | Cancelar con motivo | `ADMINISTRADOR`, `VENDEDOR` |
| `DELETE` | `/api/ventas/{id}` | Eliminar | `ADMINISTRADOR` |

**Crear venta válida:**

```powershell
curl.exe --% -s -X POST http://localhost:8080/api/ventas 
  -H "Authorization: Bearer <PEGAR_jwt>" 
  -H "Content-Type: application/json" 
  -d "{\"compradorId\":3,\"vendedorId\":1,\"productoId\":2,\"cantidad\":3,\"descuentoPorcentaje\":5.0,\"medioPago\":\"TARJETA_CREDITO\",\"cuotas\":6,\"observaciones\":\"Venta registrada desde curl.\"}"
```

**Cancelar venta:**

```powershell
curl.exe --% -s -X PUT http://localhost:8080/api/ventas/4/cancelar 
  -H "Authorization: Bearer <PEGAR_jwt>" 
  -H "Content-Type: application/json" 
  -d "{\"motivo\":\"El comprador solicitó la cancelación antes de la entrega.\"}"
```

**Registrar pago y entrega:**

```powershell
curl.exe -s -X PUT http://localhost:8080/api/ventas/3/pagar 
  -H "Authorization: Bearer <PEGAR_jwt>"
curl.exe -s -X PUT http://localhost:8080/api/ventas/3/entregar 
  -H "Authorization: Bearer <PEGAR_jwt>"
```
---

## Colección Bruno

La carpeta `bruno/` puede importarse directamente en Bruno con **Open Collection**.

- Las URLs son absolutas (`http://localhost:8080`).
- El entorno **Local** almacena `{{token_admin}}`, `{{token_vendedor}}` y `{{token_comprador}}`.
- Las peticiones de login guardan automáticamente los tokens mediante `vars:post-response`.
- Las peticiones CRUD protegidas envían `{{token_admin}}`.
- Las pruebas de seguridad usan el token del rol correspondiente.

```text
bruno/
├── bruno.json
├── collection.bru
├── environments/
│   └── Local.bru
├── 01-Autenticacion (Login)/        (4 peticiones)
├── 02-Vendedores/                   (7 peticiones)
├── 03-Compradores/                  (7 peticiones)
├── 04-Productos/                    (8 peticiones)
├── 05-Ventas/                       (12 peticiones)
├── 06-Pruebas_Reglas/               (6 peticiones)
└── 07-Pruebas_Seguridad/            (8 peticiones)
```

### Orden recomendado

1. Iniciar la aplicación.
2. Seleccionar el entorno **Local**.
3. Ejecutar `01-Autenticacion (Login)` para obtener los tres tokens.
4. Ejecutar `02-Vendedores` → `03-Compradores` → `04-Productos` → `05-Ventas`.
5. Ejecutar `06-Pruebas_Reglas`.
6. Ejecutar `07-Pruebas_Seguridad` para verificar `401` y `403`.

### Pruebas de reglas incluidas

| Archivo | Resultado esperado |
|---|---|
| `Regla 1 - RequestDTO Efectivo con Cuotas (Error 400).bru` | `400` – el efectivo sólo admite 1 cuota. |
| `Regla 1 - RequestDTO Credito 13 Cuotas (Error 400).bru` | `400` – la tarjeta de crédito admite hasta 12 cuotas. |
| `Regla 2 - ResponseDTO Liquidacion y Alerta (Exito 201).bru` | `201` – devuelve subtotal, IVA, total, comisión, cuota y categoría. |
| `Regla 3 - Dominio Cancelar Venta Entregada (Error 400).bru` | `400` – no se puede cancelar una venta entregada. |
| `Regla 3 - Dominio Cancelar Venta Ya Cancelada (Error 400).bru` | `400` – la venta ya está cancelada. |
| `Regla 4 - Service Stock Insuficiente (Error 409).bru` | `409` – stock insuficiente para `PROD-005`. |

> **Importante:** algunas peticiones son destructivas o cambian el estado de los datos precargados (por ejemplo, pagar/entregar la venta `3`, cancelar la venta `4` o eliminar la venta `1`). Para repetir la colección completa desde cero, recrear la base con `--spring.jpa.hibernate.ddl-auto=create` o ejecutar `DROP DATABASE ventas_db;` y reiniciar la aplicación.

---

## Pruebas automatizadas

### Ejecutar

```powershell
.\mvnw.cmd test
```

Sólo las pruebas de reglas (no requieren base de datos):

```powershell
.\mvnw.cmd -Dtest=ReglasNegocioYDominioTest test
```

### Cobertura de `ReglasNegocioYDominioTest`

| Grupo | Pruebas |
|---|---|
| Regla RequestDTO | Crédito en 6 cuotas válido; efectivo en 3 cuotas rechazado; crédito en 13 cuotas rechazado. |
| Regla ResponseDTO | Liquidación de subtotal, descuento, IVA, total, comisión e importe de cuota; clasificación de venta mayor y alerta por descuento > 20%. |
| Regla de dominio | Cancelación de venta pendiente; rechazo de cancelación de venta cancelada; rechazo de cancelación de venta entregada; motivo obligatorio; entrega sólo si está pagada. |
| Regla Service | Rechazo por stock insuficiente (incluye stock total, comprometido y disponible); registro exitoso con stock suficiente. |

### Resultado esperado

```text
[INFO] Running ar.edu.centro8.ps.tif.ReglasNegocioYDominioTest
[INFO] Tests run: 12, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running ar.edu.centro8.ps.tif.TifApplicationTests
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] Results:
[INFO] Tests run: 13, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

> `TifApplicationTests` levanta el contexto completo y se conecta a MySQL. Si la base no está disponible o las credenciales son incorrectas, esa prueba fallará; las 12 pruebas unitarias de reglas no requieren base de datos.

### Ejemplo de respuesta exitosa de una venta

```json
{
  "id": 6,
  "compradorId": 3,
  "compradorNombreCompleto": "Gómez, Valentina",
  "compradorDni": "41000111",
  "vendedorId": 1,
  "vendedorNombreCompleto": "Fernández, Lucía",
  "vendedorLegajo": "VEN-001",
  "productoId": 2,
  "productoCodigo": "PROD-002",
  "productoNombre": "Monitor Samsung 24\"",
  "cantidad": 2,
  "precioUnitario": 280000.0,
  "descuentoPorcentaje": 5.0,
  "medioPago": "TARJETA_CREDITO",
  "cuotas": 6,
  "estado": "PENDIENTE",
  "fechaVenta": "2026-11-25T12:50:00",
  "motivoCancelacion": null,
  "observaciones": "Debe devolver subtotal 560000, IVA 111720 y total 643720.",
  "subtotalBruto": 560000.0,
  "descuentoImporte": 28000.0,
  "subtotalNeto": 532000.0,
  "iva": 111720.0,
  "total": 643720.0,
  "comisionVendedor": 26600.0,
  "importeCuota": 107286.67,
  "categoriaVenta": "VENTA MAYOR",
  "alertaComercial": "Operación dentro de los parámetros comerciales permitidos."
}
```

---

## Manejo de errores

Todas las excepciones se traducen a un JSON uniforme:

```json
{
  "timestamp": "2026-11-25T12:50:00",
  "status": 409,
  "error": "Conflicto de Regla de Negocio (Service)",
  "message": "Regla de Negocio (Service): stock insuficiente para el producto PROD-005. Solicitado: 50 unidad(es), disponible: 9 unidad(es) (stock total: 10, comprometido en ventas activas: 1).",
  "path": "/api/ventas",
  "details": null
}
```

| Excepción | HTTP | Origen |
|---|---|---|
| `ResourceNotFoundException` | `404` | Recurso inexistente |
| `BusinessException` | `409` | Regla de negocio en Service (stock) |
| `DomainException` | `400` | Regla de dominio en `VentaDetalles` |
| `MethodArgumentNotValidException` | `400` | Validaciones de RequestDTO (`@NotBlank`, `@AssertTrue`, etc.) |
| `HttpMessageNotReadableException` | `400` | JSON inválido o enum desconocido |
| `IllegalArgumentException` | `400` | Duplicados (DNI, legajo, código) |
| `AccessDeniedException` | `403` | Rol insuficiente para el endpoint |
| `AuthenticationException` | `401` | Credenciales inválidas en el login |
| `DataIntegrityViolationException` | `409` | Restricción de integridad / FK en uso |
| `Exception` | `500` | Error no controlado |

### Ejemplo de error de autenticación

```json
{
  "status": 401,
  "error": "Unauthorized",
  "message": "No autenticado o token invalido/expirado"
}
```

### Ejemplo de error de autorización

```json
{
  "status": 403,
  "error": "Forbidden",
  "message": "Acceso denegado: No posee los roles o permisos requeridos"
}
```

### Ejemplo de error de validación (RequestDTO)

```json
{
  "timestamp": "2026-11-25T12:51:00",
  "status": 400,
  "error": "Error de Validación (RequestDTO)",
  "message": "Se encontraron errores de validación en la solicitud.",
  "path": "/api/ventas",
  "details": [
    "ventaDetalleRequestDTO: Regla de Negocio en RequestDTO: la tarjeta de crédito admite entre 1 y 12 cuotas; el efectivo, la transferencia y la tarjeta de débito solo admiten 1 cuota."
  ]
}
```

### Ejemplo de error de dominio

```json
{
  "timestamp": "2026-11-25T12:52:00",
  "status": 400,
  "error": "Violación de Regla de Dominio (Modelo)",
  "message": "Regla de Dominio: No es posible cancelar una venta que ya fue ENTREGADA.",
  "path": "/api/ventas/2/cancelar",
  "details": null
}
```

---

## Decisiones de diseño

- **Estructura alineada a COMBINADO**: repositorios con prefijo `I`, interfaces de servicio `IXService` con implementaciones `XService` en el mismo paquete, módulo de seguridad en `security/config`, utilidades en `utils` y precarga en la clase principal.
- **DTO desacoplados de las entidades**: los controladores de dominio nunca exponen entidades JPA; siempre reciben RequestDTO y devuelven ResponseDTO.
- **Modelo rico**: la entidad `VentaDetalles` no es anémica; protege sus transiciones de estado con métodos de dominio.
- **Stock sin mutaciones ocultas**: el stock del producto no se decrementa al vender. La regla de Service calcula el stock disponible restando las unidades comprometidas en ventas no canceladas.
- **Una sola regla en Service**: las verificaciones de duplicados y existencia se consideran controles de integridad CRUD, no reglas de negocio. La única regla de negocio formal de la capa Service es la validación de stock.
- **Transacciones**: las operaciones de escritura del dominio usan `@Transactional`; las lecturas usan `@Transactional(readOnly = true)`.
- **Seguridad stateless**: no se usan sesiones HTTP; la autenticación se resuelve en cada petición a partir del JWT.
- **Separación seguridad / dominio**: `UserSec`, `Role` y `Permission` no tienen claves foráneas hacia las entidades comerciales. La vinculación es lógica por `username`/`email`.
- **Precarga idempotente**: la seguridad se crea sólo si no existe; el dominio se carga sólo si la tabla `vendedores` está vacía.
- **Códigos HTTP semánticos**: `201` al crear, `204` al eliminar, `400` para validación/dominio, `401` para falta de autenticación, `403` para falta de permisos, `404` para inexistentes, `409` para conflictos de negocio e integridad.
