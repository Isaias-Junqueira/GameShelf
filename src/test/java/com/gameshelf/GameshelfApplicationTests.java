package com.gameshelf;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.gameshelf.repository.GameRepository;
import com.gameshelf.repository.StudioRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
		"spring.autoconfigure.exclude="
				+ "org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration,"
				+ "org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration",
		"gameshelf.demo.password=test-only-password-123"
})
@AutoConfigureMockMvc
class GameshelfApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private StudioRepository studioRepository;

	@MockitoBean
	private GameRepository gameRepository;

	@Test
	void contextLoads() {
	}

	@Test
	void protectsStudioApiFromAnonymousRequests() throws Exception {
		mockMvc.perform(get("/api/studios"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void loginCreatesSessionAndAllowsAuthenticatedRequests() throws Exception {
		MvcResult csrfResult = mockMvc.perform(get("/api/auth/csrf"))
				.andExpect(status().isOk())
				.andReturn();
		String csrfToken = csrfResult.getResponse()
				.getContentAsString()
				.replaceAll(".*\"token\":\"([^\"]+)\".*", "$1");
		MockHttpSession session =
				(MockHttpSession) csrfResult.getRequest().getSession(false);

		MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
						.session(session)
						.header("X-XSRF-TOKEN", csrfToken)
						.contentType(APPLICATION_JSON)
						.content("""
								{"username":"demo","password":"test-only-password-123"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.username").value("demo"))
				.andReturn();

		MockHttpSession authenticatedSession =
				(MockHttpSession) loginResult.getRequest().getSession(false);
		mockMvc.perform(get("/api/auth/me").session(authenticatedSession))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.username").value("demo"));

		mockMvc.perform(get("/api/studios").session(authenticatedSession))
				.andExpect(status().isOk());

		mockMvc.perform(post("/api/studios")
						.session(authenticatedSession)
						.contentType(APPLICATION_JSON)
						.content("""
								{"name":"Nintendo","country":"Japan"}
								"""))
				.andExpect(status().isForbidden());
	}

	@Test
	void rejectsInvalidDemoCredentials() throws Exception {
		MvcResult csrfResult = mockMvc.perform(get("/api/auth/csrf"))
				.andExpect(status().isOk())
				.andReturn();
		String csrfToken = csrfResult.getResponse()
				.getContentAsString()
				.replaceAll(".*\"token\":\"([^\"]+)\".*", "$1");
		MockHttpSession session =
				(MockHttpSession) csrfResult.getRequest().getSession(false);

		mockMvc.perform(post("/api/auth/login")
						.session(session)
						.header("X-XSRF-TOKEN", csrfToken)
						.contentType(APPLICATION_JSON)
						.content("""
								{"username":"demo","password":"not-the-password"}
								"""))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.title").value("Invalid credentials"));
	}
}
