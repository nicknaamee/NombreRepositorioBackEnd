package cl.duoc.tienda.config;

import cl.duoc.tienda.entity.*;
import cl.duoc.tienda.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Inicializador de datos de prueba (IE3.1.1).
 * Productos alineados con semilla.js del nuevo frontend:
 * - FOC01 "Foto de foca" | Otros | $1000
 * - MEM01 "Leon salvando..." | Tarjetas| $990
 * - MEM02 "Perry" | Tarjetas| $500
 * - MEM03 "Kojima" | Tarjetas| $700
 * - MEM04 "Estrella del pop" | Tarjetas| $800
 * Categorias: Objetos, Papel, Otros, Tarjetas (Tarjetas es la nueva que usa el
 * frontend).
 * Usuarios de prueba con claves BCrypt:
 * admin@duoc.cl / admin123 (ADMINISTRADOR)
 * vendedor@duoc.cl / vend123 (VENDEDOR)
 * cliente@duoc.cl / clie123 (CLIENTE)
 */
@org.springframework.context.annotation.Profile("demo")
@Component
public class DataInitializer implements CommandLineRunner {

        private final UsuarioRepository usuarioRepository;
        private final CategoriaRepository categoriaRepository;
        private final ProductoRepository productoRepository;
        private final BoletaRepository boletaRepository;
        private final MensajeContactoRepository mensajeContactoRepository;
        private final PasswordEncoder passwordEncoder;

        public DataInitializer(
                        UsuarioRepository usuarioRepository,
                        CategoriaRepository categoriaRepository,
                        ProductoRepository productoRepository,
                        BoletaRepository boletaRepository,
                        MensajeContactoRepository mensajeContactoRepository,
                        PasswordEncoder passwordEncoder) {
                this.usuarioRepository = usuarioRepository;
                this.categoriaRepository = categoriaRepository;
                this.productoRepository = productoRepository;
                this.boletaRepository = boletaRepository;
                this.mensajeContactoRepository = mensajeContactoRepository;
                this.passwordEncoder = passwordEncoder;
        }

        @Override
        public void run(String... args) {
                if (usuarioRepository.count() > 0)
                        return;

                // 1. CATEGORIAS (alineadas con reglas.js: ["Objetos","Papel","Otros"] +
                // "Tarjetas" nuevo)
                Categoria objetos = save(new Categoria("Objetos", "Articulos y objetos de escritorio"));
                Categoria papel = save(new Categoria("Papel", "Hojas, libretas y papeleria"));
                Categoria otros = save(new Categoria("Otros", "Productos variados"));
                Categoria tarjetas = save(new Categoria("Tarjetas", "Memes y tarjetas divertidas"));

                // 2. PRODUCTOS – identicos a semilla.js del nuevo frontend
                Producto foca = prod("FOC01", "Foto de foca",
                                "La foca sonriente de la pagina.",
                                "1000", 4, 1, "img/foca.jpeg", otros);
                Producto mem1 = prod("MEM01", "Leon salvando el semestre",
                                "Para sobrevivir a las ultimas entregas.",
                                "990", 10, 2, "img/leon.webp", tarjetas);
                Producto mem2 = prod("MEM02", "Perry",
                                "Una reaccion para cualquier ocasion.",
                                "500", 10, 2, "img/ornitorrinco.webp", tarjetas);
                Producto mem3 = prod("MEM03", "Kojima",
                                "Para cuando toca pensar.",
                                "700", 10, 2, "img/pensativo.webp", tarjetas);
                prod("MEM04", "Estrella del pop",
                                "Una dosis de brillo.",
                                "800", 10, 2, "img/pop.webp", tarjetas);
                // Producto extra con stock critico para probar el panel
                prod("PAP02", "Libreta Kizazo",
                                "Libreta de apuntes con stock bajo para alerta.",
                                "2500", 1, 3, "", papel);

                // 3. USUARIOS con claves BCrypt
                crearUsuario("Administrador", "Kizazo", "190110222", "admin@duoc.cl", "admin123", Rol.ADMINISTRADOR);
                crearUsuario("Vendedor", "Demo", "184567892", "vendedor@duoc.cl", "vend123", Rol.VENDEDOR);
                Usuario cliente = crearUsuario("Cliente", "Prueba", "20123456K", "cliente@duoc.cl", "clie123",
                                Rol.CLIENTE);

                // 4. BOLETA de prueba inicial
                Boleta boleta = new Boleta();
                boleta.setFecha(LocalDateTime.now().minusHours(1));
                boleta.setUsuario(cliente);
                boleta.setPagoSimulado(true);

                DetalleBoleta d1 = detalle(foca, 1);
                DetalleBoleta d2 = detalle(mem1, 2);
                boleta.agregarDetalle(d1);
                boleta.agregarDetalle(d2);
                boleta.setTotal(
                                foca.getPrecio().multiply(BigDecimal.ONE)
                                                .add(mem1.getPrecio().multiply(new BigDecimal("2"))));
                boletaRepository.save(boleta);

                // 5. MENSAJE de contacto de prueba
                MensajeContacto msg = new MensajeContacto();
                msg.setFecha(LocalDateTime.now().minusMinutes(30));
                msg.setNombre("Alumno Test");
                msg.setEmail("alumno@duoc.cl");
                msg.setAsunto("Consulta sobre la tienda");
                msg.setMensaje("Hola, quiero saber mas sobre los productos disponibles.");
                mensajeContactoRepository.save(msg);
        }

        private Categoria save(Categoria c) {
                return categoriaRepository.save(c);
        }

        private Producto prod(String codigo, String nombre, String desc,
                        String precio, int stock, int critico,
                        String imagen, Categoria categoria) {
                Producto p = new Producto();
                p.setCodigo(codigo);
                p.setNombre(nombre);
                p.setDescripcion(desc);
                p.setPrecio(new BigDecimal(precio));
                p.setStock(stock);
                p.setCritico(critico);
                p.setImagen(imagen);
                p.setCategoria(categoria);
                return productoRepository.save(p);
        }

        private Usuario crearUsuario(String nombre, String apellidos, String run,
                        String email, String clavePlana, Rol rol) {
                Usuario u = new Usuario();
                u.setNombre(nombre);
                u.setApellidos(apellidos);
                u.setRun(run);
                u.setEmail(email);
                u.setPassword(passwordEncoder.encode(clavePlana));
                u.setRegion("Metropolitana de Santiago");
                u.setComuna("Santiago");
                u.setDireccion("Antonio Varas 666");
                u.setRol(rol);
                return usuarioRepository.save(u);
        }

        private DetalleBoleta detalle(Producto p, int cantidad) {
                DetalleBoleta d = new DetalleBoleta();
                d.setProducto(p);
                d.setCodigoProducto(p.getCodigo());
                d.setNombreProducto(p.getNombre());
                d.setCantidad(cantidad);
                d.setPrecioUnitario(p.getPrecio());
                return d;
        }
}
