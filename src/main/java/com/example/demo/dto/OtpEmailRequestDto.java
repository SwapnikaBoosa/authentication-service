package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class OtpEmailRequestDto 
{

	private String staffId;
	
	private String email;
	
	private String otp;
	
	private String subject;
	
	private String message;
	
	
}
