# ✨ SHALOM — Plataforma Web de Agendamiento y Gestión de Citas

## 👤 Gestión de Usuarios

Módulo encargado de administrar los usuarios del sistema mediante una API REST.

### Funcionalidades

- Registro de usuarios.
- Consulta de usuarios.
- Consulta por ID.
- Actualización.
- Eliminación.
- Validación de datos.
- Control de correos duplicados.
- Manejo de errores HTTP.
- Asignación automática del rol `CLIENTE`.

### Endpoints

| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/usuario` | Registrar usuario |
| GET | `/usuario` | Listar usuarios |
| GET | `/usuario/{id}` | Consultar usuario |
| PUT | `/usuario/{id}` | Actualizar usuario |
| DELETE | `/usuario/{id}` | Eliminar usuario |

### Validaciones

Se utilizan DTOs (`UsuarioRequest` y `UsuarioResponse`) para controlar los datos de entrada y salida, junto con Jakarta Validation para validar campos obligatorios, formato del correo y longitud de contraseña.

### Manejo de errores

- `400 Bad Request` → Datos inválidos.
- `404 Not Found` → Usuario no encontrado.
- `409 Conflict` → Correo ya registrado.
### ✅ Estado del módulo


*Módulo de Usuario: ✅ COMPLETADO 🎉*
#
## 💅 Gestión de Servicios

Módulo encargado de administrar los servicios ofrecidos por el salón, incluyendo su información, disponibilidad y estado dentro del sistema.

### Funcionalidades

- Crear servicios.
- Consultar servicios disponibles.
- Consultar un servicio por ID.
- Actualizar información de un servicio.
- Desactivar servicios mediante borrado lógico.
- Consultar todos los servicios para la gestión administrativa.
- Validar los datos enviados.
- Manejar errores de recursos inexistentes.

### Información del servicio

Cada servicio contiene:

- `id`
- `nombre`
- `descripcion`
- `precio`
- `duracion`
- `estado`

### Endpoints

| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/servicio` | Crear un servicio |
| GET | `/servicio` | Listar servicios disponibles |
| GET | `/servicio/{id}` | Consultar un servicio por ID |
| GET | `/servicio/todos` | Listar todos los servicios |
| PUT | `/servicio/{id}` | Actualizar un servicio |
| DELETE | `/servicio/{id}` | Desactivar un servicio |

### Disponibilidad

Los servicios utilizan el atributo `estado` para controlar su disponibilidad:

- `true` → Servicio disponible.
- `false` → Servicio desactivado.

El cliente únicamente puede visualizar los servicios disponibles mediante:

```http
GET /servicio
```
Mientras que la gestión administrativa permite consultar todos los servicios mediante:

```http
GET /servicio/todos
```
La restricción de acceso entre cliente y dueño será implementada posteriormente mediante autenticación y autorización.

### Borrado lógico

Al desactivar un servicio no se elimina físicamente el registro de la base de datos. En su lugar, se modifica su estado a false.

Esto permite conservar la información histórica del servicio y mantener las referencias de futuras citas.

### Validaciones

Se implementaron validaciones mediante Jakarta Validation para controlar:

* Nombre obligatorio.
* Precio obligatorio y mayor que 0.
* Duración obligatoria y mayor que 0.
* Manejo de errores

Los servicios que no existen generan una respuesta:
```http
404 Not Found → Servicio no encontrado.
Estado del módulo
```

### ✅ Estado del módulo
*Módulo de Servicios: ✅ COMPLETADO 🎉*
#
## ⚙️ Módulo de Configuración

El módulo de configuración permite administrar las reglas generales del salón de belleza. Debido a que el sistema está diseñado para manejar un único establecimiento, existe una sola configuración general que puede ser creada y posteriormente actualizada.

### Funcionalidades

- Crear la configuración inicial del salón.
- Consultar la configuración actual.
- Actualizar la configuración existente.
- Establecer la duración adicional entre citas.
- Definir la política de cancelación.
- Validar los datos ingresados.
- Manejar errores mediante excepciones y respuestas HTTP.

### Datos de configuración

La entidad `Configuracion` contiene:

| Campo | Descripción |
|---|---|
| `id` | Identificador único generado automáticamente. |
| `duracionEntreCitas` | Tiempo adicional establecido entre citas, expresado en minutos. |
| `politicaCancelacion` | Reglas establecidas por el salón para la cancelación de citas. |

