USE optica;
SET FOREIGN_KEY_CHECKS = 0; -- Deshabilita temporalmente la verificación de FKs para inserciones masivas

-- TABLAS DE LOOKUP
-- ----------------------------------------------------------------------------------------------------------------------
CREATE TABLE roles (
                       id_rol BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
                       nombre VARCHAR(60) NOT NULL UNIQUE,
                       descripcion TEXT
);

CREATE TABLE permisos (
                          id_permiso BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
                          codigo VARCHAR(80) NOT NULL UNIQUE,
                          nombre VARCHAR(120) NOT NULL,
                          descripcion TEXT
);

CREATE TABLE tipo_certificado (
                                  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
                                  tipo_certificado VARCHAR(60) NOT NULL UNIQUE,
                                  descripcion TEXT
);

CREATE TABLE estado_ot (
                           id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
                           estadoOt VARCHAR(60) NOT NULL UNIQUE,
                           descripcion TEXT
);

CREATE TABLE tipo_ot (
                         id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
                         tipoOt VARCHAR(60) NOT NULL UNIQUE,
                         descripcion TEXT
);

CREATE TABLE forma_pago (
                            id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
                            formaPago VARCHAR(60) NOT NULL UNIQUE,
                            descripcion TEXT
);

CREATE TABLE tipo_producto (
                               id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
                               tipoProducto VARCHAR(60) NOT NULL UNIQUE,
                               descripcion TEXT
);

CREATE TABLE categoria_producto (
                                    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
                                    categoriaProducto VARCHAR(60) NOT NULL UNIQUE,
                                    descripcion TEXT
);

CREATE TABLE material_lente (
                                id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
                                nombre VARCHAR(80) NOT NULL UNIQUE,
                                descripcion TEXT
);

CREATE TABLE tratamiento_lente (
                                   id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
                                   nombre VARCHAR(80) NOT NULL UNIQUE,
                                   descripcion TEXT
);

CREATE TABLE estado_cita (
                             id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
                             nombre VARCHAR(60) NOT NULL UNIQUE
);

CREATE TABLE tipo_prescripcion (
                                   id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
                                   nombre VARCHAR(60) NOT NULL UNIQUE
);

