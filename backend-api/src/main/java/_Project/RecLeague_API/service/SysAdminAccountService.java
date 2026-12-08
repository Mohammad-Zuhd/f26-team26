package _Project.RecLeague_API.service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import _Project.RecLeague_API.entity.SysAdminAccount;
import _Project.RecLeague_API.repository.SysAdminAccountRepository;

@Service
@Transactional
public class SysAdminAccountService {

    private final SysAdminAccountRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    public SysAdminAccountService(
            SysAdminAccountRepository adminRepository,
            PasswordEncoder passwordEncoder) {

        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Create a new SysAdmin account.
    public SysAdminAccount register(
            String name,
            String email,
            String password) {

        String cleanName =
                name == null ? "" : name.trim();

        String cleanEmail =
                email == null
                        ? ""
                        : email.trim().toLowerCase(Locale.ROOT);

        if (cleanName.isBlank()
                || cleanEmail.isBlank()
                || password == null
                || password.length() < 8) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Please enter a valid name, email, and password.");
        }

        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password must be no more than 72 UTF-8 bytes.");
        }

        if (adminRepository.existsByEmailIgnoreCase(cleanEmail)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "An account with that email already exists.");
        }

        SysAdminAccount admin =
                new SysAdminAccount();

        admin.setName(cleanName);
        admin.setEmail(cleanEmail);

        // Store an encoded password, never the plain password.
        admin.setPassword(
                passwordEncoder.encode(password));

        admin.setAccountStatus("ACTIVE");

        return adminRepository.save(admin);
    }

    // Log in using registered email and password.
    @Transactional(readOnly = true)
    public SysAdminAccount authenticate(
            String email,
            String password) {

        String cleanEmail =
                email == null ? "" : email.trim();

        SysAdminAccount admin =
                adminRepository
                        .findByEmailIgnoreCase(cleanEmail)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.UNAUTHORIZED,
                                        "Incorrect email or password."));

        if (password == null
                || !passwordEncoder.matches(
                        password,
                        admin.getPassword())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Incorrect email or password.");
        }

        if (!"ACTIVE".equals(admin.getAccountStatus())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "This SysAdmin account is suspended.");
        }

        return admin;
    }
}