### Funcionamiento

El sistema mantiene una única configuración general para el salón.

Cuando se realiza una solicitud `PUT`:

- Si no existe una configuración, se crea una nueva.
- Si ya existe, se actualiza la configuración existente.
- El identificador de la configuración se mantiene al realizar actualizaciones.

### Endpoints

**Obtener configuración**

```http
GET /configuracion
```
Permite consultar la configuración actual del salón.

Si no existe una configuración, el sistema devuelve:
```http
404 Not Found
```

**Crear o actualizar configuración**
```http
PUT /configuracion
```
**Ejemplo de solicitud:**
```http
{
    "duracionEntreCitas": 20,
    "politicaCancelacion": "Las cancelaciones deben realizarse con mínimo 4 horas de anticipación."
}
```
**Ejemplo de respuesta:**
```http
{
    "id": 1,
    "duracionEntreCitas": 20,
    "politicaCancelacion": "Las cancelaciones deben realizarse con mínimo 4 horas de anticipación."
}
```
### Validaciones

El módulo implementa validaciones mediante Jakarta Validation:

* duracionEntreCitas es obligatorio.
* La duración no puede ser negativa.
* La duración no puede superar los 120 minutos.
* La política de cancelación es obligatoria.
* No se permiten políticas vacías o compuestas únicamente por espacios.

Las solicitudes que incumplen estas reglas generan una respuesta:
```http
400 Bad Request
```
### ⚠️ Manejo de errores

Los errores son gestionados mediante el sistema global de excepciones del proyecto.

Entre los casos contemplados se encuentran:

* Configuración inexistente.
* Datos obligatorios no enviados.
* Duración entre citas inválida.
* Política de cancelación vacía.

| Tipo de error | Situación | Respuesta HTTP | Manejo |
|---|---|---:|---|
| Configuración no encontrada | No existe una configuración registrada | `404 Not Found` | Se lanza `RecursoNoEncontradoException` y el `GlobalExceptionHandler` devuelve el mensaje del error. |
| Campo obligatorio vacío | `duracionEntreCitas` o `politicaCancelacion` no se envía | `400 Bad Request` | Se valida mediante `@NotNull` y `@NotBlank`. |
| Duración negativa | Se ingresa un valor menor que `0` | `400 Bad Request` | Se valida mediante `@Min(0)`. |
| Duración demasiado alta | Se ingresa una duración superior a `120` minutos | `400 Bad Request` | Se valida mediante `@Max(120)`. |
| Política de cancelación vacía | Se envía una cadena vacía o solo espacios | `400 Bad Request` | Se valida mediante `@NotBlank`. |

Los errores de validación son gestionados por el sistema global de excepciones, permitiendo devolver respuestas HTTP claras para que el cliente pueda identificar qué dato debe corregir.
### Relación con otros módulos

El valor duracionEntreCitas será utilizado posteriormente por el módulo de Citas para calcular los espacios disponibles entre una cita y otra.
``
Configuración ->
Duración entre citas ->
Disponibilidad de horarios ->
Agendamiento de citas
``
### ✅ Estado del módulo
*Módulo de Configuración: ✅ COMPLETADO 🎉*

#
## 🕐 Gestión de Horarios

El módulo de Horarios permite al dueño del salón administrar los períodos en los que el establecimiento se encuentra disponible para atender citas.

Cada horario está asociado a un día de la semana y contiene una hora de inicio y una hora de finalización. También cuenta con un estado de disponibilidad que permite activar o desactivar un horario sin eliminarlo de la base de datos.

El módulo está preparado para manejar diferentes períodos dentro de un mismo día, por ejemplo:
```
Lunes
08:00 → 12:00
14:00 → 18:00
```
Esto permite que el salón tenga horarios separados para la mañana y la tarde.

### Entidad Horario

La entidad contiene los siguientes atributos:

| Campo | Tipo | Descripción |
|---|---|---|
| `id` | `Integer` | Identificador único del horario |
| `diaSemana` | `DiaSemana` | Día de la semana en el que aplica el horario |
| `horaInicio` | `LocalTime` | Hora en la que comienza el período de atención |
| `horaFin` | `LocalTime` | Hora en la que termina el período de atención |
| `activo` | `Boolean` | Indica si el horario está disponible para recibir citas |

### Endpoints

