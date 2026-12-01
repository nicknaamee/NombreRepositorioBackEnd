package cl.duoc.tienda;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas de integracion con MockMvc alineadas con el nuevo frontend
 * (NombreRepositorioVF-frontend_con_pruebas).
 *
 * Verifica:
 * 1. Catalogo publico en /api/v1/productos (5 productos iniciales de
 * semilla.js).
 * 2. Respuesta de login: { "token": "...", "usuario": { id, nombre, rol, email
 * } }.
 * 3. Registro publico siempre asigna rol "Cliente".
 * 4. Control de acceso por roles: VENDEDOR, CLIENTE y ADMINISTRADOR.
 * 5. Creacion transaccional de orden/boleta con descuento de stock.
 * 6. GET /api/v1/ordenes/mis-ordenes y GET /api/v1/mensajes (admin).
 * 7. POST /api/v1/mensajes (publico).
 */
@org.springframework.test.context.ActiveProfiles("demo")
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:pruebas;DB_CLOSE_DELAY=-1",
        "jwt.secret=Q2xhdmVTb2xvUGFyYVBydWViYXNBdXRvbWF0aXphZGFzMTIzNA=="
})
@AutoConfigureMockMvc
class TiendaBackendApplicationTests {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        // ===== UTILIDADES =====

