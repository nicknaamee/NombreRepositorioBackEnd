package cl.duoc.tienda;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada principal de la aplicacion Spring Boot.
 * 
 * @SpringBootApplication habilita la configuracion automatica, el escaneo de
 *                        componentes en el paquete cl.duoc.tienda y la
 *                        configuracion de Spring Boot.
 */
@SpringBootApplication
public class TiendaBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(TiendaBackendApplication.class, args);
    }
}
