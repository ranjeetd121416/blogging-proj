package com.ranjeet.blogging_proj;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class BloggingProjApplicationTests {

	@Test
	void contextLoads() {
	}
	@Autowired
	private UserDetailsService userDetailsService;

	@Test
	void testLoadUserByEmail() {

		UserDetails user = userDetailsService
				.loadUserByUsername("ranjeet@example.com");

		assertEquals("ranjeet@example.com", user.getUsername());

		assertTrue(user.getAuthorities().stream()
				.anyMatch(authority ->
						authority.getAuthority().equals("ROLE_USER")
				));
	}

}
