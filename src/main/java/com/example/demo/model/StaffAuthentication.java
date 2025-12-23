package com.example.demo.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class StaffAuthentication {

	@Id
	private String staffId;
	private String email;
	private String password;
	private boolean isVerified;
	private boolean canLogin;
	private boolean isActive;
	private String role;
}
