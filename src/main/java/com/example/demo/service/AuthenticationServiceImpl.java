package com.example.demo.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.ZoneId;

import org.springframework.beans.BeanUtils;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.http.HttpEntity;

import org.springframework.http.HttpHeaders;

import org.springframework.http.HttpMethod;

import org.springframework.http.ResponseEntity;

import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Service;

import org.springframework.web.client.RestTemplate;

import com.example.demo.dao.AuthenticationRepository;
import com.example.demo.dao.OtpVerificationRepository;
import com.example.demo.dto.AdminLoginRequestDto;

import com.example.demo.dto.AdminLoginResponseDto;
import com.example.demo.dto.GetOtpRequestDto;
import com.example.demo.dto.GetOtpVerificationResponseDto;
import com.example.demo.dto.NotificationServiceEmailSentResponseDto;
import com.example.demo.dto.OtpEmailRequestDto;
import com.example.demo.dto.StaffDetailsResponseDto;

import com.example.demo.dto.StaffSignUpRequestDto;
import com.example.demo.dto.StaffSignUpResponseDto;
import com.example.demo.model.OtpVerification;
import com.example.demo.model.StaffAuthentication;

import com.example.demo.security.JwtService;


import jakarta.transaction.Transactional;

@Service
public class AuthenticationServiceImpl implements AuthenticationService {
	@Autowired
	private RestTemplate restTemplate;

	@Autowired
	private JwtService jwtService;

	@Autowired
	private AuthenticationRepository authenticationRepository;
	

	
	@Autowired
	private OtpVerificationRepository otpVerificationRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	String internalToken;

	@Transactional
	@Override
	public AdminLoginResponseDto adminStaffLogin(AdminLoginRequestDto adminLoginRequestDto) 
	{
		AdminLoginResponseDto adminLoginResponseDto = new AdminLoginResponseDto();

		String staffServiceUrlToGetId = "http://localhost:8081/staff/internal/ViewStaffDetailsById/"
		        + adminLoginRequestDto.getStaffId();
		try {
			// Generate temporary token for internal service call
			
			internalToken = jwtService.generateInternalToken("AUTHENTICATION-SERVICE");

			HttpHeaders headers = new HttpHeaders();

			headers.set("Authorization", "Bearer " + internalToken);

			HttpEntity<Void> entity = new HttpEntity<>(headers);

			ResponseEntity<StaffDetailsResponseDto> response = restTemplate.exchange(staffServiceUrlToGetId,
			        HttpMethod.GET, entity, StaffDetailsResponseDto.class);

			if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null)
			{
				StaffDetailsResponseDto staffDetailsResponseDto = response.getBody();
                System.out.println("adminLoginRequestDtoStaffId:"+adminLoginRequestDto.getStaffId());
				
                StaffAuthentication authenticationDetails = authenticationRepository.findByStaffId(adminLoginRequestDto.getStaffId());
				
				System.out.println("authenDetails:"+authenticationDetails);
			    if(authenticationDetails.isVerified())
				{
					staffDetailsResponseDto.setVerified(true);
					
				}
			    else
			    {
			    	staffDetailsResponseDto.setVerified(false);
			    }
				
			    boolean passwordCheck = passwordEncoder.matches(adminLoginRequestDto.getPassword(), authenticationDetails.getPassword());
				
				if (staffDetailsResponseDto.getStaffId().equals(adminLoginRequestDto.getStaffId()) && passwordCheck==true) 
				{
				 
					if(!staffDetailsResponseDto.isVerified())
				  {
					 
					  
					  adminLoginResponseDto.setStatus("Failed");

					  adminLoginResponseDto.setMessage("SignUp First!!");
					  
					  return adminLoginResponseDto;
				  }
				  
					
					
					String finaltoken = jwtService.generateToken(staffDetailsResponseDto.getStaffId(),staffDetailsResponseDto.getRole());

					adminLoginResponseDto.setStatus("Success");

					adminLoginResponseDto.setMessage("Logged in Successfully!!");

					adminLoginResponseDto.setEmail(staffDetailsResponseDto.getEmail());

					adminLoginResponseDto.setToken(finaltoken);

					StaffAuthentication staffAuthentication = new StaffAuthentication();

					staffAuthentication.setStaffId(staffDetailsResponseDto.getStaffId());
					
					staffAuthentication.setEmail(staffDetailsResponseDto.getEmail());

					String encodedPassword = passwordEncoder.encode(adminLoginRequestDto.getPassword());

					staffAuthentication.setPassword(encodedPassword);
					
					//staffAuthentication.setVerified(true);
					
					staffAuthentication.setActive(true);
					
					staffAuthentication.setRole(staffDetailsResponseDto.getRole());
					
					BeanUtils.copyProperties(staffDetailsResponseDto, staffAuthentication);

					//save to database
					
					authenticationRepository.save(staffAuthentication);

					return adminLoginResponseDto;

				} 
				else
				{
					adminLoginResponseDto.setStatus("Failed");

					adminLoginResponseDto.setMessage("no staff id found!!");

				}

			}

		} 
		catch (Exception e) 
		{
			e.printStackTrace();
			
			adminLoginResponseDto.setStatus("Failed");
			
			adminLoginResponseDto.setMessage("Error contacting Staff Service: " + e.getMessage());
		}
		
