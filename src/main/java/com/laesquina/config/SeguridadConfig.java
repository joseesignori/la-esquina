package com.laesquina.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

/**
 * Seguridad de la API: sesión en el servidor, roles y claves con BCrypt.
 *
 * <ul>
 *   <li>PROPIETARIO: todas las funciones.</li>
 *   <li>VENDEDOR: registrar ventas, consultar el stock y ver alertas y reporte.</li>
 * </ul>
 *
 * Solo la ruta /api/** está protegida; los archivos de la aplicación Angular
 * se entregan sin sesión y es la propia API la que responde 401 o 403.
 */
@Configuration
@EnableWebSecurity
public class SeguridadConfig {

    @Bean
    public SecurityFilterChain cadenaDeFiltros(HttpSecurity http) throws Exception {
        http
            // CSRF con cookie legible por Angular (cabecera X-XSRF-TOKEN)
            .csrf(csrf -> csrf
                .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
            .addFilterAfter(new CsrfCookieFiltro(), BasicAuthenticationFilter.class)
            .authorizeHttpRequests(reglas -> reglas
                .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/logout").permitAll()
                // Funciones exclusivas del propietario (tabla 5 del documento)
                .requestMatchers("/api/entradas/**", "/api/ajustes/**", "/api/movimientos/**",
                        "/api/categorias/**", "/api/proveedores/**").hasRole("PROPIETARIO")
                .requestMatchers(HttpMethod.POST, "/api/productos/**").hasRole("PROPIETARIO")
                .requestMatchers(HttpMethod.PUT, "/api/productos/**").hasRole("PROPIETARIO")
                .requestMatchers("/api/**").authenticated()
                // Archivos del front Angular y sus rutas
                .anyRequest().permitAll())
            .exceptionHandling(excepciones -> excepciones
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                .accessDeniedHandler((peticion, respuesta, e) -> respuesta.setStatus(HttpStatus.FORBIDDEN.value())));
        return http.build();
    }

    /** Gestor de autenticación que usa nuestro proveedor (clave BCrypt). */
    @Bean
    public AuthenticationManager gestorAutenticacion(ProveedorAutenticacion proveedor) {
        return new ProviderManager(proveedor);
    }

    /** Codificador de claves: las claves se guardan como hash BCrypt. */
    @Bean
    public PasswordEncoder codificadorDeClaves() {
        return new BCryptPasswordEncoder();
    }
}
