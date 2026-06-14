FUNCIONALIDADES DEL SISTEMA

## CU01 – Gestionar Usuarios e Identidades (Cliente / Admin)

**Actor:** Administrador (Admin) / Automatismo del Sistema

**Prioridad:** Alta

### Descripción funcional

El Administrador gestiona de manera centralizada las cuentas de usuario globales y define su identidad operativa vinculándolos a la tabla `CLIENTE` o `ADMIN`. El sistema permite el autoregistro público exclusivamente para el rol Cliente.

### Flujo principal (mínimo viable)

1. **Listar usuarios e identidades** - El Administrador visualiza el padrón global de usuarios.
* Paginación y filtros por: Nombre, Apellido, Correo y Tipo de Identidad operativa (Admin o Cliente).
* Muestra los roles asignados y el estado físico básico si aplica (peso/altura para clientes).
2. **Autoregistro de Cliente (Público desde el Frontend)** - El usuario común ingresa: Nombre, Apellido, Correo, Password, Teléfono y Sexo.
* El sistema inserta en `USUARIO` con `Activo = TRUE`.
* **Flujo de Extensión:** Al ser un registro público, el sistema automáticamente crea una fila en `CLIENTE` vinculando el `IDUsuario`. Deja inicialmente en nulo o vacío `Peso`, `Altura`, `FechaNacimiento`, `TipoSangre` y `FotoPerfil`.
* El sistema inserta el rol por defecto en `ROL_USUARIO` mapeado al rol `CLIENTE`.
3. **Creación Manual de Administradores (Privado)** - El Administrador crea una nueva cuenta rellenando los datos de `USUARIO`.
* Selecciona la identidad **ADMIN** e ingresa: Cargo, FechaIngreso y Especialidad.
* El sistema inserta en la tabla `ADMIN` guardando la relación 1 a 1 con el `IDUsuario`.
* Vincula automáticamente el rol correspondiente en `ROL_USUARIO`.
4. **Editar Usuario / Perfil de Identidad** - Permite modificar campos de la tabla `USUARIO` y, dependiendo de su tipo, habilita los campos específicos de `CLIENTE` (peso, altura) o `ADMIN` (cargo, especialidad).
5. **Desactivación Lógica** - Modifica el atributo `Activo = FALSE` en la tabla `USUARIO`. Por cascada referencial o lógica de negocio, el usuario pierde acceso inmediato, pero sus registros históricos en el sistema médico y de alimentos no se eliminan.

### Funcionalidades extras

* **Inicialización Automática (Seeding):** Ejecución de un script (`CommandLineRunner` en Spring Boot) que, al levantar el sistema por primera vez, detecta si la tabla está vacía e inserta un `USUARIO` maestro, su extensión en `ADMIN` con cargo "Super Admin", el `ROL` de "ADMIN" y su respectiva asociación en `ROL_USUARIO`.

### Tablas implicadas

| Tabla | Operación | Motivo |
| --- | --- | --- |
| `USUARIO` | CRUD | Entidad base de credenciales y datos personales. |
| `CLIENTE` | CRUD | Extensión 1:1 para usuarios con enfoque de salud/paciente. |
| `ADMIN` | CRUD | Extensión 1:1 para usuarios de gestión y entrenamiento de IA. |
| `ROL_USUARIO` | Inserción / Eliminación | Asigna de manera estricta el rol operativo según la identidad. |

---

## CU02 – Gestionar Roles y Permisos de Acceso

**Actor:** Administrador (Admin)

**Prioridad:** Alta

### Descripción funcional

El Administrador configura las fronteras de seguridad del sistema definiendo los Roles de acceso (ej. "Admin", "Nutricionista", "Cliente Standard") y asociándoles los permisos granulares necesarios para consumir los endpoints del Backend.

### Flujo principal (mínimo viable)

1. **Listar roles del sistema** - Despliega todos los roles registrados en la tabla `ROL`, detallando Nombre, Descripción y si se encuentra `Activo`.
2. **Crear / Modificar un Rol** - Registro de un nuevo rol con Nombre único (ej. `ROLE_CLIENT`) y su descripción.
* Permite activar o desactivar un rol de forma lógica (`Activo = TRUE/FALSE`).
3. **Matriz de Permisos (Asignación)** - El backend lee todos los registros de la tabla `PERMISO`.
* El frontend renderiza una lista de verificación (checklist) donde el Administrador asocia qué permisos tiene un rol.
* Al guardar, el sistema limpia e inserta las nuevas relaciones en la tabla intermedia `ROL_PERMISO`.

### Tablas implicadas

