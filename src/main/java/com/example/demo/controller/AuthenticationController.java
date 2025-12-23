package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.AdminLoginRequestDto;
import com.example.demo.dto.AdminLoginResponseDto;
import com.example.demo.dto.GetOtpRequestDto;
import com.example.demo.dto.GetOtpVerificationResponseDto;
import com.example.demo.dto.NotificationServiceEmailSentResponseDto;
import com.example.demo.dto.StaffSignUpRequestDto;
import com.example.demo.dto.StaffSignUpResponseDto;
import com.example.demo.service.AuthenticationService;

@RequestMapping("/authentication")
@RestController
public class AuthenticationController {

	@Autowired
	AuthenticationService authenticationService;
	
	

	
	@PostMapping("/adminStaffLogin")
	public AdminLoginResponseDto adminStaffLogin(@RequestBody AdminLoginRequestDto adminLoginRequestDto)
	{
		return authenticationService.adminStaffLogin(adminLoginRequestDto);
	}
	
	@PostMapping("/staffSignUp")
	public StaffSignUpResponseDto staffSignup(@RequestBody StaffSignUpRequestDto staffSignUpRequestDto)
	{
		return authenticationService.staffSignup(staffSignUpRequestDto);
	}
	
	@PostMapping("/sendOtp")
	public NotificationServiceEmailSentResponseDto sendOtp(@RequestBody StaffSignUpResponseDto  staffSignUpResponseDto,NotificationServiceEmailSentResponseDto notificationServiceEmailSentResponseDto)
	{
		return authenticationService.sendOtp(staffSignUpResponseDto,notificationServiceEmailSentResponseDto);
		
	}
	
	@PostMapping("/verifyOtp")
	public GetOtpVerificationResponseDto verifyOtp(@RequestBody GetOtpRequestDto getOtpRequestDto)
	{
		return authenticationService.verifyOtp(getOtpRequestDto);
		
	}
	
	
	

}