-- ENTIDADES PRINCIPALES
-- ----------------------------------------------------------------------------------------------------------------------
CREATE TABLE clientes (
                          id_cliente BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
                          cedula VARCHAR(20) UNIQUE,
                          nombres VARCHAR(100) NOT NULL,
                          apellidos VARCHAR(100),
                          fecha_nacimiento DATE,
                          telefono VARCHAR(50),
                          direccion TEXT,
                          correo VARCHAR(150),
                          fecha_registro TIMESTAMP NOT NULL DEFAULT now(),
                          estado BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE optometristas (
                               id_optometrista BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
                               nombres VARCHAR(100) NOT NULL,
                               apellidos VARCHAR(100),
                               especialidad VARCHAR(100),
                               telefono VARCHAR(50),
                               correo VARCHAR(150)
);

CREATE TABLE usuarios (
                          id_usuario BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
                          username VARCHAR(50) NOT NULL UNIQUE,
                          password_hash VARCHAR(255) NOT NULL,
                          nombre_completo VARCHAR(150) NOT NULL,
                          correo VARCHAR(150),
                          telefono VARCHAR(50),
                          estado BOOLEAN NOT NULL DEFAULT TRUE,
                          id_rol BIGINT UNSIGNED NOT NULL,
                          fecha_creacion TIMESTAMP NOT NULL DEFAULT now(),
                          FOREIGN KEY (id_rol) REFERENCES roles(id_rol)
);

-- RELACIONES
-- ----------------------------------------------------------------------------------------------------------------------
CREATE TABLE rol_permiso (
                             id_rol_permiso BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
                             id_rol BIGINT UNSIGNED NOT NULL,
                             id_permiso BIGINT UNSIGNED NOT NULL,
                             FOREIGN KEY (id_rol) REFERENCES roles(id_rol) ON DELETE CASCADE,
                             FOREIGN KEY (id_permiso) REFERENCES permisos(id_permiso) ON DELETE CASCADE
);

CREATE TABLE citas (
                       id_cita BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
                       id_cliente BIGINT UNSIGNED NOT NULL,
                       id_optometrista BIGINT UNSIGNED,
                       fecha_hora TIMESTAMP NOT NULL,
                       motivo TEXT,
                       id_estado BIGINT UNSIGNED,
                       fecha_creacion TIMESTAMP NOT NULL DEFAULT now(),
                       FOREIGN KEY (id_cliente) REFERENCES clientes(id_cliente),
                       FOREIGN KEY (id_optometrista) REFERENCES optometristas(id_optometrista),
                       FOREIGN KEY (id_estado) REFERENCES estado_cita(id)
);

CREATE TABLE productos (
                           id_producto BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
                           codigo VARCHAR(60) UNIQUE,
                           nombre VARCHAR(150) NOT NULL,
                           id_tipo_producto BIGINT UNSIGNED,
                           id_categoria BIGINT UNSIGNED,
                           descripcion TEXT,
                           precio NUMERIC(12,2) NOT NULL DEFAULT 0,
                           stock INT NOT NULL DEFAULT 0,
                           id_material BIGINT UNSIGNED,
                           id_tratamiento BIGINT UNSIGNED,
                           estado BOOLEAN NOT NULL DEFAULT TRUE,
                           FOREIGN KEY (id_tipo_producto) REFERENCES tipo_producto(id),
                           FOREIGN KEY (id_categoria) REFERENCES categoria_producto(id),
                           FOREIGN KEY (id_material) REFERENCES material_lente(id),
                           FOREIGN KEY (id_tratamiento) REFERENCES tratamiento_lente(id)
);

CREATE TABLE recibos (
                         id_recibo BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
                         id_cliente BIGINT UNSIGNED NOT NULL,
                         id_usuario BIGINT UNSIGNED,
                         fecha_emision TIMESTAMP NOT NULL DEFAULT now(),
                         total NUMERIC(12,2) NOT NULL,
                         abono NUMERIC(12,2) NOT NULL DEFAULT 0,
                         saldo NUMERIC(12,2) NOT NULL,
                         id_forma_pago BIGINT UNSIGNED,
                         estado VARCHAR(30),
                         FOREIGN KEY (id_cliente) REFERENCES clientes(id_cliente),
                         FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario),
                         FOREIGN KEY (id_forma_pago) REFERENCES forma_pago(id)
);

CREATE TABLE detalle_recibos (
                                 id_detalle BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
                                 id_recibo BIGINT UNSIGNED NOT NULL,
                                 id_producto BIGINT UNSIGNED NOT NULL,
                                 cantidad INT NOT NULL,
                                 precio_unitario NUMERIC(12,2) NOT NULL,
                                 subtotal NUMERIC(12,2) NOT NULL,
                                 FOREIGN KEY (id_recibo) REFERENCES recibos(id_recibo) ON DELETE CASCADE,
                                 FOREIGN KEY (id_producto) REFERENCES productos(id_producto)
);

CREATE TABLE ordenes_trabajo (
                                 id_orden BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
                                 numero_ot VARCHAR(60) UNIQUE,
                                 id_cliente BIGINT UNSIGNED NOT NULL,
                                 id_recibo BIGINT UNSIGNED,
                                 id_tecnico BIGINT UNSIGNED,
                                 fecha_ingreso TIMESTAMP NOT NULL DEFAULT now(),
                                 fecha_entrega TIMESTAMP,
                                 id_estado_ot BIGINT UNSIGNED,
                                 id_tipo_ot BIGINT UNSIGNED,
                                 observaciones TEXT,
                                 costo NUMERIC(12,2),
                                 FOREIGN KEY (id_cliente) REFERENCES clientes(id_cliente),
                                 FOREIGN KEY (id_recibo) REFERENCES recibos(id_recibo),
                                 FOREIGN KEY (id_tecnico) REFERENCES usuarios(id_usuario),
                                 FOREIGN KEY (id_estado_ot) REFERENCES estado_ot(id),
                                 FOREIGN KEY (id_tipo_ot) REFERENCES tipo_ot(id)
);

