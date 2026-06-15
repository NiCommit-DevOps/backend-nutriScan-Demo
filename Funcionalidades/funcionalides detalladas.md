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

Entramos a la funcionalidad estrella de **NutriScan**: el catálogo de alimentos, las reglas de compatibilidad médica y el soporte para el reconocimiento de imágenes.

Aquí la lógica tiene un cruce vital: el **Administrador** alimenta los productos y dicta qué tan peligrosos o seguros son para cada enfermedad, mientras que el sistema (en el futuro endpoint de la IA) usará la tabla `IMAGEN_PRODUCTO` para identificar qué está escaneando el usuario.

Considerando esto, he estructurado los Casos de Uso detallados para el paquete `alimento`:

---

## CU06 – Gestionar Catálogo de Productos y Macronutrientes

**Actor:** Administrador (Admin)

**Prioridad:** Alta

### Descripción funcional

El Administrador gestiona el inventario global de productos alimenticios del sistema, registrando sus detalles comerciales, su categorización y, de manera crítica, su tabla de información nutricional por porción (macronutrientes y micronutrientes clave).

### Flujo principal (mínimo viable)

1. **Listar catálogo de productos** - El Administrador visualiza todos los alimentos registrados.
* Incluye paginación y filtros avanzados por: Nombre del producto, Categoría (`IDCategoria`) y Estado (`Activo`).

2. **Crear Alimento / Producto** - El Administrador ingresa los datos generales: Nombre (ej. "Coca-Cola Zero 500ml", "Galletas de Avena Integrales"), Descripción y Porción sugerida (ej. "1 unidad", "100g").
* El Administrador digita la ficha nutricional obligatoria (valores numéricos): `Calorias`, `Grasas`, `Azucares`, `Sodio`, `Proteinas` y `Carbohidratos`.
* Selecciona la categoría correspondiente de una lista desplegable que lee la tabla `CATEGORIA`.
* El sistema valida los datos (que los valores nutricionales no sean negativos) e inserta la fila en `PRODUCTO` con `Activo = TRUE`.

3. **Editar Ficha Nutricional** - Permite corregir o actualizar cualquier métrica o descripción del producto. Las actualizaciones se reflejan en tiempo real cuando un usuario escanee dicho alimento.
4. **Desactivación Lógica** - El Administrador puede marcar un producto como inactivo (`Activo = FALSE`). Esto oculta el alimento del buscador general del cliente, pero no rompe el historial de los productos ya procesados previamente.

### Tablas implicadas

| Tabla | Operación | Motivo |
| --- | --- | --- |
| `PRODUCTO` | CRUD | Entidad principal donde se aloja la información nutricional base. |
| `CATEGORIA` | Lectura | Proporciona el catálogo de clasificación (ej. Bebidas, Snacks, Lácteos). |

---

## CU07 – Configurar Matriz de Compatibilidad Médica (Reglas de Alerta)

**Actor:** Administrador (Admin)

**Prioridad:** Muy Alta

### Descripción funcional

El Administrador cruza el catálogo de enfermedades con el catálogo de productos alimenticios. Esta tabla es el pilar del sistema: define explícitamente si un producto específico es seguro o peligroso para una condición médica en particular, alimentando las advertencias automatizadas que verá el cliente.

### Flujo principal (mínimo viable)

1. **Visualizar Matriz de Compatibilidad por Producto** - El Administrador selecciona un producto específico (ej. "Chocolate para Diabéticos").
* El sistema muestra un listado de todas las enfermedades del sistema (`ENFERMEDAD`) y el nivel de restricción actual asignado a ese producto en la tabla `ENFERMEDAD_PRODUCTO`.

2. **Asignar / Modificar Nivel de Compatibilidad** - Para cada enfermedad de la lista, el Administrador selecciona mediante un control (como un *Dropdown* o botones de opción) una de las tres etiquetas estrictas permitidas:
* `Recomendado`: Alimento altamente benéfico o diseñado para la patología.
* `Riesgoso`: Alimento que debe consumirse con extrema moderación.
* `NoApto`: Alimento prohibido o dañino para la patología (ej. "Mermelada tradicional" -> No Apto para "Diabetes").

* El sistema verifica si ya existía la relación (`UQ_Enfermedad_Producto`):
* Si ya existía, aplica un *UPDATE* modificando la columna `NivelCompatibilidad`.
* Si no existía, aplica un *INSERT* vinculando `IDEnfermedad` con `IDProducto`.

3. **Eliminar Restricción Específica** - Si una enfermedad ya no requiere una regla estricta sobre el producto, el Administrador remueve la asociación, ejecutando un *DELETE* físico sobre la fila correspondiente en `ENFERMEDAD_PRODUCTO`.

### Tablas implicadas

| Tabla | Operación | Motivo |
| --- | --- | --- |
| `ENFERMEDAD_PRODUCTO` | Inserción, Actualización y Borrado | Registra el dictamen de salud para cada combinación de dolencia y alimento. |
| `PRODUCTO` / `ENFERMEDAD` | Lectura | Proporcionan los IDs de las entidades que se van a conectar. |

---

## CU08 – Gestionar Galería de Imágenes para Entrenamiento de IA

**Actor:** Administrador (Admin)

**Prioridad:** Alta

### Descripción funcional

El Administrador carga y etiqueta múltiples fotografías digitales de un mismo producto alimenticio. Este repositorio multimedia sirve directamente para "alimentar" y entrenar la red neuronal de visión computacional, permitiéndole aprender a reconocer el empaque o la forma del alimento desde diferentes ángulos o iluminaciones.

### Flujo principal (mínimo viable)

1. **Listar Galería Multimedia de un Producto** - Al inspeccionar un alimento, el Administrador visualiza una cuadrícula de imágenes asociadas a este en la tabla `IMAGEN_PRODUCTO`.
2. **Cargar Nueva Imagen de Producto** - El Administrador sube un archivo de imagen (PNG, JPG) desde su computadora.
* El Backend de Spring Boot procesa el archivo, lo almacena en el servidor (o storage en la nube) y genera la dirección web única.
* El Administrador opcionalmente digita una `EtiquetaIA` (ej. "coca_cola_front", "coca_cola_angle_45") que servirá como identificador técnico para el set de datos de la red neuronal.
* El sistema guarda el registro en `IMAGEN_PRODUCTO` vinculándolo al `IDProducto` y asignando la fecha de carga actual.
3. **Eliminar Imagen del Dataset** - El Administrador puede eliminar una fotografía si es borrosa o de mala calidad.
* El sistema borra el archivo físico del almacenamiento y ejecuta un *DELETE* en la tabla `IMAGEN_PRODUCTO`.

### Tablas implicadas

| Tabla | Operación | Motivo |
| --- | --- | --- |
| `IMAGEN_PRODUCTO` | CRUD | Almacena las rutas de los archivos de imagen y las etiquetas asignadas para el modelo de IA. |
| `PRODUCTO` | Lectura | Vincula de manera estricta a qué alimento pertenece la foto cargada. |

---