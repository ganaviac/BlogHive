package com.blog.utils;

import java.util.Date;
import java.util.Map;

import javax.crypto.SecretKey;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.blog.exception.UserException;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
//In the context of JWT (JSON Web Token), a token is logically divided into three parts
//The header stores metadata about the token itself.
//The payload contains claims (data).
//The signature 
//How it is created
//Base64UrlEncode(header)
//+ "."
//+ Base64UrlEncode(payload)
//+ SECRET_KEY
//Then apply the algorithm mentioned in the header:
//
//HMACSHA256(
//  base64UrlHeader + "." + base64UrlPayload,
//  secretKey
//)
@Component
public class JwtUtil {
	
    private final SecretKey SECRET_KEY = Keys.hmacShaKeyFor("cgsdhjcvdfbvmbfgyuguyuydvbkfdbkjvbdkjfbvkjfdbvkjfd".getBytes());

    public String generateToken(String email ,Map<String, Object> tokenClaims) {
        Map<String, Object> claims = tokenClaims; //role
        return Jwts.builder() //encoding -for token build 
                .setClaims(claims) //to set claims
                .setSubject(email) //user credential //unique we can use phno also
                .setIssuedAt(new Date()) //to set token generated time
                .signWith(SECRET_KEY,SignatureAlgorithm.HS256 ) //general algorithm             
                .compact(); //binds data together then creates token, converts jwt into url safe string  
    }

    public String extractSubject(String token) { //to extract user from token 
    	String details=null;
    	try {
        	details = Jwts.parserBuilder() //decodes jwt token, verifies digital signature
            		.setSigningKey(SECRET_KEY) //same key passed here which is passed during encoding 
                    .build() //creates parser instance 
                    .parseClaimsJws(token)  //parses and validates the jwt token
                    .getBody() //claims-we cannot directly get subject first we need to get body then we need to extract subject
                    .getSubject(); //email
		} catch (Exception e) {
			throw new UserException("Invalid Token",HttpStatus.UNAUTHORIZED);
		} 
        
        return details;
    }
    
    public Map<String, Object> extractClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(SECRET_KEY)
                .build()
                .parseClaimsJws(token) 
                .getBody();  //to get claim -(role )
    }
     
   
}

