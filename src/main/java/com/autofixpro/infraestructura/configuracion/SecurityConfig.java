package com.autofixpro.infraestructura.configuracion;

import com.autofixpro.infraestructura.adaptador.salida.seguridad.BCryptPasswordEncoderAdapter;
import com.autofixpro.infraestructura.adaptador.salida.seguridad.JwtAuthenticationFilter;
import com.autofixpro.infraestructura.adaptador.salida.seguridad.SecurityUserDetailsService;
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
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint((request, response, exception) -> {
                            response.setStatus(401); response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write("{\"status\":401,\"mensaje\":\"Inicie sesión para continuar\"}");
                        })
                        .accessDeniedHandler((request, response, exception) -> {
                            response.setStatus(403); response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write("{\"status\":403,\"mensaje\":\"Su rol no permite esta operación\"}");
                        }))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/api/v1/autenticacion/login", "/api/v1/autenticacion/registro",
                                "/api/v1/portal/**", "/api/v1/citas").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/portal/disponibilidad/**").permitAll()
                        .requestMatchers("/api/v1/autenticacion/perfil").authenticated()
                        .requestMatchers("/api/v1/autenticacion/usuarios").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/**").hasAnyRole("ADMIN", "JEFE_TALLER", "MECANICO", "CAJERO")
                        .requestMatchers(HttpMethod.POST, "/api/v1/clientes/**", "/api/v1/vehiculos/**", "/api/v1/ordenes-trabajo")
                                .hasAnyRole("ADMIN", "JEFE_TALLER", "CAJERO")
                        .requestMatchers(HttpMethod.POST, "/api/v1/ordenes-trabajo/*/entregar")
                                .hasAnyRole("ADMIN", "JEFE_TALLER", "CAJERO")
                        .requestMatchers("/api/v1/clientes/**", "/api/v1/vehiculos/**", "/api/v1/repuestos/**", "/api/v1/mecanicos/**")
                                .hasAnyRole("ADMIN", "JEFE_TALLER")
                        .requestMatchers("/api/v1/ordenes-trabajo/**").hasAnyRole("ADMIN", "JEFE_TALLER", "MECANICO")
                        .requestMatchers("/api/v1/citas/**").hasAnyRole("ADMIN", "JEFE_TALLER", "CAJERO")
                        .requestMatchers("/api/**").denyAll()
                        .requestMatchers("/h2-console/**").denyAll()
                        .requestMatchers("/", "/index.html", "/orden.html", "/style.css", "/app.js", "/js/**", "/css/**",
                                "/img/**", "/vendor/**", "/webfonts/**", "/favicon.ico", "/swagger-ui/**", "/swagger-ui.html",
                                "/api-docs/**", "/v3/api-docs/**", "/error").permitAll()
                        .anyRequest().denyAll())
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
        configuration.setAllowedOriginPatterns(List.of("http://localhost:8080", "http://127.0.0.1:8080"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept", "X-Requested-With"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
