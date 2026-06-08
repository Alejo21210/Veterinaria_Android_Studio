# Clínica Veterinaria - Aplicación Android

Aplicación móvil Android desarrollada en Kotlin con Jetpack Compose para la gestión de una clínica veterinaria. Consume una API REST construida con Django REST Framework y PostgreSQL.

## Requisitos de instalación

- Android Studio (versión recomendada: Hedgehog o superior)
- JDK 17+
- Gradle 8.x+
- SDK de Android (API 24+)
- Dispositivo o emulador con Android 7.0 (Nougat) o superior

## Configuración de la URL base del backend

La URL base del backend está configurada en:

```
app/src/main/java/com/example/clinica_veterinaria/data/api/ApiClient.kt
```

Valor actual: `https://martinez-veterinaria.uaeftt-ute.site/api/`

Si deseas cambiar la URL, modifica la constante `BASE_URL` en ese archivo.

## Credenciales de prueba

| Rol | Usuario | Contraseña |
|-----|---------|------------|
| Administrador | `adminAlejo` | `admin` |

Para crear más usuarios administradores desde el servidor:

```bash
ssh computec@20.163.3.21
cd /opt/Clinica_Veterinaria_Proyecto
uv run python manage.py createsuperuser
```

## Entidades implementadas (7)

| # | Entidad | Descripción |
|---|---------|-------------|
| 1 | **Clientes** | Registro de dueños de mascotas con cédula, nombre, teléfono y dirección |
| 2 | **Mascotas** | Animales registrados con especie (lowercase), raza, peso, fecha de nacimiento y dueño |
| 3 | **Veterinarios** | Personal médico con especialidad fija (4 opciones) y horarios |
| 4 | **Citas** | Agendamiento de consultas con servicio asociado y estados (pendiente/confirmada/en_curso/completada/cancelada) |
| 5 | **Historial Médico** | Registro de diagnósticos, tratamientos y observaciones por mascota |
| 6 | **Servicios** | Catálogo de servicios con precio y duración |
| 7 | **Facturas** | Documentos de cobro con detalle de servicios/productos y estado de pago |

## Mejoras implementadas

- **Selector de edad con meses**: Al crear/editar mascotas, se puede elegir entre años y meses. La `fecha_nacimiento` se calcula automáticamente. La edad se muestra correctamente en lista y detalle (ej: "5 meses" o "2 años").
- **Selector de cliente por búsqueda**: En el formulario de mascotas, se selecciona el dueño desde un dropdown con búsqueda en lugar de escribir la cédula manualmente.
- **Especialidades fijas de veterinarios**: El formulario de veterinarios usa un dropdown con 4 especialidades predefinidas en lugar de texto libre.
- **Filtro de servicios por especialidad**: En el formulario de citas, al seleccionar un veterinario, solo se muestran los servicios compatibles con su especialidad.
- **Selectores desplegables con búsqueda**: En citas, las mascotas y veterinarios se seleccionan desde dropdowns con búsqueda.
- **Facturación automática desde citas**: Al crear una cita con un servicio, se genera automáticamente una factura para el cliente y se agrega el servicio. No es necesario crear facturas manualmente.
- **Productos personalizados en facturas**: Se pueden agregar productos/artefactos adicionales a una factura con nombre y precio personalizado, además de los servicios generados automáticamente.
- **Parsing de Decimales del backend**: Adaptador Gson personalizado que convierte correctamente campos Decimal enviados como strings (ej: `"200.00"` → `200.0`).
- **Selectores de fecha y hora**: Los campos de fecha y hora en citas abren los dialogs nativos de Android al hacer clic.
- **Toggle Activo/Inactivo**: Los veterinarios tienen un interruptor para marcar disponibilidad. Solo los activos aparecen en el selector de citas.
- **Launcher icon personalizado**: Icono de la aplicación reemplazado con el logo de la clínica.

## Listado de pantallas

| Pantalla | Ruta | Funcionalidad |
|----------|------|---------------|
| Login | `login` | Autenticación con token JWT |
| Home | `home` | Menú principal con acceso a todas las entidades |
| Clientes (lista) | `clientes` | CRUD de clientes con búsqueda y paginación |
| Cliente (detalle) | `clientes/{id}` | Detalle del cliente |
| Cliente (formulario) | `clientes/form` | Crear o editar cliente |
| Mascotas (lista) | `mascotas` | CRUD de mascotas con búsqueda |
| Mascota (detalle) | `mascotas/{id}` | Detalle de la mascota (edad calculada desde fecha_nacimiento) |
| Mascota (formulario) | `mascotas/form` | Crear o editar mascota (selector de cliente, edad años/meses) |
| Veterinarios (lista) | `veterinarios` | CRUD de veterinarios |
| Veterinario (detalle) | `veterinarios/{id}` | Detalle del veterinario |
| Veterinario (formulario) | `veterinarios/form` | Crear o editar veterinario (especialidad fija) |
| Citas (lista) | `citas` | CRUD de citas con cambio de estado |
| Cita (detalle) | `citas/{id}` | Detalle de la cita (servicio + precio) |
| Cita (formulario) | `citas/form` | Crear o editar cita (servicios filtrados por especialidad del vet) |
| Historial (lista) | `historial` | CRUD de historial médico |
| Historial (detalle) | `historial/{id}` | Detalle del historial |
| Historial (formulario) | `historial/form` | Crear o editar historial |
| Servicios (lista) | `servicios` | CRUD de servicios |
| Servicio (detalle) | `servicios/{id}` | Detalle del servicio |
| Servicio (formulario) | `servicios/form` | Crear o editar servicio |
| Facturas (lista) | `facturas` | Listado de facturas (sin botón de crear, se auto-generan) |
| Factura (detalle) | `facturas/{id}` | Detalle de la factura con marca de pagada y botón "Agregar Producto" |
| Factura (formulario) | `facturas/form` | Solo edición de cliente en factura existente |