CREATE TABLE orden_producto (
                                id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
                                id_orden BIGINT UNSIGNED NOT NULL,
                                id_producto BIGINT UNSIGNED NOT NULL,
                                cantidad INT NOT NULL,
                                precio_unitario NUMERIC(12,2) NOT NULL,
                                FOREIGN KEY (id_orden) REFERENCES ordenes_trabajo(id_orden) ON DELETE CASCADE,
                                FOREIGN KEY (id_producto) REFERENCES productos(id_producto)
);

CREATE TABLE valoraciones_visuales (
                                       id_valoracion BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
                                       id_cliente BIGINT UNSIGNED NOT NULL,
                                       id_cita BIGINT UNSIGNED,
                                       id_optometrista BIGINT UNSIGNED,
                                       id_tipo_certificado BIGINT UNSIGNED,
                                       prescripcion_id BIGINT UNSIGNED, -- Se añadirá la FK al final
                                       observaciones TEXT,
                                       fecha_valoracion TIMESTAMP NOT NULL DEFAULT now(),
                                       FOREIGN KEY (id_cliente) REFERENCES clientes(id_cliente),
                                       FOREIGN KEY (id_cita) REFERENCES citas(id_cita),
                                       FOREIGN KEY (id_optometrista) REFERENCES optometristas(id_optometrista),
                                       FOREIGN KEY (id_tipo_certificado) REFERENCES tipo_certificado(id)
);

CREATE TABLE prescripciones (
                                id_prescripcion BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
                                id_valoracion BIGINT UNSIGNED NOT NULL,
                                sph_od NUMERIC(5,2),
                                cyl_od NUMERIC(5,2),
                                eje_od INTEGER,
                                sph_oi NUMERIC(5,2),
                                cyl_oi NUMERIC(5,2),
                                eje_oi INTEGER,
                                adicion NUMERIC(5,2),
                                tipo_prescripcion_id BIGINT UNSIGNED,
                                observaciones TEXT,
                                fecha_prescripcion TIMESTAMP NOT NULL DEFAULT now(),
                                id_optometrista BIGINT UNSIGNED,
                                FOREIGN KEY (id_valoracion) REFERENCES valoraciones_visuales(id_valoracion) ON DELETE CASCADE,
                                FOREIGN KEY (tipo_prescripcion_id) REFERENCES tipo_prescripcion(id),
                                FOREIGN KEY (id_optometrista) REFERENCES optometristas(id_optometrista)
);

CREATE TABLE auditoria (
                           id_auditoria BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
                           id_usuario BIGINT UNSIGNED,
                           accion VARCHAR(100),
                           modulo VARCHAR(50),
                           detalle TEXT,
                           fecha_hora TIMESTAMP NOT NULL DEFAULT now(),
                           FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario)
);

-- CORRECCIÓN: Agregar la Clave Foránea a valoraciones_visuales que apunta a prescripciones
ALTER TABLE valoraciones_visuales ADD FOREIGN KEY (prescripcion_id) REFERENCES prescripciones(id_prescripcion);

-- ÍNDICES
-- ----------------------------------------------------------------------------------------------------------------------
CREATE INDEX idx_usuarios_username ON usuarios(username);
CREATE INDEX idx_recibos_fecha ON recibos(fecha_emision);
CREATE INDEX idx_clientes_cedula ON clientes(cedula);
CREATE INDEX idx_productos_codigo ON productos(codigo);

