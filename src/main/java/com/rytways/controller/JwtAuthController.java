package com.rytways.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.JwtResponse;
import com.rytways.dto.LoginDto;
import com.rytways.dto.TokenDto;
import com.rytways.model.ActivityMaster;
import com.rytways.model.RefreshToken;
import com.rytways.security.JwtTokenUtil;
import com.rytways.service.JwtUserDetailsService;
import com.rytways.service.RefreshTokenService;
import com.rytways.service.UsersActivityService;

@RestController
@CrossOrigin
@RequestMapping("/login")
public class JwtAuthController {
	
	@Autowired
	private AuthenticationManager authenticationManager;

	@Autowired
	private JwtTokenUtil jwtTokenUtil;

	@Autowired
	private JwtUserDetailsService userDetailsService;
	
	@Autowired
	private RefreshTokenService refreshTokenService;
	
	@Autowired
	private TokenDto tokenDto;
	@Autowired
	private UsersActivityService usersActivityService; 
	
	@PostMapping("/signin")
	public JwtResponse  createAuthenticationToken(@RequestBody LoginDto authenticationRequest) throws Exception {
	
		Authentication authentication = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(authenticationRequest.getUsername(), authenticationRequest.getPassword()));
		final UserDetails userDetails = userDetailsService.loadUserByUsername(authenticationRequest.getUsername());
		if (authentication.isAuthenticated()) {
			RefreshToken refreshToken = refreshTokenService.createRefreshToken(authenticationRequest.getUsername());
			Long userId = (long)tokenDto.getUserId();
			List<ActivityMaster> userActivities = usersActivityService.getActivitiesByUserId(userId);
			
			return JwtResponse.builder().accessToken(jwtTokenUtil.generateToken(userDetails))
					.token(refreshToken.getToken())
					.roleId(tokenDto.getRoleId())
					.userId(tokenDto.getUserId())
					.userName(tokenDto.getPersonName())
					.machineName(tokenDto.getMachineName())
					.userType(tokenDto.getUserType())
					.departments(tokenDto.getDepartments())
					.departmentIds(tokenDto.getDepartmentIds())
					.timeOut(tokenDto.getTimeOut()).activities(userActivities) .build();
		} else {
			throw new UsernameNotFoundException("invalid user request !");
		}
	}
	
	@PostMapping("/refresh-token")
	public JwtResponse refreshAccessToken(@RequestBody TokenDto tokenDto) {

		Optional<RefreshToken> refreshTokenOpt = refreshTokenService.findByToken(tokenDto.getToken());
		if(!refreshTokenOpt.isPresent())
			throw new RuntimeException("Refresh Token Not Found");
	    RefreshToken refreshToken =
	    		refreshTokenService.verifyExpiration(refreshTokenOpt.get());

	    UserDetails userDetails;

	    if (refreshToken.getUserInfo() != null) {
	        userDetails = userDetailsService
	                .loadUserByUsername(refreshToken.getUserInfo().getUserName());
	    } else {
	        userDetails = userDetailsService
	                .loadUserByUsername(refreshToken.getClientInfo().getUserName());
	    }

	    String newAccessToken = jwtTokenUtil.generateToken(userDetails);

	    return JwtResponse.builder()
	            .accessToken(newAccessToken)
	            .token(refreshToken.getToken()) // same refresh token
	            .build();
	}

	

//	private void authenticate(String username, String password) throws Exception {
//		try {
//			authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));
//		} catch (DisabledException e) {
//			throw new Exception("USER_DISABLED", e);
//		} catch (BadCredentialsException e) {
//			throw new Exception("INVALID_CREDENTIALS", e);
//		}
//	}
}

