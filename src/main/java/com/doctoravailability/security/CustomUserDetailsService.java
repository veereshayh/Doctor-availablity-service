package com.doctoravailability.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.doctoravailability.model.AuthUser;
import com.doctoravailability.repo.AuthUserRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService {

	@Autowired
	private AuthUserRepository authUserRepository;

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		AuthUser authUser = authUserRepository.findByUsername(username)
				.orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));

		return new User(authUser.getUsername(), authUser.getPassword(), authUser.isEnabled(), true, true, true,
				java.util.List.of(new SimpleGrantedAuthority("ROLE_" + authUser.getRole().name())));
	}
}
