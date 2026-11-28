package com.futbolscout.infraestructura.configuracion;

import com.futbolscout.infraestructura.adaptador.salida.seguridad.BCryptPasswordEncoderAdapter;
import com.futbolscout.infraestructura.adaptador.salida.seguridad.JwtAuthenticationFilter;
import com.futbolscout.infraestructura.adaptador.salida.seguridad.SecurityUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final SecurityUserDetailsService userDetailsService;
    private final BCryptPasswordEncoderAdapter passwordEncoderAdapter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthFilter,
                          SecurityUserDetailsService userDetailsService,
                          BCryptPasswordEncoderAdapter passwordEncoderAdapter) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.userDetailsService = userDetailsService;
        this.passwordEncoderAdapter = passwordEncoderAdapter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(AbstractHttpConfigurer::disable)
                .headers(headers -> headers.frameOptions(frame -> frame.disable()))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Modificación de vehículos: RESTRINGIDO EXCLUSIVAMENTE AL ROL ADMIN / JEFE_TALLER
                        .requestMatchers(HttpMethod.PUT, "/api/v1/vehiculos/**").hasAnyRole("ADMIN", "JEFE_TALLER", "ORGANIZADOR")

                        // Endpoints públicos de documentación y autenticación
                        .requestMatchers(
                                "/api/v1/autenticacion/**",
                                "/api/v1/clientes/**",
                                "/api/v1/vehiculos/**",
                                "/api/v1/mecanicos/**",
                                "/api/v1/repuestos/**",
                                "/api/v1/ordenes-trabajo/**",
                                "/api/v1/citas/**",
                                "/h2-console/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/api-docs/**",
                                "/v3/api-docs/**",
                                "/",
                                "/index.html",
                                "/static/**",
                                "/img/**",
                                "/vendor/**",
                                "/*.css",
                                "/*.js",
                                "/*.svg",
                                "/*.png",
                                "/*.jpg",
                                "/favicon.ico"
                        ).permitAll()

                        // Consultas públicas (tablas y listados generales)
                        .requestMatchers(HttpMethod.GET, "/api/v1/torneos/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/partidos/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/equipos/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/jugadores/**").permitAll()

                        // Gestión de Torneos y Fixture (Solo ORGANIZADOR)
                        .requestMatchers(HttpMethod.POST, "/api/v1/torneos/**").hasRole("ORGANIZADOR")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/torneos/**").hasRole("ORGANIZADOR")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/torneos/**").hasRole("ORGANIZADOR")

                        // Gestión de Partidos y Marcadores (ORGANIZADOR y ARBITRO)
                        .requestMatchers("/api/v1/partidos/**").hasAnyRole("ORGANIZADOR", "ARBITRO")

                        // Módulo de Visoría y Captación de Talentos (ORGANIZADOR y VISOR)
                        .requestMatchers("/api/v1/visoria/**").hasAnyRole("ORGANIZADOR", "VISOR")

                        // Cualquier otra petición debe estar autenticada
                        .anyRequest().authenticated()
                )
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoderAdapter.getPasswordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return passwordEncoderAdapter.getPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(List.of("*"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept", "X-Requested-With"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