        private String loginToken(String email, String password) throws Exception {
                String body = "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}";
                MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                                .contentType(MediaType.APPLICATION_JSON).content(body))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.token", not(emptyString())))
                                .andExpect(jsonPath("$.usuario.email", is(email)))
                                .andReturn();
                return objectMapper.readTree(res.getResponse().getContentAsString()).get("token").asText();
        }

        // ===== TEST 1: Catalogo publico v1 =====

        @Test
        void catalogoPublicoV1DevuelveProductosSinToken() throws Exception {
                mockMvc.perform(get("/api/v1/productos"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(5))))
                                // Verifica campos que usa FichaProducto.jsx: codigo, nombre, precio, stock,
                                // categoria, imagen
                                .andExpect(jsonPath("$[0].codigo", notNullValue()))
                                .andExpect(jsonPath("$[0].nombre", notNullValue()))
                                .andExpect(jsonPath("$[0].precio", notNullValue()))
                                .andExpect(jsonPath("$[0].stock", notNullValue()))
                                .andExpect(jsonPath("$[0].categoria", notNullValue()))
                                .andExpect(jsonPath("$[0].imagen", notNullValue()));
        }

        // ===== TEST 2: Catalogo publico v2 con filtro =====

        @Test
        void catalogoV2FiltraPorCategoria() throws Exception {
                mockMvc.perform(get("/api/v2/productos").param("categoria", "Tarjetas"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(4))))
                                .andExpect(jsonPath("$[0].categoriaDetalle.nombre", is("Tarjetas")))
                                .andExpect(jsonPath("$[0].disponible", notNullValue()))
                                .andExpect(jsonPath("$[0].stockCritico", notNullValue()));
        }

        // ===== TEST 3: Login retorna estructura { token, usuario } =====

        @Test
        void loginRetornaTokenYUsuarioAnidado() throws Exception {
                String body = "{\"email\":\"admin@duoc.cl\",\"password\":\"admin123\"}";
                mockMvc.perform(post("/api/v1/auth/login")
                                .contentType(MediaType.APPLICATION_JSON).content(body))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.token", not(emptyString())))
                                .andExpect(jsonPath("$.tipo", is("Bearer")))
                                .andExpect(jsonPath("$.usuario.email", is("admin@duoc.cl")))
                                .andExpect(jsonPath("$.usuario.nombre", is("Administrador")))
                                .andExpect(jsonPath("$.usuario.rol", is("Administrador")))
                                .andExpect(jsonPath("$.usuario.id", notNullValue()));
        }

        // ===== TEST 4: Registro publico asigna rol Cliente =====

        @Test
        void registroPublicoAsignaRolCliente() throws Exception {
                String payload = """
                                {
                                  "nombre": "Nuevo",
                                  "apellidos": "Estudiante",
                                  "run": "176543213",
                                  "email": "nuevo@gmail.com",
                                  "clave": "1234",
                                  "region": "Metropolitana de Santiago",
                                  "comuna": "Santiago",
                                  "direccion": "Los Militares 123"
                                }
                                """;
                mockMvc.perform(post("/api/v1/auth/registro")
                                .contentType(MediaType.APPLICATION_JSON).content(payload))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.token", not(emptyString())))
                                .andExpect(jsonPath("$.usuario.rol", is("Cliente")));
        }

        // ===== TEST 5: Control de acceso por roles =====

        @Test
        void controlDeRolesPorEndpoint() throws Exception {
                String tokenAdmin = loginToken("admin@duoc.cl", "admin123");
                String tokenVendedor = loginToken("vendedor@duoc.cl", "vend123");
                String tokenCliente = loginToken("cliente@duoc.cl", "clie123");

                // CLIENTE no puede listar usuarios
                mockMvc.perform(get("/api/v1/usuarios").header("Authorization", "Bearer " + tokenCliente))
                                .andExpect(status().isForbidden());

                // CLIENTE no puede crear productos
                mockMvc.perform(post("/api/v1/productos")
                                .header("Authorization", "Bearer " + tokenCliente)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"nombre\":\"Test\",\"precio\":100,\"stock\":1,\"categoria\":\"Tarjetas\"}"))
                                .andExpect(status().isForbidden());

                String stockCritico = "/api/v2/productos/stock-critico";
                mockMvc.perform(get(stockCritico)).andExpect(status().isUnauthorized());
                mockMvc.perform(get(stockCritico).header("Authorization", "Bearer " + tokenCliente))
                                .andExpect(status().isForbidden());

                // VENDEDOR puede listar ordenes y stock critico
                mockMvc.perform(get("/api/v1/ordenes").header("Authorization", "Bearer " + tokenVendedor))
                                .andExpect(status().isOk());
                mockMvc.perform(get("/api/v2/productos/stock-critico").header("Authorization",
                                "Bearer " + tokenVendedor))
                                .andExpect(status().isOk());

                // VENDEDOR no puede listar usuarios
                mockMvc.perform(get("/api/v1/usuarios").header("Authorization", "Bearer " + tokenVendedor))
                                .andExpect(status().isForbidden());

                // VENDEDOR no puede comprar (crear orden)
                mockMvc.perform(post("/api/v1/ordenes")
                                .header("Authorization", "Bearer " + tokenVendedor)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"lineas\":[{\"codigo\":\"FOC01\",\"cantidad\":1}]}"))
                                .andExpect(status().isForbidden());

                // ADMINISTRADOR puede listar usuarios
                mockMvc.perform(get("/api/v1/usuarios").header("Authorization", "Bearer " + tokenAdmin))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(3))));
        }

        // ===== TEST 6: Cliente crea orden y el stock desciende =====

        @Test
        void clienteCreaOrdenConDescuentoDeStock() throws Exception {
                String tokenCliente = loginToken("cliente@duoc.cl", "clie123");
                int stockInicial = stock("FOC01");
                String compraJson = """
                                {
                                  "lineas": [
                                    { "codigo": "FOC01", "cantidad": 1 },
                                    { "codigo": "MEM02", "cantidad": 2 }
                                  ],
                                  "pagoSimulado": true
                                }
                                """;
                mockMvc.perform(post("/api/v1/ordenes")
                                .header("Authorization", "Bearer " + tokenCliente)
                                .contentType(MediaType.APPLICATION_JSON).content(compraJson))
                                .andExpect(status().isCreated())
                                // total = 1000 + 2*500 = 2000
                                .andExpect(jsonPath("$.total", is(2000.0)))
                                .andExpect(jsonPath("$.cliente", is("Cliente")))
                                .andExpect(jsonPath("$.pagoSimulado", is(true)))
                                .andExpect(jsonPath("$.lineas", hasSize(2)))
                                // Verifica campos usados por Cuenta.jsx: l.codigo, l.nombre, l.precio,
                                // l.cantidad
                                .andExpect(jsonPath("$.lineas[0].codigo", notNullValue()))
                                .andExpect(jsonPath("$.lineas[0].nombre", notNullValue()))
                                .andExpect(jsonPath("$.lineas[0].precio", notNullValue()));

                org.junit.jupiter.api.Assertions.assertEquals(stockInicial - 1, stock("FOC01"));
                // Mis ordenes retorna la recien creada
                mockMvc.perform(get("/api/v1/ordenes/mis-ordenes").header("Authorization", "Bearer " + tokenCliente))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
        }

        // ===== TEST 7: Contacto publico y listado admin =====

        @Test
        void mensajeContactoPublicoYListadoAdmin() throws Exception {
                // POST es publico (FormularioContacto.jsx no envia token)
                String msg = """
                                {
                                  "nombre": "Alumno Prueba",
                                  "email": "alumno@duoc.cl",
                                  "asunto": "Consulta test",
                                  "mensaje": "Mensaje de prueba de integracion"
                                }
                                """;
                mockMvc.perform(post("/api/v1/mensajes")
                                .contentType(MediaType.APPLICATION_JSON).content(msg))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.id", notNullValue()))
                                .andExpect(jsonPath("$.asunto", is("Consulta test")));

                // Solo admin puede listar mensajes (Administracion.jsx)
                String tokenAdmin = loginToken("admin@duoc.cl", "admin123");
                mockMvc.perform(get("/api/v1/mensajes").header("Authorization", "Bearer " + tokenAdmin))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));

                // Cliente no puede listar mensajes
                String tokenCliente = loginToken("cliente@duoc.cl", "clie123");
                mockMvc.perform(get("/api/v1/mensajes").header("Authorization", "Bearer " + tokenCliente))
                                .andExpect(status().isForbidden());
        }
        private int stock(String codigo) throws Exception {
                String json = mockMvc.perform(get("/api/v1/productos/" + codigo)).andExpect(status().isOk())
                                .andReturn().getResponse().getContentAsString();
                return objectMapper.readTree(json).get("stock").asInt();
        }

        @Test
        void renovacionDeUnSoloUso() throws Exception {
                String login = mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                                .content("{\"email\":\"cliente@duoc.cl\",\"clave\":\"clie123\"}"))
                                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
                String anterior = objectMapper.readTree(login).get("tokenRenovacion").asText();
                String cuerpo = objectMapper.createObjectNode().put("tokenRenovacion", anterior).toString();
                String json = mockMvc.perform(post("/api/v1/auth/renovar").contentType(MediaType.APPLICATION_JSON)
                                .content(cuerpo)).andExpect(status().isOk())
                                .andExpect(jsonPath("$.tokenRenovacion", not(is(anterior))))
                                .andReturn().getResponse().getContentAsString();
                String nuevo = objectMapper.readTree(json).get("token").asText();
                mockMvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer " + nuevo))
                                .andExpect(status().isOk());
                mockMvc.perform(post("/api/v1/auth/renovar").contentType(MediaType.APPLICATION_JSON)
                                .content(cuerpo)).andExpect(status().isUnauthorized());
        }

        @Test
        void crudCategoriasYDocumentacion() throws Exception {
                String base = "/api/v1/categorias";
                String auth = "Bearer " + loginToken("admin@duoc.cl", "admin123");
                String creada = mockMvc.perform(post(base).header("Authorization", auth)
                                .contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"Temporal\"}"))
                                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
                String ruta = base + "/" + objectMapper.readTree(creada).get("id").asLong();
                mockMvc.perform(put(ruta).header("Authorization", auth).contentType(MediaType.APPLICATION_JSON)
                                .content("{\"nombre\":\"Actualizada\"}")).andExpect(status().isOk());
                mockMvc.perform(get(ruta)).andExpect(jsonPath("$.nombre", is("Actualizada")));
                mockMvc.perform(delete(ruta).header("Authorization", auth)).andExpect(status().isNoContent());
                mockMvc.perform(get(ruta)).andExpect(status().isNotFound());
                mockMvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                                .andExpect(jsonPath("$.paths['/api/v1/categorias'].post").exists())
                                .andExpect(jsonPath("$.paths['/api/v1/categorias/{id}'].put").exists())
                                .andExpect(jsonPath("$.paths['/api/v1/categorias/{id}'].delete").exists());
        }
}