| Método | Endpoint | Función | Código HTTP |
|---|---|---|---:|
| `POST` | `/horario` | Crear un nuevo horario | `200 OK` |
| `GET` | `/horario` | Obtener todos los horarios | `200 OK` |
| `GET` | `/horario/{id}` | Obtener un horario por ID | `200 OK` / `404 Not Found` |
| `PUT` | `/horario/{id}` | Actualizar un horario existente | `200 OK` / `404 Not Found` / `409 Conflict` |
| `PATCH` | `/horario/{id}/estado` | Activar o desactivar un horario | `200 OK` / `404 Not Found` |

**Crear horario**
```http
POST /horario
```
**Ejemplo:**
```http
{
    "diaSemana": "LUNES",
    "horaInicio": "08:00",
    "horaFin": "12:00"
}
```
**Respuesta:**
```http
{
    "id": 1,
    "diaSemana": "LUNES",
    "horaInicio": "08:00:00",
    "horaFin": "12:00:00",
    "activo": true
}
```
**Consultar todos los horarios**

```http
GET /horario
```
Permite obtener todos los horarios registrados.

**Consultar un horario por ID**
```http
GET /horario/{id}
```

**Ejemplo:**

```http
GET /horario/1
```
Permite consultar un horario específico.

**Actualizar un horario**

```http
PUT /horario/{id}
```
**Ejemplo:**

```http
{
    "diaSemana": "LUNES",
    "horaInicio": "07:00",
    "horaFin": "11:00"
}
```

El horario se actualiza manteniendo su mismo identificador.

**Activar o desactivar un horario**

```http
PATCH /horario/{id}/estado
```
Este endpoint modifica únicamente el estado activo.

**Por ejemplo:**
```http
true → false

o:

false → true
```
No se elimina el horario de la base de datos.

### Validaciones y reglas de negocio

El módulo cuenta con diferentes validaciones para evitar horarios incorrectos.

**1. La hora de inicio debe ser anterior a la hora final**

No se permite:
```text
15:00 → 10:00
```
ni:
```text
10:00 → 10:00
```
La hora inicial debe ser estrictamente menor que la hora final.

**2. No se permiten horarios solapados**

No se pueden registrar dos horarios activos que se crucen dentro del mismo día.

**Por ejemplo:**
```text
08:00 → 12:00
10:00 → 14:00 ❌
```
Sin embargo, sí se permiten períodos consecutivos:
```text
08:00 → 12:00
12:00 → 14:00 ✅
```
También se permiten diferentes períodos durante el mismo día:

```text
08:00 → 12:00
14:00 → 18:00
```

**3. Actualización sin detectar el mismo horario**

Al actualizar un horario, la validación excluye el propio ID del registro que se está modificando.

Esto permite actualizar un horario sin que sea considerado erróneamente como un solapamiento consigo mismo.

**4. Activación y desactivación**

Un horario puede desactivarse temporalmente sin eliminarse.

Esto permite conservar el registro y volver a activarlo posteriormente.

### ⚠️ Manejo de errores

El módulo utiliza excepciones personalizadas y un **GlobalExceptionHandler** para devolver respuestas claras al cliente.


| Excepción | Situación | Código HTTP | Respuesta |
|---|---|---:|---|
| `HoraHorarioInvalidaException` | La hora de inicio es igual o posterior a la hora final | `400 Bad Request` | `La hora de inicio debe ser anterior a la hora de finalización` |
| `RecursoNoEncontradoException` | El ID del horario no existe | `404 Not Found` | `El horario con ID X no existe` |
| `HorarioNoDisponibleException` | El horario se cruza con otro horario activo del mismo día | `409 Conflict` | `El horario ingresado se cruza con otro horario activo del mismo día` |

### Pruebas realizadas

Se realizaron 17 pruebas funcionales sobre el módulo:

* ✅ Creación de horarios.
* ✅ Creación de diferentes períodos en un mismo día.
* ✅ Validación de hora inicial y final.
* ✅ Detección de horarios completamente solapados.
* ✅ Detección de horarios parcialmente solapados.
* ✅ Permitir horarios consecutivos.
* ✅ Consulta de todos los horarios.
* ✅ Consulta por ID.
* ✅ Manejo de ID inexistente.
* ✅ Actualización de horarios.
* ✅ Validación de actualización con horas inválidas.
* ✅ Validación de solapamiento durante actualización.
* ✅ Actualización del mismo horario sin falso solapamiento.
* ✅ Desactivación de horarios.
* ✅ Activación de horarios.
* ✅ Manejo de ID inexistente al cambiar estado.