-- INSERCIÓN DE DATOS INICIALES (LOOKUP)
-- ----------------------------------------------------------------------------------------------------------------------
-- roles
INSERT INTO roles (nombre, descripcion) VALUES
                                            ('ADMIN','Administrador del sistema: Acceso completo a todas las funcionalidades.'),
                                            ('OPTOMETRISTA','Personal clínico: Manejo de citas, valoraciones y prescripciones.'),
                                            ('VENTAS','Personal de ventas: Creación de recibos y órdenes de trabajo.'),
                                            ('LABORATORIO','Técnico de laboratorio: Manejo del inventario y órdenes de trabajo.');

-- permisos
INSERT INTO permisos (codigo, nombre) VALUES
                                          ('CREAR_RECIBO','Permite al usuario crear un nuevo recibo de venta.'),
                                          ('EDITAR_PRODUCTO','Permite al usuario modificar la información y el stock de productos.'),
                                          ('REGISTRAR_CITA','Permite al usuario agendar nuevas citas.'),
                                          ('GENERAR_OT','Permite al usuario generar y gestionar Órdenes de Trabajo.');

-- rol_permiso
INSERT INTO rol_permiso (id_rol, id_permiso) VALUES
                                                 (1,1), (1,2), (1,3), (1,4), -- ADMIN tiene todos los permisos
                                                 (2,3),                      -- OPTOMETRISTA solo registra citas
                                                 (3,1), (3,4),                -- VENTAS crea recibos y OT
                                                 (4,2), (4,4);                -- LABORATORIO edita productos y genera OT

-- tipo_certificado
INSERT INTO tipo_certificado (tipo_certificado, descripcion) VALUES
                                                                 ('CONDUCCION','Certificado para trámites de licencia de conducir.'),
                                                                 ('ESCOLAR','Certificado para requerimientos de centros educativos.'),
                                                                 ('SIMPLE','Certificado de agudeza visual simple.'),
                                                                 ('COMPLETO','Certificado de agudeza visual con historial y diagnóstico.'),
                                                                 ('SALUD_OCUPACIONAL','Certificado para entornos laborales.');

-- estado_ot
INSERT INTO estado_ot (estadoOt, descripcion) VALUES
                                                  ('PENDIENTE','La orden de trabajo ha sido creada, pero el trabajo no ha iniciado.'),
                                                  ('EN_PROCESO','La orden está siendo fabricada o reparada en el laboratorio.'),
                                                  ('LISTO','El trabajo está finalizado y listo para la entrega al cliente.'),
                                                  ('ENTREGADO','La orden ha sido retirada por el cliente.'),
                                                  ('CANCELADO','La orden de trabajo fue anulada.');

-- tipo_ot
INSERT INTO tipo_ot (tipoOt, descripcion) VALUES
                                              ('FABRICACION','Fabricación de lentes nuevos (montura y cristales).'),
                                              ('REPOSICION','Reemplazo de un producto o parte (solo cristal o montura).'),
                                              ('REPARACION','Arreglo o ajuste de una montura o lente dañado.'),
                                              ('GARANTIA','Trabajo realizado bajo la cobertura de garantía.');

-- forma_pago
INSERT INTO forma_pago (formaPago, descripcion) VALUES
                                                    ('EFECTIVO','Pago realizado en moneda física.'),
                                                    ('TARJETA_CREDITO','Pago realizado con tarjeta de crédito.'),
                                                    ('TARJETA_DEBITO','Pago realizado con tarjeta de débito.'),
                                                    ('TRANSFERENCIA','Pago realizado mediante transferencia bancaria.'),
                                                    ('PAGO_CONVENIO','Pago por convenio de la deuda total.'),
                                                    ('CREDITO_DIRECTO','Pago en cuotas de la deuda total.'),
                                                    ('ABONO','Pago parcial a la deuda total.'),
                                                    ('SALDO', 'Pago final a la deuda total');

