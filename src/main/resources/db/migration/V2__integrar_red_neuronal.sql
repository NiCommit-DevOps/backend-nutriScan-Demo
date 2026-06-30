CREATE TABLE IF NOT EXISTS receta (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    descripcion TEXT,
    instrucciones TEXT NOT NULL,
    tiempo_preparacion INTEGER,
    dificultad VARCHAR(20) NOT NULL,
    imagen_url VARCHAR(255),
    valor_nutricional TEXT,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT ck_receta_dificultad
        CHECK (dificultad IN ('FACIL', 'MEDIO', 'AVANZADO'))
);

CREATE TABLE IF NOT EXISTS receta_producto (
    id BIGSERIAL PRIMARY KEY,
    idreceta BIGINT NOT NULL REFERENCES receta(id) ON DELETE CASCADE,
    idproducto BIGINT NOT NULL REFERENCES producto(id) ON DELETE CASCADE,
    cantidad NUMERIC(10, 2),
    unidad VARCHAR(30),
    CONSTRAINT uq_receta_producto UNIQUE (idreceta, idproducto)
);

CREATE TABLE IF NOT EXISTS historial_deteccion (
    id BIGSERIAL PRIMARY KEY,
    idcliente BIGINT NOT NULL REFERENCES cliente(id) ON DELETE CASCADE,
    idproducto BIGINT NOT NULL REFERENCES producto(id),
    etiqueta_detectada VARCHAR(150) NOT NULL,
    confianza NUMERIC(5, 2) NOT NULL,
    ruta_imagen VARCHAR(255),
    fecha TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_historial_deteccion_confianza
        CHECK (confianza BETWEEN 0 AND 100)
);

CREATE TABLE IF NOT EXISTS imagen_producto (
    id BIGSERIAL PRIMARY KEY,
    idproducto BIGINT NOT NULL REFERENCES producto(id) ON DELETE CASCADE,
    ruta_imagen VARCHAR(255) NOT NULL,
    etiqueta_ia VARCHAR(150),
    fecha_carga TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_receta_producto_producto
    ON receta_producto(idproducto);

CREATE INDEX IF NOT EXISTS idx_historial_deteccion_cliente_fecha
    ON historial_deteccion(idcliente, fecha DESC);

CREATE INDEX IF NOT EXISTS idx_imagen_producto_etiqueta_ia
    ON imagen_producto(LOWER(etiqueta_ia));
