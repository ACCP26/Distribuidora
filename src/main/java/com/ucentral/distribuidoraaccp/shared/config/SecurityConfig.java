package com.ucentral.distribuidoraaccp.shared.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(authz -> authz
                        .requestMatchers("/css/**", "/js/**", "/login", "/logout").permitAll()
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")  // Asegurar que la URL sea /logout
                        .logoutSuccessUrl("/login?logout")  // Redirigir al login después del logout
                        .invalidateHttpSession(true)  // Invalidar la sesión
                        .deleteCookies("JSESSIONID")  // Eliminar cookies
                        .permitAll()
                )
                .csrf(csrf -> csrf.disable());  // Deshabilitar CSRF temporalmente para pruebas

        return http.build();
    }

    @Bean
    public InMemoryUserDetailsManager userDetailsService() {
        UserDetails central = User.withUsername("central")
                .password("{noop}password")
                .roles("CENTRAL")
                .build();

        UserDetails sucursalA = User.withUsername("sucursal-A")
                .password("{noop}password")
                .roles("SUCURSAL")
                .build();

        UserDetails sucursalB = User.withUsername("sucursal-B")
                .password("{noop}password")
                .roles("SUCURSAL")
                .build();

        UserDetails sucursalC = User.withUsername("sucursal-C")
                .password("{noop}password")
                .roles("SUCURSAL")
                .build();

        return new InMemoryUserDetailsManager(central, sucursalA, sucursalB, sucursalC);
    }
}