		return adminLoginResponseDto;

	}

	

	public StaffSignUpResponseDto staffSignup(StaffSignUpRequestDto staffSignUpRequestDto) 
	{
		StaffSignUpResponseDto staffSignUpResponseDto =new StaffSignUpResponseDto();
		
		
		
		// @GetMapping("/internal/ViewStaffDetailsById/{staffId}")
		
		String staffServiceUrlToGetId = "http://localhost:8081/staff/internal/ViewStaffDetailsById/"
		        + staffSignUpRequestDto.getStaffId();

		if (!staffSignUpRequestDto.getConfirmPassword().equals(staffSignUpRequestDto.getPassword())) 
		{
			staffSignUpResponseDto.setStatus("Failed");
			staffSignUpResponseDto.setMessage("your password and confirm passwords do not match!!");
			
			return staffSignUpResponseDto;
		}

		try {
			// Generate JWT token using staffId as username
			
			String token = jwtService.generateInternalToken("AUTHENTICATION-SERVICE");

			HttpHeaders headers = new HttpHeaders();

			headers.set("Authorization", "Bearer " + token);

			// HttpEntity means -json+header ,we are telling i dont have body(so void) but i
			// have just header
			HttpEntity<Void> entity = new HttpEntity<>(headers);

			// Call StaffService with token header
			ResponseEntity<StaffDetailsResponseDto> response = restTemplate.exchange(staffServiceUrlToGetId,
			        HttpMethod.GET, entity, StaffDetailsResponseDto.class);

			// process the response

			if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null)
			{
				StaffDetailsResponseDto staffDetailsResponseDto = response.getBody();
				
				System.out.println(staffDetailsResponseDto);
				
			    StaffAuthentication authenticationDetails = authenticationRepository.findByStaffId(staffSignUpRequestDto.getStaffId());
				
				  
			    
				if (!staffDetailsResponseDto.isCanLogin()) 
				{
					
					staffSignUpResponseDto.setStatus("Failed");
					staffSignUpResponseDto.setMessage("You are not allowed to SignUp/Login");
					staffSignUpResponseDto.setStaffId(staffDetailsResponseDto.getStaffId());
					staffSignUpResponseDto.setEmail(staffDetailsResponseDto.getEmail());
					
					return staffSignUpResponseDto;
				}
				
				

				if (!staffDetailsResponseDto.isActive())
				{
					staffSignUpResponseDto.setStatus("Failed");
					staffSignUpResponseDto.setMessage("you have already resigned please contact Admin!!");
					staffSignUpResponseDto.setStaffId(staffDetailsResponseDto.getStaffId());
					staffSignUpResponseDto.setEmail(staffDetailsResponseDto.getEmail());
					
					
					return staffSignUpResponseDto;
				}
				
				
				if(staffDetailsResponseDto.isVerified())
				{
					staffSignUpResponseDto.setStatus("Failed");
					staffSignUpResponseDto.setMessage("you signedUp already!! please login!!");
					staffSignUpResponseDto.setStaffId(staffDetailsResponseDto.getStaffId());
					staffSignUpResponseDto.setEmail(staffDetailsResponseDto.getEmail());
					return staffSignUpResponseDto;
				}
				

				StaffAuthentication staffAuthentication = new StaffAuthentication();

				// saving to authenticationDetails_db
				
				String staffId = staffDetailsResponseDto.getStaffId();
				staffAuthentication.setStaffId(staffId);
				staffAuthentication.setCanLogin(true);
				staffAuthentication.setEmail(staffDetailsResponseDto.getEmail());
				staffAuthentication.setActive(true);
				//staffAuthentication.setVerified(false);
				String encodedPassword = passwordEncoder.encode(staffSignUpRequestDto.getPassword());
				staffAuthentication.setPassword(encodedPassword);
				staffAuthentication.setRole(staffDetailsResponseDto.getRole());
				
				// saved to db
				authenticationRepository.save(staffAuthentication);
				
				staffSignUpResponseDto.setStatus("Success");
				staffSignUpResponseDto.setMessage("Signed Up Successfully!!");
				staffSignUpResponseDto.setStaffId(staffDetailsResponseDto.getStaffId());
				staffSignUpResponseDto.setEmail(staffDetailsResponseDto.getEmail());
				
				
				
				return staffSignUpResponseDto;
				
			} 
			else 
			{
				staffSignUpResponseDto.setStatus("Failed");
				staffSignUpResponseDto.setMessage("staff not found!!");
				
				return staffSignUpResponseDto;
			}
		} catch (Exception e) 
		{
			staffSignUpResponseDto.setStatus("Failed");
			staffSignUpResponseDto.setMessage(" Error while connecting to StaffService: " + e.getMessage());
			
		}
		return staffSignUpResponseDto;
		
	}	
	
	
	public NotificationServiceEmailSentResponseDto sendOtp(StaffSignUpResponseDto  staffSignUpResponseDto ,NotificationServiceEmailSentResponseDto notificationServiceEmailSentResponseDto)
	{
		//staffId after successfull signUp
		String email = staffSignUpResponseDto.getEmail();
		String staffId = staffSignUpResponseDto.getStaffId();
		
		//System.out.println("emailDto"+email);
		System.out.println("staffIdDto"+staffId);
		
		//generated otp
		String otp = generateOtp( );
		String encodedOtp =passwordEncoder.encode(otp);
		
		
		OtpVerification otpVerification= otpVerificationRepository.findByStaffId(staffId);
	
		
		if(otpVerification!=null)
	{
			
			//already sent otp to staff once so override otp
			System.out.println("entered into staffId already exist");
			
			String newOtp = generateOtp();
			String encodedNewPassword = passwordEncoder.encode(newOtp);
			otpVerification.setOtp(encodedNewPassword);
			otpVerification.setCreatedAt(LocalDateTime.now());
			otpVerification.setExpiryTime(LocalDateTime.now().plusMinutes(5));
			otpVerificationRepository.save(otpVerification);
			
			
			return sendEmail(staffSignUpResponseDto , notificationServiceEmailSentResponseDto,newOtp);
		}
		
		else
		{
		
		//saving hashedOtp to db
		
			OtpVerification verification =new OtpVerification();
			
			verification.setStaffId(staffId);
			verification.setEmail(email);
			verification.setOtp(encodedOtp);
			verification.setExpiryTime(LocalDateTime.now().plusMinutes(5));
			verification.setCreatedAt(LocalDateTime.now());
		otpVerificationRepository.save(verification);
		
		//sending otp to email via notification service
		
		return sendEmail(staffSignUpResponseDto ,notificationServiceEmailSentResponseDto,otp);
		}	
		
		
	}
	
	public NotificationServiceEmailSentResponseDto sendEmail(StaffSignUpResponseDto  staffSignUpResponseDto ,NotificationServiceEmailSentResponseDto notificationServiceEmailSentResponseDto,String otp)
	{
		//sending otp to email via notification service
		
				OtpEmailRequestDto otpEmailRequestDto =new OtpEmailRequestDto();
				
				otpEmailRequestDto.setStaffId(staffSignUpResponseDto.getStaffId());
				otpEmailRequestDto.setEmail(staffSignUpResponseDto.getEmail());
				otpEmailRequestDto.setOtp(otp);
				otpEmailRequestDto.setSubject("Your Otp for Account Verification");
				otpEmailRequestDto.setMessage("Your Otp :"+ otp +" .It will expire in 5 minutes");
				
				notificationServiceEmailSentResponseDto =new NotificationServiceEmailSentResponseDto();
				try 
				{

				String notificationUrl="http://localhost:8083/notification/sendOtpEmail";
				
				String internalToken= jwtService.generateInternalToken("AUTHENTICATION-SERVICE");
				
				HttpHeaders httpHeaders =new HttpHeaders();
				
				httpHeaders.set("Authorization", "Bearer "+internalToken);
				
				HttpEntity<OtpEmailRequestDto> httpEntity =new HttpEntity<>(otpEmailRequestDto,httpHeaders);
				
				ResponseEntity<NotificationServiceEmailSentResponseDto> response = restTemplate.exchange(notificationUrl,HttpMethod.POST,httpEntity,NotificationServiceEmailSentResponseDto.class);
				
				if(response.getStatusCode().is2xxSuccessful() && response.getBody() != null)
				{
					 notificationServiceEmailSentResponseDto= response.getBody();
					
					String status = notificationServiceEmailSentResponseDto.getStatus();
					String message = notificationServiceEmailSentResponseDto.getMessage();
					
					notificationServiceEmailSentResponseDto.setStatus(status);
					notificationServiceEmailSentResponseDto.setMessage(message);
					
					return notificationServiceEmailSentResponseDto;
				}
				}
				catch(Exception e)
				{
					notificationServiceEmailSentResponseDto.setStatus("Failed");
					notificationServiceEmailSentResponseDto.setMessage("error connecting to Notification Service"+e.getMessage());
					return notificationServiceEmailSentResponseDto;
				}	
				return notificationServiceEmailSentResponseDto;
	}
	
	
	
	public  GetOtpVerificationResponseDto verifyOtp(GetOtpRequestDto getOtpRequestDto)
	{
	 String staffId = getOtpRequestDto.getStaffId();
	 System.out.println(staffId);
	 
	 String staffEnteredOtp = getOtpRequestDto.getOtp();
	 System.out.println("staffEntered otp"+staffEnteredOtp);
	 
	 OtpVerification otpDetails = otpVerificationRepository.findByStaffId(staffId);
	 System.out.println("otpDetails db :"+otpDetails);
	 
	 StaffAuthentication staffDetails = authenticationRepository.findByStaffId(staffId);
	 
	 String staffOtpFromDb= otpDetails.getOtp();
	 System.out.println("otp from db"+staffOtpFromDb);
	 
	 boolean passwordMatches = passwordEncoder.matches(staffEnteredOtp,staffOtpFromDb);
	
	 
	 GetOtpVerificationResponseDto  getOtpVerificationResponseDto =new GetOtpVerificationResponseDto();
	
	     if(otpDetails==null)
	     {
		 getOtpVerificationResponseDto.setStatus("Failed");
		 getOtpVerificationResponseDto.setMessage("NO such staff id");
		 return getOtpVerificationResponseDto;
	     }
		
	 
		 if(otpDetails.getExpiryTime() == null|| otpDetails.getExpiryTime().isBefore(LocalDateTime.now(ZoneId.of("UTC"))))
		 {
			 System.out.println(otpDetails.getExpiryTime());
			 
			 getOtpVerificationResponseDto.setStatus("Failed");
			 getOtpVerificationResponseDto.setMessage("OTP expired. Please request a new one."); 
			 return getOtpVerificationResponseDto;
		 }
		 
		 
	 
	   if(!passwordMatches)
	   {
		 getOtpVerificationResponseDto.setStatus("Failed");
		 getOtpVerificationResponseDto.setMessage("InCorrect Otp entered");
		 return getOtpVerificationResponseDto;
	    }
	   else
	   {
	   
	     staffDetails.setVerified(true);
		 getOtpVerificationResponseDto.setStatus("Success");
		 getOtpVerificationResponseDto.setMessage("Correct Otp entered");
		 
		 otpVerificationRepository.save(otpDetails);
		 return getOtpVerificationResponseDto;
	   }
	   
	   
	 
	 }
	 
	
	
	//helper method
		public String generateOtp()
		{
			SecureRandom random =new SecureRandom();
				String otp= String.valueOf(100000 +random.nextInt(900000));
				System.out.println("Generated Otp:"+otp);

			return otp;
			}
			
			
		}
		
		