package com.todo.rails.elite.solution.model.security;

import com.todo.rails.elite.solution.model.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Arrays;

import java.util.Collection;


public class SecurityUser implements UserDetails {

	private final User user;

	public SecurityUser(User user) {
		this.user = user;
	}

	// TODO 6: update the SecurityUser model
	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return Arrays.stream(
				user.getRoles().split(",")
		).map(
				SimpleGrantedAuthority::new
		).toList();

	}
	@Override
	public String getPassword() {
		return user.getPassword(); // TODO: return the user's password
	}

	@Override
	public String getUsername() {
		return user.getUsername(); // TODO: return the user's username
	}

	// TODO: optionally implement other UserDetails methods if required
}
