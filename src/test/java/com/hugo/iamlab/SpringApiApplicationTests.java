package com.hugo.iamlab;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SpringBootTest
class SpringApiApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void contextLoads() {
	}

	@Test
	void publicEndpointIsOpen() throws Exception {
		mockMvc.perform(get("/api/public"))
				.andExpect(status().isOk());
	}

	@Test
	void userEndpointRequiresAuthentication() throws Exception {
		mockMvc.perform(get("/api/user/profile"))
				.andExpect(status().isUnauthorized())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.title").value("Não autenticado"))
				.andExpect(jsonPath("$.status").value(401))
				.andExpect(jsonPath("$.instance").value("/api/user/profile"));
	}

	@Test
	void adminEndpointRequiresAuthentication() throws Exception {
		mockMvc.perform(get("/api/admin/dashboard"))
				.andExpect(status().isUnauthorized())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.title").value("Não autenticado"))
				.andExpect(jsonPath("$.status").value(401))
				.andExpect(jsonPath("$.instance").value("/api/admin/dashboard"));
	}

	@Test
	void adminEndpointRejectsAuthenticatedUserWithoutAdminRole() throws Exception {
		mockMvc.perform(get("/api/admin/dashboard")
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER"))))
				.andExpect(status().isForbidden())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.title").value("Acesso negado"))
				.andExpect(jsonPath("$.status").value(403))
				.andExpect(jsonPath("$.instance").value("/api/admin/dashboard"));
	}

	@Test
	void userEndpointReturnsUsefulTokenClaims() throws Exception {
		mockMvc.perform(get("/api/user/profile")
						.with(jwt()
								.jwt(token -> token
										.subject("user-123")
										.claim("preferred_username", "hugo")
										.claim("email", "hugo@example.com")
										.claim("name", "Hugo"))
								.authorities(new SimpleGrantedAuthority("ROLE_USER"))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.subject").value("user-123"))
				.andExpect(jsonPath("$.username").value("hugo"))
				.andExpect(jsonPath("$.email").value("hugo@example.com"))
				.andExpect(jsonPath("$.name").value("Hugo"))
				.andExpect(jsonPath("$.roles", hasItem("ROLE_USER")));
	}

}
