package com.jwt.config;

import java.io.IOException;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.jwt.security.service.JwtService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter{
	
	@Autowired
	private JwtService jwtService;
	
	@Autowired
	private UserDetailsService userDetailsService;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		try {
			String authHeader = request.getHeader("Authorization");
			
			
			if(Objects.isNull(authHeader) || !authHeader.startsWith("Bearer")) {
				filterChain.doFilter(request, response);
				return;
			}
			
			String token = authHeader.substring(7);
	         
			String userName = jwtService.extractUsername(token);
			
			Authentication authentication = new SecurityContextHolder().getContext().getAuthentication();
			
			if(Objects.nonNull(userName) && Objects.isNull(authentication)) {
				
				UserDetails userDetails = userDetailsService.loadUserByUsername(userName);
				
				if(jwtService.isTokenValid(token,userDetails)) {
					UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
							                                                     userDetails,null,userDetails.getAuthorities());
					
					authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
					
					SecurityContextHolder.getContext().setAuthentication(authenticationToken);
				}
			}
			
			filterChain.doFilter(request, response);
		}catch(Exception e) {
			
		}
    }
    
}
