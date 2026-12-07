package com.gameshelf.controller;

import com.gameshelf.dto.AuthenticatedUser;
import com.gameshelf.dto.CsrfTokenResponse;
import com.gameshelf.dto.EmailVerificationRequest;
import com.gameshelf.dto.LegacyEmailRequest;
import com.gameshelf.dto.LoginRequest;
import com.gameshelf.dto.RegisterRequest;
import com.gameshelf.dto.ResendVerificationRequest;
import com.gameshelf.entity.AppUser;
import com.gameshelf.exception.EmailNotVerifiedException;
import com.gameshelf.exception.InvalidCredentialsException;
import com.gameshelf.repository.AppUserRepository;
import com.gameshelf.service.EmailVerificationService;
import com.gameshelf.service.RegistrationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final RegistrationService registrationService;
    private final EmailVerificationService emailVerificationService;
    private final AppUserRepository userRepository;
    private final SecurityContextLogoutHandler logoutHandler =
            new SecurityContextLogoutHandler();

    public AuthController(
            AuthenticationManager authenticationManager,
            SecurityContextRepository securityContextRepository,
            RegistrationService registrationService,
            EmailVerificationService emailVerificationService,
            AppUserRepository userRepository
    ) {
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
        this.registrationService = registrationService;
        this.emailVerificationService = emailVerificationService;
        this.userRepository = userRepository;
    }

    @GetMapping("/csrf")
    public CsrfTokenResponse csrf(CsrfToken csrfToken) {
        return new CsrfTokenResponse(
                csrfToken.getHeaderName(),
                csrfToken.getToken()
        );
    }

    @PostMapping("/login")
    public AuthenticatedUser login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse
    ) {
        return authenticate(
                request.username(),
                request.password(),
                httpRequest,
                httpResponse
        );
    }

    @PostMapping("/register")
    public ResponseEntity<Void> register(
            @Valid @RequestBody RegisterRequest request
    ) {
        registrationService.register(request);
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/verify-email")
    public ResponseEntity<Void> verifyEmail(
            @Valid @RequestBody EmailVerificationRequest request
    ) {
        emailVerificationService.verify(request.token());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/verification/resend")
    public ResponseEntity<Void> resendVerification(
            @Valid @RequestBody ResendVerificationRequest request
    ) {
        emailVerificationService.resend(request.email());
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/legacy-email")
    public ResponseEntity<Void> addEmailToLegacyAccount(
            @Valid @RequestBody LegacyEmailRequest request
    ) {
        emailVerificationService.beginLegacyEmailVerification(
                request.username(),
                request.password(),
                request.email()
        );
        return ResponseEntity.accepted().build();
    }

    private AuthenticatedUser authenticate(
            String username,
            String password,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse
    ) {
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(
                            username,
                            password
                    )
            );
        } catch (AuthenticationException exception) {
            throw new InvalidCredentialsException();
        }

        AppUser user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(InvalidCredentialsException::new);
        if (!user.isEmailVerified()) {
            throw new EmailNotVerifiedException();
        }

        if (httpRequest.getSession(false) != null) {
            httpRequest.changeSessionId();
        }

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, httpRequest, httpResponse);

        return new AuthenticatedUser(authentication.getName());
    }

    @GetMapping("/me")
    public AuthenticatedUser currentUser(Authentication authentication) {
        return new AuthenticatedUser(authentication.getName());
    }

    @PostMapping("/logout")
    public void logout(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) {
        logoutHandler.logout(request, response, authentication);
    }
}
