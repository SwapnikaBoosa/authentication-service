package com.example.demo.utility;
import io.jsonwebtoken.io.Encoders;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Autowired;

import com.example.demo.security.JwtService;

public class GenerateSecretKey 
{

	
    public static void main(String[] args) {
	        SecretKey key = Keys.secretKeyFor(io.jsonwebtoken.SignatureAlgorithm.HS256);
	        String base64Key = Encoders.BASE64.encode(key.getEncoded());
	        System.out.println("Your Base64 Secret Key: " + base64Key);
	     
	         
	    }
    
   
    
    
    
    
    
	}


