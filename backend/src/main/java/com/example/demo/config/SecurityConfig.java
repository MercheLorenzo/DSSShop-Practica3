package com.example.demo.config;

import org.springframework.core.annotation.Order;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Bean
	public PasswordEncoder passwordEncoder() {
	    return new BCryptPasswordEncoder();
	}
	 
    @Bean
    public AccessDeniedHandler accessDeniedHandler() {
        return (request, response, accessDeniedException) -> {
            response.sendRedirect("/acceso-denegado");
        };
    }
    
    // Configuracion de seguridad 
    @Bean
    @Order(2)
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            .authorizeHttpRequests(auth -> auth
                .dispatcherTypeMatchers(jakarta.servlet.DispatcherType.ERROR).permitAll()

            	// /cart/** publico, /cart, /cart/add/1, /cart/remove/1
            	// son accesibles sin autenticacion
            		
                // Pagina de inicio y carrito publicos
                //.requestMatchers("/", "/cart/**").permitAll()
            	.requestMatchers("/", "/cart").permitAll()
            	.requestMatchers(HttpMethod.POST, "/cart/add/**").permitAll()
           		.requestMatchers(HttpMethod.POST, "/cart/remove/**").permitAll()
           		.requestMatchers(HttpMethod.POST, "/cart/clear").permitAll()
                .requestMatchers("/acceso-denegado").permitAll()

                // Solo GET /products es publico
                // Esto permite GET /products sin iniciar sesion,
                // cualquier usuario puede consultar los productos
                .requestMatchers(HttpMethod.GET, "/products").permitAll()
                
                // PERO NO PONGO .requestMatchers("/products/**").permitAll() porque
                // eso permitiria acceder sin autenticacion a
                // /products/add, /products/edit/1, /products/save, /products/delete/1
                // y esto NO SE PUEDE HACER (lo dice el guion)
                
                // Gestion de productos requiere autenticacion
                .requestMatchers("/products/add").hasRole("ADMIN")
                .requestMatchers("/products/edit/**").hasRole("ADMIN")
                .requestMatchers("/products/save").hasRole("ADMIN")
                .requestMatchers("/products/delete/**").hasRole("ADMIN")

                // Cualquier ruta /admin/... requiere el rol ADMIN
                
                // Administración requiere rol ADMIN
                .requestMatchers("/admin/**").hasRole("ADMIN")

                // Consola H2 para desarrollo
                

                .requestMatchers("/login", "/css/**", "/js/**", "/images/**").permitAll()

                // Cualquier otra peticion requiere autenticacion
                .anyRequest().authenticated()
            )

            // Login
            .formLogin(form -> form
                .loginPage("/login")
                //.defaultSuccessUrl("/products", true)
                // antes tenia esto pero me llevaba siempre a /products,
                // por ejemplo, si quiero editar sin estar autenticado,
                // luego entro como admin, me lleva a /products,
                // pero deberia llevarme a editar, entonces he quitado esta lineaa
                // para que asi me lleve a la pagina que estaba intentando acceder
                .permitAll()
            )

            // Logout
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            )

            // CSRF
            

            // Permitir H2 dentro de un frame
            .headers(headers -> headers
                .frameOptions(frame -> frame.sameOrigin())
            )
            
            .exceptionHandling(exception -> exception
                .accessDeniedHandler(accessDeniedHandler())
            );

        return http.build();
    }
    
}