| Tabla | Operación | Motivo |
| --- | --- | --- |
| `ROL` | CRUD | Gestión del catálogo de roles operativos del sistema. |
| `PERMISO` | Lectura | Catálogo estático de acciones del sistema (ej. `SCAN_IMAGE`, `EDIT_MED_RECORD`). |
| `ROL_PERMISO` | Inserción / Borrado | Tabla puente que define qué permisos componen a un Rol específico. |

### Conexión con Spring Boot y Seguridad

> ⚠️ **Nota Crítica de Desarrollo:** Los permisos registrados en la tabla `PERMISO` deben coincidir exactamente con las anotaciones de seguridad del backend (ej. `@PreAuthorize("hasAuthority('SCAN_IMAGE')")`) en los controladores de los módulos de `medico` y `alimento`.

---

## CU03 – Configurar Perfil y Datos Físicos

**Actor:** Todos los usuarios autenticados (Especial énfasis en el Cliente)

**Prioridad:** Media

### Descripción funcional

Cualquier actor con una sesión activa puede autogestionar su información personal. En el caso del Cliente, este caso de uso es vital, ya que le permite actualizar sus métricas corporales (`Peso` y `Altura`), esenciales para que el algoritmo del sistema calcule correctamente sus alertas nutricionales.

### Flujo principal (mínimo viable)

1. **Visualizar Perfil Propio** - El sistema recupera los datos del `USUARIO` a través de su token de sesión.
* Si el usuario posee el rol de cliente, realiza un *Join* con la tabla `CLIENTE` para traer datos biométricos y la ruta de su `FotoPerfil`.
2. **Actualizar Datos de Contacto y Personales** - Modificación de Teléfono, Sexo, Nombre y Apellido. El `Correo` no puede ser modificado por seguridad ya que funciona como el identificador único de inicio de sesión.
3. **Actualizar Historial Antropométrico (Solo Clientes)** - El Cliente ingresa su `Peso` (en kg) y su `Altura` (en metros).
* Modifica o ingresa su `FechaNacimiento` y `TipoSangre`. Estos campos guardados en la tabla `CLIENTE` afectarán los cálculos del módulo `medico`.
4. **Cambiar Contraseña de Acceso** - Solicita Contraseña Actual, Nueva Contraseña y Confirmación.
* El backend valida la contraseña actual usando el codificador (`BCryptPasswordEncoder` en Spring Boot). Si es válida, encripta la nueva contraseña y actualiza el campo `Password` en la tabla `USUARIO`.

### Funcionalidades extras

* **Gestión de Foto de Perfil:** Carga de un archivo de imagen desde el frontend, el cual se almacena en el servidor o un servicio en la nube, guardando un string con el URL directo en el campo `FotoPerfil` de la tabla `CLIENTE`.

### Tablas implicadas

| Tabla | Operación | Motivo |
| --- | --- | --- |
| `USUARIO` | Lectura y Actualización | Modificación de credenciales y datos de contacto propios. |
| `CLIENTE` | Lectura y Actualización | Modificación de métricas antropométricas personales (Peso, Altura, Foto). |

---

## CU04 – Gestionar Catálogo de Enfermedades

**Actor:** Administrador (Admin)

**Prioridad:** Alta

### Descripción funcional

El Administrador gestiona el catálogo global de enfermedades, patologías y dolencias del sistema. Este catálogo es la base que el algoritmo del sistema utilizará más adelante para cruzar los datos con los componentes de los alimentos.

### Flujo principal (mínimo viable)

1. **Listar catálogo de enfermedades** - El Administrador ve todas las enfermedades registradas en el sistema.
* Cuenta con filtros de búsqueda por: Nombre de la enfermedad y **Nivel de Riesgo (Bajo, Medio, Alto)**.


2. **Crear Enfermedad** - El Administrador ingresa: Nombre único de la enfermedad (ej. "Diabetes Tipo 2", "Gastritis Crónica", "Hipertensión"), Descripción detallada de la patología y selecciona el Nivel de Riesgo dentro de las opciones permitidas (`Bajo`, `Medio`, `Alto`).
* El sistema valida que el nombre no esté duplicado y guarda el registro en la tabla `ENFERMEDAD`.


3. **Editar Enfermedad** - Permite modificar la descripción o reajustar el nivel de riesgo global de la enfermedad en la tabla `ENFERMEDAD`. Los cambios impactarán inmediatamente en los análisis de compatibilidad de todos los usuarios.
4. **Eliminar Enfermedad** - Al eliminar una enfermedad, el sistema aplica un `ON DELETE CASCADE` (borrado en cascada), lo que significa que automáticamente se desvinculará de todos los clientes que la tenían seleccionada en la tabla `CLIENTE_ENFERMEDAD` para evitar datos huérfanos.

