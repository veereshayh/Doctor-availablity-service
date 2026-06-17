package com.doctoravailability.auth.security;

import java.util.List;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.doctoravailability.auth.model.AuthUser;
import com.doctoravailability.auth.repo.AuthUserRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService {

	private final AuthUserRepository authUserRepository;

	public CustomUserDetailsService(AuthUserRepository authUserRepository) {
		this.authUserRepository = authUserRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		AuthUser authUser = authUserRepository.findByUsername(username)
				.orElseThrow(() -> new UsernameNotFoundException("User not found"));
		return new User(authUser.getUsername(), authUser.getPassword(), authUser.isEnabled(), true, true, true,
				List.of(new SimpleGrantedAuthority("ROLE_" + authUser.getRole().name())));
	}
}
