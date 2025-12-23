package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationServiceEmailSentResponseDto 
{

	private String status;
	
	private String staffId;
	
	private String message;
	
	
	
}
