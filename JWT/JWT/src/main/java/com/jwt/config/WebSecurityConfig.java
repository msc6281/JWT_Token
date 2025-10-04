package com.jwt.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class WebSecurityConfig {
	
	@Autowired
	private UserDetailsService userDetailsService; //inbuilt Spingboot service
	
	@Autowired
	private JwtAuthenticationFilter jwtAuthenticationFilter;

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
		
		httpSecurity
		          .csrf(csrf ->csrf.disable())
		         // .csrf(Customizer.withDefaults())
		          .authorizeHttpRequests(request -> {
		        	  request.requestMatchers("/h2-console/**").permitAll();
		        	  request.requestMatchers("*/register","*/login").permitAll();
		        	  request.anyRequest().authenticated();
		        	})
		          .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
		          .formLogin(Customizer.withDefaults())
		          .httpBasic(Customizer.withDefaults())
		          .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
		
		return httpSecurity.build();	
	}
	
	/*@Bean
	public UserDetailsService userDetailsService() {
		//{noop} -->it is used for password encoder is not required
		UserDetails simha = User.withUsername("simha")
				                      .password("{noop}janu")
				                      .roles("ADMIN")
				                      .build();
		
		UserDetails janu = User.withUsername("janu")
						                .password("{noop}simha")
						                .roles("USER")
						                .build();
		
		return new InMemoryUserDetailsManager(simha,janu);
		
	}*/
	
	
	@Bean
	@SuppressWarnings("deprecation") // NoOpPasswordEncoder and DaoAuthenticationProvider constructor are deprecated
	public AuthenticationProvider authenticationProvider() {
	    DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
	    provider.setUserDetailsService(userDetailsService);
	    provider.setPasswordEncoder(passwordEncoder()); // <-- Plain text passwords
	    return provider;
	}
	


	
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder(14);
	}

	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
		return configuration.getAuthenticationManager();
		
	}
	
}
