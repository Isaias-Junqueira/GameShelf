package com.gameshelf;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.gameshelf.repository.GameRepository;
import com.gameshelf.repository.AppUserRepository;
import com.gameshelf.repository.StudioRepository;
import com.gameshelf.repository.EmailVerificationTokenRepository;
import com.gameshelf.entity.AppUser;
import com.gameshelf.entity.EmailVerificationToken;
import com.gameshelf.service.VerificationEmailSender;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.mockito.ArgumentCaptor;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import org.junit.jupiter.api.BeforeEach;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.Mockito.when;

@SpringBootTest(properties = {
		"spring.autoconfigure.exclude="
				+ "org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration,"
				+ "org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration",
		"gameshelf.demo.password=test-only-password-123"
})
@TestPropertySource(properties = {
		"gameshelf.demo.password=test-only-password-123",
		"gameshelf.demo.bootstrap-enabled=false"
})
@AutoConfigureMockMvc
class GameshelfApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private StudioRepository studioRepository;

	@MockitoBean
	private GameRepository gameRepository;

	@MockitoBean
	private AppUserRepository appUserRepository;

	@MockitoBean
	private EmailVerificationTokenRepository emailVerificationTokenRepository;

	@MockitoBean
	private VerificationEmailSender verificationEmailSender;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@BeforeEach
	void setUpDemoUser() {
		org.mockito.Mockito.when(appUserRepository.findByUsername("demo"))
				.thenReturn(java.util.Optional.of(verified(new AppUser(
						"demo",
						passwordEncoder.encode("test-only-password-123")
				))));
	}

	private AppUser verified(AppUser user) {
		user.markEmailVerified();
		return user;
	}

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

	@Test
	void registrationCreatesPendingAccountAndRequiresEmailConfirmation() throws Exception {
		MvcResult csrfResult = mockMvc.perform(get("/api/auth/csrf"))
				.andExpect(status().isOk())
				.andReturn();
		String csrfToken = csrfResult.getResponse()
				.getContentAsString()
				.replaceAll(".*\"token\":\"([^\"]+)\".*", "$1");
		MockHttpSession session =
				(MockHttpSession) csrfResult.getRequest().getSession(false);
		when(appUserRepository.existsByUsername("new_player")).thenReturn(false);
		when(appUserRepository.existsByEmail("player@example.com")).thenReturn(false);
		when(appUserRepository.saveAndFlush(org.mockito.ArgumentMatchers.any()))
				.thenAnswer(invocation -> invocation.getArgument(0));
		when(emailVerificationTokenRepository.findByUser(
				org.mockito.ArgumentMatchers.any()
		)).thenReturn(java.util.Optional.empty());

		mockMvc.perform(post("/api/auth/register")
						.session(session)
						.header("X-XSRF-TOKEN", csrfToken)
						.contentType(APPLICATION_JSON)
						.content("""
								{"username":"New_Player","email":"Player@Example.com","password":"new-secure-password"}
								"""))
				.andExpect(status().isAccepted());

		ArgumentCaptor<AppUser> registeredUser = ArgumentCaptor.forClass(AppUser.class);
		org.mockito.Mockito.verify(appUserRepository, org.mockito.Mockito.times(2))
				.saveAndFlush(registeredUser.capture());
		when(appUserRepository.findByUsername("new_player"))
				.thenReturn(java.util.Optional.of(registeredUser.getValue()));

		mockMvc.perform(post("/api/auth/login")
						.session(session)
						.header("X-XSRF-TOKEN", csrfToken)
						.contentType(APPLICATION_JSON)
						.content("""
								{"username":"new_player","password":"wrong-password"}
								"""))
				.andExpect(status().isUnauthorized());

		mockMvc.perform(post("/api/auth/login")
						.session(session)
						.header("X-XSRF-TOKEN", csrfToken)
						.contentType(APPLICATION_JSON)
						.content("""
								{"username":"new_player","password":"new-secure-password"}
								"""))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.title").value("Email not verified"));
	}

	@Test
	void rejectsDuplicateUsernameDuringRegistration() throws Exception {
		MvcResult csrfResult = mockMvc.perform(get("/api/auth/csrf"))
				.andExpect(status().isOk())
				.andReturn();
		String csrfToken = csrfResult.getResponse()
				.getContentAsString()
				.replaceAll(".*\"token\":\"([^\"]+)\".*", "$1");
		MockHttpSession session =
				(MockHttpSession) csrfResult.getRequest().getSession(false);
		when(appUserRepository.existsByUsername("demo")).thenReturn(true);

		mockMvc.perform(post("/api/auth/register")
						.session(session)
						.header("X-XSRF-TOKEN", csrfToken)
						.contentType(APPLICATION_JSON)
						.content("""
								{"username":"demo","email":"demo@example.com","password":"a-long-password"}
								"""))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.title").value("Account already exists"));
	}

	@Test
	void verificationLinkActivatesAccount() throws Exception {
		MvcResult csrfResult = mockMvc.perform(get("/api/auth/csrf"))
				.andExpect(status().isOk())
				.andReturn();
		String csrfToken = csrfResult.getResponse()
				.getContentAsString()
				.replaceAll(".*\"token\":\"([^\"]+)\".*", "$1");
		MockHttpSession session =
				(MockHttpSession) csrfResult.getRequest().getSession(false);
		String rawToken = "one-time-test-token";
		String tokenHash = HexFormat.of().formatHex(
				MessageDigest.getInstance("SHA-256")
						.digest(rawToken.getBytes(StandardCharsets.UTF_8))
		);
		AppUser pendingUser = new AppUser("new_player", "player@example.com", "password-hash");
		EmailVerificationToken token = new EmailVerificationToken(
				pendingUser,
				tokenHash,
				Instant.now().plusSeconds(3600)
		);
		when(emailVerificationTokenRepository.findByTokenHashAndExpiresAtAfter(
				org.mockito.ArgumentMatchers.eq(tokenHash),
				org.mockito.ArgumentMatchers.any(Instant.class)
		)).thenReturn(java.util.Optional.of(token));

		mockMvc.perform(post("/api/auth/verify-email")
						.session(session)
						.header("X-XSRF-TOKEN", csrfToken)
						.contentType(APPLICATION_JSON)
						.content("""
								{"token":"one-time-test-token"}
								"""))
				.andExpect(status().isNoContent());

		org.assertj.core.api.Assertions.assertThat(pendingUser.isEmailVerified()).isTrue();
		org.mockito.Mockito.verify(emailVerificationTokenRepository).delete(token);
	}

	@Test
	void legacyAccountCanRequestEmailConfirmation() throws Exception {
		MvcResult csrfResult = mockMvc.perform(get("/api/auth/csrf"))
				.andExpect(status().isOk())
				.andReturn();
		String csrfToken = csrfResult.getResponse()
				.getContentAsString()
				.replaceAll(".*\"token\":\"([^\"]+)\".*", "$1");
		MockHttpSession session =
				(MockHttpSession) csrfResult.getRequest().getSession(false);
		AppUser legacyUser = new AppUser(
				"legacy_player",
				passwordEncoder.encode("legacy-current-password")
		);
		when(appUserRepository.findByUsername("legacy_player"))
				.thenReturn(java.util.Optional.of(legacyUser));
		when(appUserRepository.existsByEmail("legacy@example.com")).thenReturn(false);
		when(emailVerificationTokenRepository.findByUser(legacyUser))
				.thenReturn(java.util.Optional.empty());

		mockMvc.perform(post("/api/auth/legacy-email")
						.session(session)
						.header("X-XSRF-TOKEN", csrfToken)
						.contentType(APPLICATION_JSON)
						.content("""
								{"username":"legacy_player","password":"legacy-current-password","email":"legacy@example.com"}
								"""))
				.andExpect(status().isAccepted());

		org.assertj.core.api.Assertions.assertThat(legacyUser.getEmail())
				.isEqualTo("legacy@example.com");
		org.mockito.Mockito.verify(verificationEmailSender)
				.sendVerification(org.mockito.ArgumentMatchers.eq("legacy@example.com"),
						org.mockito.ArgumentMatchers.eq("legacy_player"),
						org.mockito.ArgumentMatchers.any());
	}
}