-- tipo_producto
INSERT INTO tipo_producto (tipoProducto, descripcion) VALUES
                                                          ('PRODUCTO','Producto físico que se vende (montura, lente, accesorio).'),
                                                          ('SERVICIO','Servicio intangible (valoración, reparación, ajustes).');

-- categoria_producto
INSERT INTO categoria_producto (categoriaProducto, descripcion) VALUES
                                                                    ('ARMAZON','Monturas y armazones para lentes.'),
                                                                    ('LUNAS','Cristales y lentes oftálmicos.'),
                                                                    ('GAFAS_SOL','Gafas de sol no formuladas.'),
                                                                    ('ACCESORIOS','Estuches, paños, líquidos, etc.'),
                                                                    ('VALORACION_VISUAL','Servicio de examen de la vista.');

-- material_lente
INSERT INTO material_lente (nombre, descripcion) VALUES
                                                     ('CR-39_AR','Material orgánico estándar.'),
                                                     ('POLICARBONATO','Material resistente a impactos, ideal para niños y deportes.'),
                                                     ('ALTO_INDICE_1_67','Material delgado para altas graduaciones.'),
                                                     ('ALTO_INDICE_1_74','Material ultra-delgado para muy altas graduaciones.'),
                                                     ('POLARIZADO','Material especial para gafa.');

-- tratamiento_lente
INSERT INTO tratamiento_lente (nombre, descripcion) VALUES
                                                        ('ANTIRREFLEJO','Reduce reflejos para mejor visión nocturna y estética.'),
                                                        ('BLUE_BLOCK','Filtra la luz azul de dispositivos electrónicos.'),
                                                        ('Tinturado','Material estándar con color.'),
                                                        ('FOTOCROMATICO','Se oscurece con la exposición a la luz UV.'),
                                                        ('ENDURECIDO','Aumenta la resistencia de la superficie del lente a rayones.');

-- estado_cita
INSERT INTO estado_cita (nombre) VALUES
                                     ('PROGRAMADA'), ('ATENDIDA'), ('CANCELADA'), ('REAGENDADA');

-- tipo_prescripcion
INSERT INTO tipo_prescripcion (nombre) VALUES
                                           ('MONOFOCAL'), ('BIFOCAL'), ('MULTIFOCAL'), ('PRISMAS'), ('PROTECCION');


-- INSERCIÓN DE DATOS DE PRUEBA (ENTIDADES PRINCIPALES)
-- ----------------------------------------------------------------------------------------------------------------------

-- CLIENTES (Datos de prueba para la funcionalidad GET/POST)
INSERT INTO clientes (cedula, nombres, apellidos, fecha_nacimiento, telefono, direccion, correo, estado) VALUES
                                                                                                             ('1701234567', 'Ana Sofía', 'Pérez López', '1985-10-20', '0991234567', 'Av. 10 de Agosto y Colón', 'ana.perez@ejemplo.com', TRUE),
                                                                                                             ('0987654321', 'Juan Carlos', 'Zambrano Silva', '1992-05-15', '0987654321', 'Calle El Sol, Urb. Los Lirios', 'juan.zambrano@test.com', TRUE),
                                                                                                             ('1154321098', 'María Fernanda', 'Vásquez Mena', '2001-12-03', '0990123456', 'Sector San Blas, Casa 45', 'maria.vasquez@demo.com', TRUE);

-- OPTOMETRISTAS
INSERT INTO optometristas (nombres, apellidos, especialidad, telefono, correo) VALUES
    ('Dr. Luis', 'García Velez', 'Oftalmología Pediátrica', '0995551111', 'luis.garcia@optica.com');

-- USUARIOS
INSERT INTO usuarios (username, password_hash, nombre_completo, correo, telefono, estado, id_rol) VALUES
    ('admin', 'password_hash_seguro', 'Alejandra Admin', 'ale.admin@optica.com', '0998765432', TRUE, 1);

-- Habilita la verificación de FKs al finalizar la carga de tablas
SET FOREIGN_KEY_CHECKS = 1;