## Arquitectura

- **MVVM** (Model-View-ViewModel)
- **Jetpack Compose** para UI declarativa
- **Retrofit** + OkHttp + Gson para consumo de API REST (con TypeAdapter personalizado para Double)
- **Corrutinas** y **Flow** para operaciones asíncronas
- **DataStore** para almacenamiento seguro del token
- **StateFlow** para manejo de estados (carga, éxito, error)

## Ejemplos de consumo de la API con token

```bash
# Login
curl -X POST https://martinez-veterinaria.uaeftt-ute.site/api/auth/login/ \
  -H "Content-Type: application/json" \
  -d '{"username":"adminAlejo","password":"admin"}'

# Listar clientes (autenticado)
curl https://martinez-veterinaria.uaeftt-ute.site/api/clientes/ \
  -H "Authorization: Bearer <ACCESS_TOKEN>"

# Crear mascota con fecha de nacimiento
curl -X POST https://martinez-veterinaria.uaeftt-ute.site/api/mascotas/ \
  -H "Authorization: Bearer <ACCESS_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Firulais","especie":"perro","raza":"Labrador","fecha_nacimiento":"2024-06-01","cliente":12}'

# Crear cita con servicio (auto-genera factura)
curl -X POST https://martinez-veterinaria.uaeftt-ute.site/api/citas/ \
  -H "Authorization: Bearer <ACCESS_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"mascota":4,"veterinario":2,"servicio":1,"fecha":"2026-06-15","hora":"14:30","motivo":"Consulta General"}'

# Agregar producto personalizado a factura
curl -X POST https://martinez-veterinaria.uaeftt-ute.site/api/facturas/3/agregar-servicio/ \
  -H "Authorization: Bearer <ACCESS_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"nombre_producto":"Collar","precio_unitario":25.00,"cantidad":1}'

# Buscar veterinarios
curl "https://martinez-veterinaria.uaeftt-ute.site/api/veterinarios/?search=Roberto" \
  -H "Authorization: Bearer <ACCESS_TOKEN>"

# Paginación
curl "https://martinez-veterinaria.uaeftt-ute.site/api/citas/?page=2" \
  -H "Authorization: Bearer <ACCESS_TOKEN>"
```

## Gestión de errores

La aplicación maneja los siguientes errores con mensajes claros:

| Código | Mensaje |
|--------|---------|
| 400 | Datos inválidos |
| 401 | Token inválido o vencido |
| 403 | No tienes permisos para esta acción |
| 404 | Recurso no encontrado |
| 500 | Error interno del servidor |
| Conexión | Error de conexión a internet |

## Roles y permisos

- **Usuario normal**: Puede consultar información (lectura)
- **Administrador** (`is_staff=True`): Puede crear, editar y eliminar registros

## Cómo compilar y ejecutar la app

### Opción 1: Android Studio
1. Abrir Android Studio
2. File -> Open -> seleccionar la carpeta del proyecto
3. Esperar que Gradle sincronice
4. Conectar dispositivo o iniciar emulador
5. Presionar Run (▶)

### Opción 2: Línea de comandos
```bash
# Windows
.\gradlew.bat assembleDebug

# Linux/Mac
./gradlew assembleDebug
```

El APK generado se encuentra en:
```
app/build/outputs/apk/debug/app-debug.apk
```

## Permisos de Android

- `INTERNET`: Comunicación con el servidor API
- `ACCESS_NETWORK_STATE`: Verificar conectividad

## Colección de endpoints

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `auth/login/` | Iniciar sesión |
| POST | `auth/token/refresh/` | Refrescar token |
| GET | `users/` | Listar usuarios |
| GET | `users/profile/` | Perfil del usuario |
| GET/POST | `clientes/` | Listar / Crear clientes |
| GET/PUT/PATCH/DELETE | `clientes/{id}/` | CRUD cliente |
| GET/POST | `mascotas/` | Listar / Crear mascotas |
| GET/PUT/PATCH/DELETE | `mascotas/{id}/` | CRUD mascota |
| GET/POST | `veterinarios/` | Listar / Crear veterinarios |
| GET/PUT/PATCH/DELETE | `veterinarios/{id}/` | CRUD veterinario |
| GET/POST | `citas/` | Listar / Crear citas |
| GET/PUT/PATCH/DELETE | `citas/{id}/` | CRUD cita |
| POST | `citas/{id}/cambiar-estado/` | Cambiar estado de cita |
| GET/POST | `historial/` | Listar / Crear historial |
| GET/PUT/PATCH/DELETE | `historial/{id}/` | CRUD historial |
| GET/POST | `servicios/` | Listar / Crear servicios |
| GET/PUT/PATCH/DELETE | `servicios/{id}/` | CRUD servicio |
| GET/POST | `facturas/` | Listar / Crear facturas |
| GET/PUT/PATCH/DELETE | `facturas/{id}/` | CRUD factura |
| POST | `facturas/{id}/marcar-pagada/` | Marcar factura como pagada |
| POST | `facturas/{id}/agregar-servicio/` | Agregar servicio o producto a factura |
| GET | `*/stats/` | Estadísticas por entidad |