Resultado: 17/17 pruebas correctas ✅

### ✅ Estado del módulo

*Módulo de Horarios — COMPLETADO 🎉*

#
## 🏖️ Módulo de Días de Descanso

El módulo de **Días de Descanso** permite al dueño del salón registrar y administrar los períodos en los que el establecimiento no estará disponible para atender citas.

El sistema permite registrar tanto días individuales como períodos de varios días, además de consultar, actualizar y eliminar los períodos registrados.

---

### 📌 Entidad `DiaDescanso`

| Campo | Tipo | Descripción |
|---|---|---|
| `id` | `Integer` | Identificador único del período de descanso |
| `fechaInicio` | `LocalDate` | Fecha en la que comienza el período de descanso |
| `fechaFin` | `LocalDate` | Fecha en la que termina el período de descanso |
| `motivo` | `String` | Motivo del período de descanso, opcional |


### Endpoints

| Método | Endpoint | Función | Código HTTP |
|---|---|---|---:|
| `POST` | `/dia-descanso` | Crear un nuevo período de descanso | `200 OK` |
| `GET` | `/dia-descanso` | Obtener todos los períodos de descanso | `200 OK` |
| `GET` | `/dia-descanso/{id}` | Obtener un período de descanso por ID | `200 OK` / `404 Not Found` |
| `PUT` | `/dia-descanso/{id}` | Actualizar un período de descanso | `200 OK` / `404 Not Found` / `409 Conflict` |
| `DELETE` | `/dia-descanso/{id}` | Eliminar un período de descanso | `204 No Content` / `404 Not Found` |


### Validaciones y reglas de negocio

**1.Validación de fechas**

La fecha de inicio debe ser anterior o igual a la fecha de finalización.

**Válido:**

```text
20/08/2026 → 20/08/2026
24/08/2026 → 26/08/2026
```

**No válido:**
```text
26/08/2026 → 24/08/2026
```
**2. Validación de períodos solapados**

No se permiten períodos de descanso que se crucen con otro período existente.

*No permitido:*
```text
Período existente:
24/08 → 26/08
```
```text
Nuevo período:
25/08 → 28/08
```
*Permitido:*
```text
Período existente:
24/08 → 26/08
```

```text
Nuevo período:
27/08 → 30/08
```
**3. Actualización**

Al actualizar un período de descanso, la validación excluye el registro actual mediante su ID.

Esto evita que el sistema considere el propio período como un conflicto.

**4. Motivo opcional**

El motivo no es obligatorio y puede omitirse al crear o actualizar un período de descanso.

El campo admite un máximo de 200 caracteres.

### ⚠️ Manejo de errores

| Excepción | Situación | Código HTTP | Respuesta |
|---|---|---:|---|
| `FechaDescansoInvalidaException` | La fecha de inicio es posterior a la fecha final | `400 Bad Request` | `La fecha de inicio debe ser anterior o igual a la fecha de finalización` |
| `DiaDescansoNoDisponibleException` | El período se cruza con otro período existente | `409 Conflict` | `El período de descanso se cruza con otro período existente` |
| `RecursoNoEncontradoException` | El ID del período de descanso no existe | `404 Not Found` | `El período de descanso con ID X no existe` |
| `MethodArgumentNotValidException` | Los datos enviados no cumplen las validaciones del DTO | `400 Bad Request` | Mensaje correspondiente al campo inválido |

### Pruebas realizadas

Se realizaron 13 pruebas funcionales, todas con resultado correcto:

* ✅ Crear un descanso de un solo día.
* ✅ Crear un período de varios días.
* ✅ Crear un descanso sin motivo.
* ✅ Validar fechas invertidas.
* ✅ Detectar solapamiento completo.
* ✅ Detectar solapamiento parcial.
* ✅ Permitir períodos independientes.
* ✅ Listar todos los períodos.
* ✅ Obtener un período por ID.
* ✅ Manejar ID inexistente.
* ✅ Actualizar un período.
* ✅ Validar solapamiento durante actualización.
* ✅ Eliminar un período.

13/13 pruebas correctas ✅


### ✅ Estado del módulo

*Módulo de Días de Descanso — COMPLETADO 🎉*