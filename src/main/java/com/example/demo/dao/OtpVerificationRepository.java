package com.example.demo.dao;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.OtpVerification;

public interface OtpVerificationRepository extends JpaRepository<OtpVerification,Long>
{

	public OtpVerification findByStaffId(String staffId);

}
