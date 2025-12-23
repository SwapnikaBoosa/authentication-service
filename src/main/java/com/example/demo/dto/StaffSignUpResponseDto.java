package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StaffSignUpResponseDto 
{

	private String status;
	
	private String message;
	
	private String staffId;
	
	private String email;
	
}
