package com.smartcosmetic.skinai.service;

import com.smartcosmetic.skinai.dto.LoginRequest;
import com.smartcosmetic.skinai.dto.RegisterRequest;
import com.smartcosmetic.skinai.model.AppUser;
import com.smartcosmetic.skinai.repository.AppUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class AuthService {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final Pattern MOBILE_PATTERN = Pattern.compile("^\\+?[0-9]{10,15}$");

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(AppUserRepository appUserRepository, PasswordEncoder passwordEncoder) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public AppUser register(RegisterRequest request) {
        String fullName = safe(request.getFullName());
        String email = safe(request.getEmail()).toLowerCase();
        String mobile = safe(request.getMobile());
        String password = safe(request.getPassword());

        if (fullName.isBlank()) {
            throw new IllegalArgumentException("Full name is required.");
        }
        if (password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters.");
        }

        boolean hasEmail = !email.isBlank();
        boolean hasMobile = !mobile.isBlank();

        if (!hasEmail && !hasMobile) {
            throw new IllegalArgumentException("Provide email or mobile number.");
        }
        if (hasEmail && !EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException("Invalid email format.");
        }
        if (hasMobile && !MOBILE_PATTERN.matcher(mobile).matches()) {
            throw new IllegalArgumentException("Invalid mobile number.");
        }
        if (hasEmail && appUserRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email is already registered.");
        }
        if (hasMobile && appUserRepository.existsByMobile(mobile)) {
            throw new IllegalArgumentException("Mobile number is already registered.");
        }

        AppUser user = new AppUser();
        user.setFullName(fullName);
        user.setEmail(hasEmail ? email : null);
        user.setMobile(hasMobile ? mobile : null);
        user.setPasswordHash(passwordEncoder.encode(password));
        return appUserRepository.save(user);
    }

    public AppUser login(LoginRequest request) {
        String identity = safe(request.getEmailOrMobile());
        String password = safe(request.getPassword());
        if (identity.isBlank() || password.isBlank()) {
            throw new IllegalArgumentException("Identity and password are required.");
        }

        Optional<AppUser> user = EMAIL_PATTERN.matcher(identity).matches()
                ? appUserRepository.findByEmail(identity.toLowerCase())
                : appUserRepository.findByMobile(identity);

        AppUser appUser = user.orElseThrow(() -> new IllegalArgumentException("Invalid credentials."));

        if (!passwordEncoder.matches(password, appUser.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials.");
        }
        return appUser;
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }
}
