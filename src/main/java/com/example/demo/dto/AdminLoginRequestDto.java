package com.example.demo.dto;
import lombok.AllArgsConstructor;

import lombok.Data;

import lombok.NoArgsConstructor;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminLoginRequestDto
{
    private String staffId;

	private String password;

}



