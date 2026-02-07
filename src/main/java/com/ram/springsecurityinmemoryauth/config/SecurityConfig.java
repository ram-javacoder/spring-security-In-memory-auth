package com.ram.springsecurityinmemoryauth.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

	@Value("${app.security.user.username}")
	private String userName;

	@Value("${app.security.user.password}")
	private String userPassword;

	@Value("${app.security.admin.username}")
	private String adminName;

	@Value("${app.security.admin.password}")
	private String adminPassword;
	
	
	@Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
	
	@Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.ignoringRequestMatchers("/public"))
            .authorizeHttpRequests(auth -> auth
            	.requestMatchers("/public").permitAll()	
            	.requestMatchers("/admin/**").hasRole("ADMIN")
            	.requestMatchers("/welcome").hasAnyRole("USER","ADMIN")
                .anyRequest().authenticated()
            )
            .httpBasic(Customizer.withDefaults()); // Enable Basic Authentication

        return http.build();
    }
	
	@Bean
    public UserDetailsService userDetailsService() {

        UserDetails user = User.builder()
                .username(userName)
                .password(passwordEncoder().encode(userPassword))
                .roles("USER")
                .build();

        UserDetails admin = User.builder()
                .username(adminName)
                .password(passwordEncoder().encode(adminPassword))
                .roles("ADMIN")
                .build();

        return new InMemoryUserDetailsManager(user, admin);
    }
	
	
}