### Tablas implicadas

| Tabla | Operación | Motivo |
| --- | --- | --- |
| `ENFERMEDAD` | CRUD | Entidad principal para mantener el catálogo de patologías del sistema. |
| `CLIENTE_ENFERMEDAD` | Eliminación | Se limpian las relaciones por cascada si se borra una enfermedad base. |

---

## CU05 – Gestionar Historial Clínico Personal (Checklist de Dolencias)

**Actor:** Cliente

**Prioridad:** Muy Alta

### Descripción funcional

El Cliente gestiona las enfermedades o condiciones médicas que padece desde una sección dedicada en el Sidebar ("Mi Historial Clínico"). El sistema le presenta el catálogo completo en forma de lista con casillas de verificación (Checklist) para que el usuario pueda marcar o desmarcar sus dolencias de manera ágil.

### Flujo principal (mínimo viable)

1. **Visualizar Historial Clínico (Renderizado del Checklist)** - El Cliente ingresa a la opción "Historial Clínico" desde el Sidebar de la plataforma web.
* El backend realiza un proceso dual:
1. Lee todas las enfermedades disponibles en la tabla `ENFERMEDAD`.
2. Cruza esos datos con las filas existentes en `CLIENTE_ENFERMEDAD` que pertenezcan a su `IDCliente`.
* El frontend muestra la lista completa de enfermedades. Las que ya padece el cliente aparecen **marcadas (checked)** y las que no, aparecen desmarcadas.


2. **Vincular Nueva Enfermedad (Marcar Check)** - El Cliente marca la casilla de una enfermedad (ej. "Gastritis").
* Al hacer clic en guardar (o de forma automática al hacer check), el sistema inserta una nueva fila en la tabla intermedia `CLIENTE_ENFERMEDAD` guardando su `IDCliente` y el `IDEnfermedad`.
* El sistema registra de forma opcional o por defecto la `FechaDiagnostico` (puede ser la fecha actual del sistema si el usuario no la especifica) y deja un campo de texto abierto para `Observaciones` (ej. "Tomar medicación en ayunas").


3. **Desvincular Enfermedad (Desmarcar Check)** - El Cliente desmarca la casilla de una enfermedad que ya tenía registrada (por ejemplo, si se curó o la marcó por error).
* El sistema localiza la fila correspondiente en la tabla intermedia `CLIENTE_ENFERMEDAD` que una a ese `IDCliente` con ese `IDEnfermedad` y ejecuta un **borrado físico (DELETE)** de esa relación.


4. **Editar Detalles del Diagnóstico** - Al lado de cada enfermedad marcada, se habilita un pequeño botón de "Editar detalles". El usuario puede actualizar la `FechaDiagnostico` exacta o añadir/modificar las `Observaciones`. El sistema aplica un *Update* en `CLIENTE_ENFERMEDAD`.

### Funcionalidades extras / Flujo alterno (Onboarding post-registro)

* **Pantalla de Bienvenida (Onboarding):** Justo después de que el usuario se registra por primera vez (CU01), en lugar de mandarlo a la pantalla principal vacía, el sistema muestra una pantalla emergente (Modal) que dice: *"¡Bienvenido a NutriScan! Para empezar a proteger tu salud, selecciona si padeces alguna de estas condiciones"*. Esta pantalla carga exactamente este mismo Checklist del CU05 para agilizar la configuración inicial del perfil.

### Tablas implicadas

| Tabla | Operación | Motivo |
| --- | --- | --- |
| `ENFERMEDAD` | Lectura | Se consulta para listar todas las enfermedades que el Admin creó. |
| `CLIENTE_ENFERMEDAD` | Inserción, Actualización y Borrado | Se inserta al marcar el check, se elimina al desmarcarlo y se actualiza al añadir observaciones o fechas. |

---

### 💡 Nota técnica para el chico del Backend (Spring Boot)

Para implementar el Checklist de forma eficiente, el endpoint de guardado en el controlador de `medico` debería recibir una lista de IDs del frontend:

* `POST /api/medico/historial/actualizar` mandando un cuerpo JSON como: `[1, 3, 5]` (los IDs de las enfermedades que quedaron marcadas).
* El servicio de Spring Boot se encargará de comparar lo que viene con lo que ya está en la base de datos para saber qué registros insertar nuevos y cuáles eliminar de la tabla `CLIENTE_ENFERMEDAD`.