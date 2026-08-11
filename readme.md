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