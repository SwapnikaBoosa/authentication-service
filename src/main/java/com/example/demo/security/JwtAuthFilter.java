package com.example.demo.security;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.stereotype.Component;

import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.annotation.PostConstruct;

import jakarta.servlet.FilterChain;

import jakarta.servlet.ServletException;

import jakarta.servlet.http.HttpServletRequest;

import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

	@Autowired
	private JwtService jwtService;

	@Autowired
	private SecurityUserDetailsService userDetailsService;
	String username;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
	        throws ServletException, IOException {

		final String authHeader = request.getHeader("Authorization");

		final String token;
		
		 System.out.println("[JwtFilter] Incoming request URI: " + request.getRequestURI());
		if (authHeader == null || !authHeader.startsWith("Bearer ")) 
		{
			System.out.println("[JwtFilter] No Bearer token found, continuing filter chain...");
			filterChain.doFilter(request, response);
			return;
		}

		token = authHeader.substring(7);
		
		System.out.println("[JwtFilter] Incoming request URI: " + request.getRequestURI());
        System.out.println(" [JwtFilter] Extracted token: " + token.substring(0, Math.min(30, token.length())) + "...");

		
		boolean isInternal = isInternalToken(token);
		
		System.out.println("[JwtFilter] Token type detected: " + (isInternal ? "INTERNAL" : "EXTERNAL"));
		
		try {
			username = jwtService.extractUsername(token, isInternal);
			
			System.out.println(" [JwtFilter] Extracted username: " + username);
			
			if (username != null && SecurityContextHolder.getContext().getAuthentication() == null)
			{
				UserDetails userDetails = userDetailsService.loadUserByUsername(username);
				
				System.out.println("[JwtFilter] UserDetails loaded: " + userDetails.getUsername());
				if (isInternal)
		
				{ 
					 System.out.println("[JwtFilter] Building authentication for INTERNAL token...");
					// For internal tokens, just set authority directly
					
					UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(userDetails,
					        null, userDetails.getAuthorities());
					
					SecurityContextHolder.getContext().setAuthentication(authToken);
					System.out.println(" [JwtFilter] INTERNAL token authentication set successfully.");
				} 
				else 
				{ 
					System.out.println(" [JwtFilter] Validating EXTERNAL token...");
					// For normal staff tokens
					if (jwtService.isTokenValid(token, userDetails.getUsername())) {
						System.out.println(" [JwtFilter] EXTERNAL token is valid!");
						UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
						        userDetails, null, userDetails.getAuthorities());
						SecurityContextHolder.getContext().setAuthentication(authToken);
						 System.out.println("[JwtFilter] Authentication successfully set for user: " + userDetails.getUsername());
					}
					else
					{
						System.out.println("[JwtFilter] EXTERNAL token validation failed!");
					}
				}
			}
			else
			{
				 System.out.println(" [JwtFilter] Username is null or already authenticated.");
			}
		} catch (Exception ex) {
			System.out.println("JWT filter error: " + ex.getMessage());
		}
		filterChain.doFilter(request, response);
	} // Helper method to detect internal tokens

	private boolean isInternalToken(String token) {
		try {
			String authority = jwtService.extractClaim(token, claims -> (String) claims.get("authority"), false);
			System.out.println("[JwtFilter] Authority claim value: " + authority);
			return "INTERNAL_SERVICE".equals(authority);
		} catch (Exception e) {
			 System.out.println("[JwtFilter] Failed to extract authority claim: " + e.getMessage());
			return false;
		}

	}

	@PostConstruct
	public void print() {
		System.out.println("username name :" + username);
	}

}