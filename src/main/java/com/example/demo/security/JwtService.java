package com.example.demo.security;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtService {

	@Value("${jwt.expiration}")
	private long jwtExpiration;

	@Value("${jwt.secret}")
	private String secretKeyBase64;

	@Value("${jwt.internal.secret}")
	private String internalSecretKeyBase64;
	
	//Extract username (staffId or serviceName) from token
	
	public String extractUsername(String token, boolean isInternal) {
	    try 
	    {
	        System.out.println(" [JwtService] Extracting claims using " + (isInternal ? "internal" : "external") + " secret...");
	        final Claims claims = extractAllClaims(token, isInternal);
	        System.out.println("[JwtService] Claims extracted: " + claims);
	        return claims.getSubject(); // ✅ FIXED — directly return subject instead of using undefined claimsResolver
	    } catch (Exception e) {
	        System.out.println("[JwtService] Failed to extract claims: " + e.getMessage());
	        throw e;
	    }
	}
	
	// Extract any specific claim from token
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver, boolean isInternal) {
        final Claims claims = extractAllClaims(token, isInternal);
        return claimsResolver.apply(claims);
    }

    // Generate token with only username
    public String generateToken(String username) {
        return generateToken(new HashMap<>(), username);
    }
    
  //Generate token with only username +role
    public String generateToken(String username, String role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", role);  //add the role claim
        return buildToken(claims, username, jwtExpiration);
    }

    // Generate token with extra claims
    public String generateToken(Map<String, Object> extraClaims, String username) {
        return buildToken(extraClaims, username, jwtExpiration);
    }

    // Generate internal token (for inter-service calls)
    public String generateInternalToken(String serviceName) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("authority", "INTERNAL_SERVICE");
        return buildToken(claims, serviceName, jwtExpiration, true);
    }

    // Build token for normal users
    private String buildToken(Map<String, Object> extraClaims, String username, long expiration) {
        return Jwts.builder()
                .claims(extraClaims)
                .subject(username)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSignInKey(false))
                .compact();
    }

    // Build token for internal service-to-service communication
    private String buildToken(Map<String, Object> extraClaims, String username, long expiration, boolean isInternal) {
        return Jwts.builder()
                .claims(extraClaims)
                .subject(username)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSignInKey(isInternal))
                .compact();
    }

    // Validate token - check username and expiry
    public boolean isTokenValid(String token, String username) {
        final String usernameFromToken = extractUsername(token, false);
        return (usernameFromToken.equals(username)) && !isTokenExpired(token);
    }

    public boolean isTokenValid(String token, boolean isInternal) {
        final String username = extractUsername(token, isInternal);
        if (isInternal) {
            String authority = extractClaim(token, claims -> (String) claims.get("authority"), true);
            return "INTERNAL_SERVICE".equals(authority) && !isTokenExpired(token, true);
        }
        return (username != null && !isTokenExpired(token, false));
    }

    // Check if token expired
    private boolean isTokenExpired(String token) {
        return extractExpiration(token, false).before(new Date());
    }

    private boolean isTokenExpired(String token, boolean isInternal) {
        return extractExpiration(token, isInternal).before(new Date());
    }

    // Extract token expiration date
    private Date extractExpiration(String token, boolean isInternal) {
        return extractClaim(token, Claims::getExpiration, isInternal);
    }

    // Extract all claims (payload part of JWT)
    private Claims extractAllClaims(String token, boolean isInternal) {
       try
       {
    	return Jwts.parser()
                .verifyWith(getSignInKey(isInternal))
                .build()
                .parseSignedClaims(token)
                .getPayload();
       }
       catch(Exception e)
       {
    	System.out.println("[JwtService] Primary key verification failed — trying with the other key...");
        return Jwts.parser()
                .verifyWith(getSignInKey(!isInternal))  // switch to opposite key
                .build()
                .parseSignedClaims(token)
                .getPayload();
       }
      
       
    }

    // Get secret signing key from Base64 encoded string
    private SecretKey getSignInKey(boolean isInternal) {
        byte[] keyBytes;
        if (isInternal) {
        	System.out.println("[JwtService] Using internal secret key...");
            keyBytes = Decoders.BASE64.decode(internalSecretKeyBase64);
        } else {
        	System.out.println("[JwtService] Using external secret key...");
            keyBytes = Decoders.BASE64.decode(secretKeyBase64);
        }
        return Keys.hmacShaKeyFor(keyBytes);
    }
}

