package com.example.demo.dao;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.StaffAuthentication;

public interface AuthenticationRepository extends JpaRepository<StaffAuthentication,String>
{
	public StaffAuthentication findByStaffId(String staffId);
}
