package com.example.examen.Seguridad;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
public class Seguridad {

    @Autowired
    private JwtFiltro jwtFiltro;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)

                .authorizeHttpRequests(auth -> auth

                        // Permite peticiones OPTIONS de Angular
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // Swagger libre
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**",
                                "/error"
                        ).permitAll()

                        // Auth público
                        .requestMatchers("/api/auth/registro").permitAll()
                        .requestMatchers("/api/auth/login").permitAll()

                        // Admin creado desde Swagger
                        .requestMatchers("/api/auth/registro-admin").permitAll()

                        // Usuarios: solo ADMIN
                        .requestMatchers(HttpMethod.GET, "/api/auth/usuarios/**").hasRole("ADMIN")

                        // Libros:
                        // ADMIN y ESTUDIANTE pueden ver libros, buscar y filtrar
                        .requestMatchers(HttpMethod.GET, "/api/libros/**").hasAnyRole("ADMIN", "ESTUDIANTE")

                        // Solo ADMIN puede registrar, editar y eliminar libros
                        .requestMatchers(HttpMethod.POST, "/api/libros/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/libros/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/libros/**").hasRole("ADMIN")

                        // Préstamos:
                        // Solo ESTUDIANTE puede solicitar/prestar un libro
                        .requestMatchers(HttpMethod.POST, "/api/prestamos/prestar").hasRole("ESTUDIANTE")

                        // Solo ESTUDIANTE puede solicitar devolución
                        .requestMatchers(HttpMethod.PUT, "/api/prestamos/solicitar-devolucion/**").hasRole("ESTUDIANTE")

                        // ESTUDIANTE puede ver sus préstamos y ADMIN también puede revisar
                        .requestMatchers(HttpMethod.GET, "/api/prestamos/estudiante/**").hasAnyRole("ADMIN", "ESTUDIANTE")

                        // Solo ADMIN puede ver todos los préstamos
                        .requestMatchers(HttpMethod.GET, "/api/prestamos").hasRole("ADMIN")

                        // Solo ADMIN puede ver préstamos por ID o estado
                        .requestMatchers(HttpMethod.GET, "/api/prestamos/**").hasRole("ADMIN")

                        // Solo ADMIN puede aceptar devolución
                        .requestMatchers(HttpMethod.PUT, "/api/prestamos/devolver/**").hasRole("ADMIN")

                        // Todo lo demás necesita estar autenticado
                        .anyRequest().authenticated()
                )

                .addFilterBefore(jwtFiltro, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOriginPatterns(List.of("*"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setExposedHeaders(List.of("Authorization"));
        config.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return source;
    }
}