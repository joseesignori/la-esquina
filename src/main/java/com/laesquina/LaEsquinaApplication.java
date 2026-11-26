package com.laesquina;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de la aplicación web de La Esquina.
 * Spring Boot levanta el servidor web embebido, la conexión a MySQL
 * y registra automáticamente los controladores, servicios y repositorios.
 */
@SpringBootApplication
public class LaEsquinaApplication {

    public static void main(String[] args) {
        SpringApplication.run(LaEsquinaApplication.class, args);
    }
}
