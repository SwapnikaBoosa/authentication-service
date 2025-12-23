package com.example.demo.dto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StaffDetailsResponseDto {

    private String staffId;

    private String firstName;

    private String lastName;

    private String email;
    
    private String role;

    private boolean canLogin;

    private boolean isActive;
    
    private boolean isVerified; //authentication table rest from staffDetails table

}
