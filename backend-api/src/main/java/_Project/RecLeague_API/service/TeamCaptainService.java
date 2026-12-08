package _Project.RecLeague_API.service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import _Project.RecLeague_API.dto.TeamCaptainRegistrationRequest;
import _Project.RecLeague_API.dto.TeamCaptainResponse;
import _Project.RecLeague_API.dto.TeamCaptainUpdateRequest;
import _Project.RecLeague_API.entity.TeamCaptain;
import _Project.RecLeague_API.repository.TeamCaptainRepository;

@Service
@Transactional
public class TeamCaptainService {

    private final TeamCaptainRepository captainRepository;
    private final PasswordEncoder passwordEncoder;

    public TeamCaptainService(
            TeamCaptainRepository captainRepository,
            PasswordEncoder passwordEncoder) {

        this.captainRepository = captainRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Register a new Team Captain.
    public TeamCaptainResponse register(
            TeamCaptainRegistrationRequest request) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        ensureEmailAvailable(email);

        if (request.password()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password must be no more than 72 UTF-8 bytes.");
        }

        TeamCaptain captain = new TeamCaptain();

        captain.setName(request.name().trim());
        captain.setEmail(email);

        // Store an encoded password.
        captain.setPassword(
                passwordEncoder.encode(request.password()));

        captain.setTeamName(request.teamName().trim());
        captain.setAccountStatus("ACTIVE");

        return TeamCaptainResponse.from(
                captainRepository.save(captain));
    }

    // Get Team Captain profile.
    @Transactional(readOnly = true)
    public TeamCaptainResponse getProfile(Long captainId) {

        return TeamCaptainResponse.from(
                findCaptain(captainId));
    }

    // Authenticate a Team Captain using email and password.
    @Transactional(readOnly = true)
    public TeamCaptainResponse authenticate(
            String email,
            String password) {

        String cleanEmail =
                email == null ? "" : email.trim();

        TeamCaptain captain = captainRepository
                .findByEmailIgnoreCase(cleanEmail)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Incorrect email or password."));

        if (password == null
                || !passwordEncoder.matches(
                        password,
                        captain.getPassword())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Incorrect email or password.");
        }

        if (!"ACTIVE".equals(captain.getAccountStatus())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "This captain account is suspended.");
        }

        return TeamCaptainResponse.from(captain);
    }

    // Update a Team Captain profile.
    public TeamCaptainResponse updateProfile(
            Long captainId,
            TeamCaptainUpdateRequest request) {

        TeamCaptain captain = findCaptain(captainId);

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        // Prevent duplicate email addresses.
        if (!captain.getEmail().equalsIgnoreCase(email)
                && captainRepository.existsByEmailIgnoreCase(email)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "An account with that email already exists.");
        }

        captain.setName(request.name().trim());
        captain.setEmail(email);
        captain.setTeamName(request.teamName().trim());

        // Keep existing account status.
        return TeamCaptainResponse.from(
                captainRepository.save(captain));
    }

    // Find a captain by ID.
    private TeamCaptain findCaptain(Long captainId) {

        return captainRepository.findById(captainId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Team Captain " + captainId +
                                " was not found."));
    }

    // Check if the email is already registered.
    private void ensureEmailAvailable(String email) {

        if (captainRepository.existsByEmailIgnoreCase(email)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "An account with that email already exists.");
        }
    }
}
