package cl.duoc.tienda.security;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Configuracion central de Spring Security con JWT y control de acceso por
 * roles (IE3.3.1).
 * Base URL del frontend: /api/v1 (definida en restClient.js como baseURL).
 *
 * Roles y permisos:
 * - ADMINISTRADOR : acceso total (usuarios, categorias, productos, ordenes,
 * mensajes).
 * - VENDEDOR : lectura de productos, ordenes y mensajes (sin modificar ni
 * comprar).
 * - CLIENTE : consulta del catalogo, creacion y consulta de sus propias
 * ordenes.
 * - PUBLICO : login, registro, catalogo de productos y envio de mensajes de
 * contacto.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                // Permite mostrar la consola H2 en iframe durante desarrollo
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth

                        // ===== PUBLICOS (login, registro, Swagger, H2, catalogo y contacto) =====
                        .requestMatchers(
                                "/api/v1/auth/login",
                                "/api/v1/auth/registro",
                                "/api/v1/auth/renovar", "/api/v1/auth/register"
                        ).permitAll()
                        .requestMatchers(
                                "/swagger-ui/**", "/swagger-ui.html",
                                "/v3/api-docs/**", "/h2-console/**"
                        ).permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v2/productos/stock-critico").hasAnyRole("ADMINISTRADOR", "VENDEDOR")
                        // Catalogo publico (visitantes ven productos sin JWT)
                        .requestMatchers(HttpMethod.GET, "/api/v1/productos/**", "/api/v2/productos/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/categorias/**").permitAll()
                        // Contacto: POST publico, GET y DELETE solo para ADMINISTRADOR
                        .requestMatchers(HttpMethod.POST, "/api/v1/mensajes").permitAll()

                        // ===== SOLO ADMINISTRADOR =====
                        .requestMatchers(HttpMethod.GET, "/api/v1/mensajes", "/api/v1/mensajes/**").hasRole("ADMINISTRADOR")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/mensajes/**").hasRole("ADMINISTRADOR")
                        .requestMatchers(HttpMethod.POST, "/api/v1/productos/**", "/api/v2/productos/**").hasRole("ADMINISTRADOR")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/productos/**", "/api/v2/productos/**").hasRole("ADMINISTRADOR")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/productos/**", "/api/v2/productos/**").hasRole("ADMINISTRADOR")
                        .requestMatchers(HttpMethod.POST, "/api/v1/categorias/**").hasRole("ADMINISTRADOR")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/categorias/**").hasRole("ADMINISTRADOR")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/categorias/**").hasRole("ADMINISTRADOR")
                        .requestMatchers("/api/v1/usuarios/**").hasRole("ADMINISTRADOR")

                        // ===== ADMINISTRADOR Y VENDEDOR =====
                        // Listado global de ordenes y stock critico
                        .requestMatchers(HttpMethod.GET, "/api/v1/boletas", "/api/v1/ordenes").hasAnyRole("ADMINISTRADOR", "VENDEDOR")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/boletas/**", "/api/v1/ordenes/**").hasRole("ADMINISTRADOR")

                        // ===== USUARIOS AUTENTICADOS (cualquier rol) =====
                        // Mis ordenes, detalle de orden propia y emision de nueva orden
                        .requestMatchers(HttpMethod.GET, "/api/v1/boletas/mis-boletas", "/api/v1/ordenes/mis-ordenes").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/v1/boletas/*", "/api/v1/ordenes/*").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/v1/boletas", "/api/v1/ordenes").hasAnyRole("CLIENTE", "ADMINISTRADOR")
                        .requestMatchers("/api/v1/auth/me").authenticated()

                        // Cualquier otra ruta requiere autenticacion
                        .anyRequest().authenticated()
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((req, res, e) -> {
                            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            res.setContentType("application/json;charset=UTF-8");
                            res.getWriter().write("{\"error\":\"Debes iniciar sesion para acceder a este recurso.\",\"status\":401}");
                        })
                        .accessDeniedHandler((req, res, e) -> {
                            res.setStatus(HttpServletResponse.SC_FORBIDDEN);
                            res.setContentType("application/json;charset=UTF-8");
                            res.getWriter().write("{\"error\":\"No tienes permisos suficientes para esta operacion.\",\"status\":403}");
                        })
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }
}
