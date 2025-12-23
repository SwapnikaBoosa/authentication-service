package com.example.demo.service;

import com.example.demo.dto.AdminLoginRequestDto;
import com.example.demo.dto.AdminLoginResponseDto;
import com.example.demo.dto.GetOtpRequestDto;
import com.example.demo.dto.GetOtpVerificationResponseDto;
import com.example.demo.dto.NotificationServiceEmailSentResponseDto;
import com.example.demo.dto.StaffSignUpRequestDto;
import com.example.demo.dto.StaffSignUpResponseDto;

public interface AuthenticationService 
{
	public AdminLoginResponseDto adminStaffLogin(AdminLoginRequestDto adminLoginRequestDto);
	
	public StaffSignUpResponseDto staffSignup(StaffSignUpRequestDto staffSignUpRequestDto);
	
	public NotificationServiceEmailSentResponseDto sendOtp(StaffSignUpResponseDto  staffSignUpResponseDto , NotificationServiceEmailSentResponseDto notificationServiceEmailSentResponseDto);
	
	public GetOtpVerificationResponseDto verifyOtp(GetOtpRequestDto getOtpRequestDto);
	
	
}
