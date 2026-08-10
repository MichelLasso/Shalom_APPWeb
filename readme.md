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