-- ======================================================================
-- NutriScan · Esquema de base de datos
-- Módulos ACCESO y CLÍNICO: alineados con las entidades JPA del backend.
-- (nombres de columnas en snake_case, igual que genera Hibernate)
-- Las tablas de ALIMENTARIO (Categoria, Producto, ...) aún no tienen
-- entidad en el backend; quedan como referencia.
-- ======================================================================

-- ============================
-- TABLA ROL
-- ============================
CREATE TABLE ROL (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(50) UNIQUE NOT NULL,
    descripcion VARCHAR(255),
    activo BOOLEAN NOT NULL DEFAULT TRUE
);

-- ============================
-- TABLA PERMISO
-- ============================
CREATE TABLE PERMISO (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(50) UNIQUE NOT NULL,
    descripcion VARCHAR(255)
);

-- ============================
-- TABLA INTERMEDIA: ROL_PERMISO (Con ID propio)
-- ============================
CREATE TABLE ROL_PERMISO (
    id SERIAL PRIMARY KEY,
    idrol INT REFERENCES ROL(id) ON DELETE CASCADE,
    idpermiso INT REFERENCES PERMISO(id) ON DELETE CASCADE,
    CONSTRAINT UQ_Rol_Permiso UNIQUE (idrol, idpermiso)
);

-- ============================
-- TABLA USUARIO (base; un usuario tiene UN rol vía idrol)
-- ============================
CREATE TABLE USUARIO (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL,
    apellido VARCHAR(50) NOT NULL,
    correo VARCHAR(150) UNIQUE,
    password_hash VARCHAR(150) UNIQUE,
    username VARCHAR(50) UNIQUE NOT NULL,
    telefono VARCHAR(20),
    sexo VARCHAR(1) NOT NULL CHECK (sexo IN ('M','F','O')),
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    foto_perfil VARCHAR(255),
    idrol INT REFERENCES ROL(id)
);

-- ============================
-- TABLA CLIENTE (extensión 1 a 1 de USUARIO)
-- ============================
CREATE TABLE CLIENTE (
    id SERIAL PRIMARY KEY,
    idusuario INT REFERENCES USUARIO(id) ON DELETE CASCADE,
    peso DOUBLE PRECISION,
    altura DOUBLE PRECISION,
    fecha_nacimiento TIMESTAMP,
    tipo_sangre VARCHAR(5),
    foto_perfil VARCHAR(255),
    CONSTRAINT UQ_Cliente_Usuario UNIQUE (idusuario)
);

-- ============================
-- TABLA ADMIN (extensión 1 a 1 de USUARIO)
-- ============================
CREATE TABLE ADMIN (
    id SERIAL PRIMARY KEY,
    idusuario INT REFERENCES USUARIO(id) ON DELETE CASCADE,
    cargo VARCHAR(50),
    fecha_ingreso TIMESTAMP,
    especialidad VARCHAR(100),
    CONSTRAINT UQ_Admin_Usuario UNIQUE (idusuario)
);

-- ============================
-- TABLA REFRESH_TOKEN (sesiones JWT)
-- ============================
CREATE TABLE REFRESH_TOKEN (
    id SERIAL PRIMARY KEY,
    token VARCHAR(512) NOT NULL UNIQUE,
    fecha_expiracion TIMESTAMP NOT NULL,
    revocado BOOLEAN NOT NULL DEFAULT FALSE,
    idusuario INT NOT NULL REFERENCES USUARIO(id) ON DELETE CASCADE
);

-- ============================
-- TABLA CODIGO_VERIFICACION (verificación por correo)
-- ============================
CREATE TABLE CODIGO_VERIFICACION (
    id SERIAL PRIMARY KEY,
    correo VARCHAR(150) NOT NULL,
    codigo VARCHAR(6) NOT NULL,
    fecha_expiracion TIMESTAMP NOT NULL,
    usado BOOLEAN NOT NULL DEFAULT FALSE
);

-- ============================
-- TABLA ENFERMEDAD
-- ============================
CREATE TABLE ENFERMEDAD (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    descripcion TEXT,
    nivel_riesgo VARCHAR(20) CHECK (nivel_riesgo IN ('Bajo','Medio','Alto'))
);

-- ============================
-- TABLA INTERMEDIA: CLIENTE_ENFERMEDAD (Con ID propio)
-- ============================
CREATE TABLE CLIENTE_ENFERMEDAD (
    id SERIAL PRIMARY KEY,
    idcliente INT NOT NULL REFERENCES CLIENTE(id) ON DELETE CASCADE,
    idenfermedad INT NOT NULL REFERENCES ENFERMEDAD(id) ON DELETE CASCADE,
    fecha_diagnostico DATE,
    observaciones TEXT,
    CONSTRAINT UQ_Cliente_Enfermedad UNIQUE (idcliente, idenfermedad)
);

-- ======================================================================
-- MÓDULO ALIMENTARIO (aún sin entidad en el backend — referencia)
-- ======================================================================

-- ============================
-- TABLA CATEGORIA
-- ============================
CREATE TABLE CATEGORIA (
    ID SERIAL PRIMARY KEY,
    Descripcion VARCHAR(100) NOT NULL
);

-- ============================
-- TABLA PRODUCTO
-- ============================
CREATE TABLE PRODUCTO (
    ID SERIAL PRIMARY KEY,
    Nombre VARCHAR(100) NOT NULL,
    Descripcion TEXT,
    Calorias NUMERIC(6,2),
    Grasas NUMERIC(6,2),
    Azucares NUMERIC(6,2),
    Sodio NUMERIC(6,2),
    Proteinas NUMERIC(6,2),
    Carbohidratos NUMERIC(6,2),
    Porcion VARCHAR(50),
    IDCategoria INT REFERENCES CATEGORIA(ID) ON DELETE SET NULL,
    Activo BOOLEAN DEFAULT TRUE
);

-- ============================
-- TABLA INTERMEDIA: ENFERMEDAD_PRODUCTO (Con ID propio)
-- ============================
CREATE TABLE ENFERMEDAD_PRODUCTO (
    ID SERIAL PRIMARY KEY,
    IDEnfermedad INT REFERENCES ENFERMEDAD(id) ON DELETE CASCADE,
    IDProducto INT REFERENCES PRODUCTO(ID) ON DELETE CASCADE,
    NivelCompatibilidad VARCHAR(20) CHECK (NivelCompatibilidad IN ('Recomendado','Riesgoso','NoApto')),
    CONSTRAINT UQ_Enfermedad_Producto UNIQUE (IDEnfermedad, IDProducto)
);

-- ============================
-- TABLA IMAGEN_PRODUCTO
-- ============================
CREATE TABLE IMAGEN_PRODUCTO (
    ID SERIAL PRIMARY KEY,
    IDProducto INT REFERENCES PRODUCTO(ID) ON DELETE CASCADE,
    RutaImagen VARCHAR(255) NOT NULL,
    FechaCarga DATE DEFAULT CURRENT_DATE,
    EtiquetaIA VARCHAR(100)
);
