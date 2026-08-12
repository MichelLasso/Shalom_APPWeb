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

Módulo de Usuario: ✅ COMPLETADO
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
Módulo de Servicios: ✅ COMPLETADO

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
### Manejo de errores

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

Módulo de Configuración: ✅ COMPLETADO
