package com.jwt.security.service;

import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.crypto.SecretKey;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.jwt.entity.User;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

	private String key = "920A6FFD41B6DA0BE3363734BDEB4B8A74DDDD8CF20022E13CE0769439798B9D53AB8779970BC0BC2759491C6E28BB40919325D1091BE06B015205C970DD1F39";
	
	public String generateToken(User user) {
          Map<String, Object>claims = new HashMap<>();
          
         return Jwts
        		 .builder()
        		 .claims()
        		 .add(claims)
        		 .subject(user.getUserName())
        		 .issuer("Simha")
        		 .issuedAt(new Date(System.currentTimeMillis()))
        		 .expiration(new Date(System.currentTimeMillis()+60*10*1000))
        		 .and()
        		 .signWith(getKey())
        		 .compact();
	}
	
	public SecretKey getKey() {
		byte[] keyBytes = Base64.getDecoder().decode(key);
		return Keys.hmacShaKeyFor(keyBytes);
	}

	public String extractUsername(String token) {
		Claims claims = getClaims(token);
		return claims.getSubject();
	}

	public boolean isTokenValid(String token, UserDetails userDetails) {
		
		return (isTokenExpired(token) && validateUserName(token,userDetails.getUsername()));
	}
	
	private boolean validateUserName(String token, String DbUserName) {
		String userName = extractUsername(token);
		return userName.equals(DbUserName);
	}
	
	private boolean isTokenExpired(String token) {
		Claims claims = getClaims(token);
		return claims.getExpiration().after(new Date(System.currentTimeMillis()));
	}
	
	private Claims getClaims(String token) {
	
		return Jwts.parser().verifyWith(getKey())
				.build()
				.parseSignedClaims(token)
				.getPayload();
	}

}
