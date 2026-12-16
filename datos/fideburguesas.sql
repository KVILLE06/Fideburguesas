CREATE DATABASE IF NOT EXISTS fideburguesas CHARACTER SET utf8mb4;
USE fideburguesas;

CREATE TABLE IF NOT EXISTS sucursales (
    id INT PRIMARY KEY,
    nombre TEXT NOT NULL,
    direccion TEXT NOT NULL,
    activa BOOLEAN NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS usuarios (
    id INT PRIMARY KEY,
    nombre_completo TEXT NOT NULL,
    nombre_usuario TEXT NOT NULL,
    contrasena_hash CHAR(64) NOT NULL,
    sal CHAR(36) NOT NULL,
    rol VARCHAR(16) NOT NULL,
    sucursal_id INT NOT NULL,
    activo BOOLEAN NOT NULL,
    FOREIGN KEY (sucursal_id) REFERENCES sucursales(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS articulos (
    id INT PRIMARY KEY,
    tipo VARCHAR(8) NOT NULL,
    nombre TEXT NOT NULL,
    precio_centimos INT NOT NULL,
    activo BOOLEAN NOT NULL,
    descripcion TEXT,
    categoria TEXT
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS componentes_combo (
    combo_id INT NOT NULL,
    posicion INT NOT NULL,
    producto_id INT NOT NULL,
    cantidad INT NOT NULL,
    PRIMARY KEY (combo_id, posicion),
    FOREIGN KEY (combo_id) REFERENCES articulos(id),
    FOREIGN KEY (producto_id) REFERENCES articulos(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS pedidos (
    id INT PRIMARY KEY,
    fecha_hora VARCHAR(40) NOT NULL,
    cliente TEXT NOT NULL,
    cajero_id INT NOT NULL,
    sucursal_id INT NOT NULL,
    estado VARCHAR(20) NOT NULL,
    siguiente_linea INT NOT NULL,
    FOREIGN KEY (cajero_id) REFERENCES usuarios(id),
    FOREIGN KEY (sucursal_id) REFERENCES sucursales(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS detalles_pedido (
    pedido_id INT NOT NULL,
    linea INT NOT NULL,
    articulo_id INT NOT NULL,
    nombre_articulo TEXT NOT NULL,
    precio_centimos INT NOT NULL,
    cantidad INT NOT NULL,
    observaciones TEXT NOT NULL,
    PRIMARY KEY (pedido_id, linea),
    FOREIGN KEY (pedido_id) REFERENCES pedidos(id),
    FOREIGN KEY (articulo_id) REFERENCES articulos(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS componentes_pedido (
    pedido_id INT NOT NULL,
    linea INT NOT NULL,
    posicion INT NOT NULL,
    producto_id INT NOT NULL,
    nombre_producto TEXT NOT NULL,
    cantidad_por_unidad INT NOT NULL,
    PRIMARY KEY (pedido_id, linea, posicion),
    FOREIGN KEY (pedido_id, linea) REFERENCES detalles_pedido(pedido_id, linea),
    FOREIGN KEY (producto_id) REFERENCES articulos(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS facturas (
    numero INT PRIMARY KEY,
    pedido_id INT NOT NULL UNIQUE,
    fecha_hora VARCHAR(40) NOT NULL,
    cliente TEXT NOT NULL,
    cajero TEXT NOT NULL,
    sucursal TEXT NOT NULL,
    desglose LONGTEXT NOT NULL,
    tasa_impuesto DOUBLE NOT NULL,
    subtotal_centimos INT NOT NULL,
    impuesto_centimos INT NOT NULL,
    total_centimos INT NOT NULL,
    recibido_centimos INT NOT NULL,
    vuelto_centimos INT NOT NULL,
    FOREIGN KEY (pedido_id) REFERENCES pedidos(id)
) ENGINE=InnoDB;