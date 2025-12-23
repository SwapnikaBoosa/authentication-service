package com.example.demo.dto;


import lombok.AllArgsConstructor;

import lombok.Data;

import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor          
@AllArgsConstructor
public class AdminLoginResponseDto 
{
    private String status;
    
    private String message;
    
    private String email;
    
    private String token;

}

