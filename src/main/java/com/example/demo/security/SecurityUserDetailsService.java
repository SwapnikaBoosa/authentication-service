package com.example.demo.security;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.example.demo.dto.StaffDetailsResponseDto;

@Component
public class SecurityUserDetailsService implements UserDetailsService {

	private final RestTemplate restTemplate;

	@Value("${staff.service.url}")
	private String staffServiceUrl;

	public SecurityUserDetailsService(RestTemplate restTemplate) {
		this.restTemplate = restTemplate;
	}

	 @Override
	    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException
	 {

	       String url= staffServiceUrl+"/staff/internal/ViewStaffDetailsById/"+username;

	       StaffDetailsResponseDto staffDetails = restTemplate.getForObject(url,StaffDetailsResponseDto.class) ;
	       
	       
	       if (staffDetails == null) {
	            throw new UsernameNotFoundException("User not found with staffId: " + username);
	        }
	        List<GrantedAuthority> authoritiesBySpring = new ArrayList<>();

	        authoritiesBySpring.add(new SimpleGrantedAuthority("ROLE_" + staffDetails.getRole()));

	        return User.builder()
	        		.username(staffDetails.getStaffId())
	        		.password("")
	                .authorities(authoritiesBySpring)
	                .build();
	    }
}
