package com.example.demo.model;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
public class OtpVerification 

{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long otpId;
    
	private String staffId;
	
	private String email;
	
	private String otp;
	
	private LocalDateTime expiryTime;
	
	private LocalDateTime createdAt ;
	
	
	
}
