# Mi Finanzas

API REST para llevar las finanzas personales: registrar ingresos y gastos por categoría, crear metas de ahorro con aportes y consultar un resumen mensual de cuánto dinero tienes disponible.

Cada usuario se registra, inicia sesión con JWT y solo puede ver y modificar sus propios datos.

## Funcionalidades

- Registro e inicio de sesión con JWT
- Categorías propias de cada usuario (de tipo INGRESO o GASTO)
- Movimientos (ingresos y gastos) con paginación y filtros por tipo, categoría y rango de fechas
- Metas de ahorro con nombre, monto objetivo y fecha límite
- Aportes a cada meta, con cálculo automático de lo ahorrado, lo que falta y el estado de la meta
- Dashboard con el resumen del mes y los gastos por categoría

## Tecnologías

- Java 17
- Spring Boot 3.4.10 (Web, Data JPA, Security, Validation)
- PostgreSQL
- JWT con JJWT 0.12.5
- Lombok
- JUnit 5 y Mockito
- Maven

## Reglas de negocio

- Disponible = ingresos - gastos - aportes a metas (del mes consultado). Los aportes se restan para no contar el mismo dinero dos veces.
- El tipo de un movimiento debe coincidir con el tipo de su categoría.
- Los montos deben ser mayores a cero.
- Una meta se marca como COMPLETADA cuando lo aportado alcanza el monto objetivo, y vuelve a ACTIVA si se elimina un aporte y deja de alcanzarlo.
- Solo se pueden editar metas ACTIVAS y solo se puede aportar a metas ACTIVAS.
- No se puede eliminar una categoría que tiene movimientos, ni una meta que tiene aportes.
- Si un recurso pertenece a otro usuario, la API responde 404 como si no existiera.

## Cómo ejecutarlo

Requisitos: JDK 17 y PostgreSQL.

1. Clona el repositorio.
2. Crea la base de datos en PostgreSQL:

```sql
CREATE DATABASE mifinanzas_db;
```

3. En `src/main/resources`, copia `application.properties.example` como `application.properties` y completa tus valores (usuario y contraseña de PostgreSQL, y un `jwt.secret` de al menos 32 caracteres).
4. Ejecuta la aplicación:

```bash
./mvnw spring-boot:run
```

La API queda disponible en `http://localhost:8085`. Las tablas se crean automáticamente al arrancar.

> `application.properties` contiene credenciales y está en el `.gitignore`: no se sube al repositorio.

## Endpoints

Solo el registro y el login son públicos. El resto requiere el header `Authorization: Bearer <token>`.

### Autenticación

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/auth/register` | Registra un usuario y devuelve el token |
| POST | `/auth/login` | Inicia sesión y devuelve el token |

### Categorías

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/categorias` | Crea una categoría |
| GET | `/categorias` | Lista las categorías del usuario |
| PUT | `/categorias/{id}` | Actualiza una categoría |
| DELETE | `/categorias/{id}` | Elimina una categoría (si no tiene movimientos) |

### Movimientos

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/movimientos` | Registra un ingreso o un gasto |
| GET | `/movimientos` | Lista con paginación y filtros |
| PUT | `/movimientos/{id}` | Actualiza un movimiento |
| DELETE | `/movimientos/{id}` | Elimina un movimiento |

Parámetros opcionales de `GET /movimientos`: `tipo` (INGRESO o GASTO), `categoriaId`, `desde` y `hasta` (formato `2026-10-31`), `page`, `size` y `sort` (por ejemplo `sort=fecha,desc`).

### Metas de ahorro

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/metas` | Crea una meta |
| GET | `/metas` | Lista las metas con su progreso |
| PUT | `/metas/{id}` | Actualiza una meta activa |
| DELETE | `/metas/{id}` | Elimina una meta (si no tiene aportes) |
| POST | `/metas/{metaId}/aportes` | Registra un aporte |
| GET | `/metas/{metaId}/aportes` | Lista los aportes de una meta |
| DELETE | `/metas/{metaId}/aportes/{aporteId}` | Elimina un aporte |

### Dashboard

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/dashboard/resumen` | Ingresos, gastos, aportes y disponible del mes |
| GET | `/dashboard/gastos-por-categoria` | Total de gastos por categoría del mes |

Ambos aceptan `mes` y `anio` como parámetros opcionales. Si no se envían, usan el mes actual.

## Ejemplo de uso

Registro:

```json
POST /auth/register
{
  "nombre": "Ricardo",
  "correo": "ricardo@test.com",
  "password": "123456"
}
```

Respuesta del resumen mensual:

```json
GET /dashboard/resumen?mes=10&anio=2026
{
  "ingresos": 1800.00,
  "gastos": 8.50,
  "aportesAMetas": 1200.00,
  "disponible": 591.50
}
```

## Manejo de errores

Los errores devuelven un JSON con `timestamp`, `status` y `mensaje`. Los errores de validación incluyen un mapa `errores` con el mensaje de cada campo.

| Código | Cuándo |
|---|---|
| 400 | Datos inválidos (campos vacíos, monto menor o igual a cero, fechas inválidas) |
| 401 | Falta el token, es inválido o está vencido, o las credenciales son incorrectas |
| 404 | El recurso no existe o pertenece a otro usuario |
| 409 | Conflicto: correo ya registrado, categoría duplicada, tipo que no coincide, meta no activa, o eliminación bloqueada |

## Tests

Los tests unitarios de los services usan JUnit 5 y Mockito, y no necesitan base de datos:

```bash
./mvnw test
```

## Estructura del proyecto

```
com.rportaldev.mifinanzas
├── controller
├── dto
├── entity
├── enums
├── exception
├── repository
├── security
└── service
```

## Próximos pasos

- Frontend con HTML, CSS y JavaScript
- Despliegue en un servicio en la nube

## Autor

Desarrollado por [rportaldev](https://github.com/rportaldev).
