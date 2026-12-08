package _Project.RecLeague_API.controller;

import java.util.Set;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import _Project.RecLeague_API.dto.TeamCaptainRegistrationRequest;
import _Project.RecLeague_API.dto.TeamCaptainResponse;
import _Project.RecLeague_API.dto.TeamCaptainUpdateRequest;
import _Project.RecLeague_API.service.TeamCaptainService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Valid;
import jakarta.validation.Validator;

@Controller
@RequestMapping("/captain")
public class CaptainPortalController {

    private static final String SESSION_CAPTAIN_ID = "captainId";

    private final TeamCaptainService captainService;
    private final Validator validator;

    public CaptainPortalController(
            TeamCaptainService captainService,
            Validator validator) {

        this.captainService = captainService;
        this.validator = validator;
    }

    // Send captains to their profile after login.
    @GetMapping({"", "/"})
    public String start(HttpSession session) {

        return sessionId(session) == null
                ? "redirect:/captain/login"
                : "redirect:/captain/profile";
    }

    // Keep old Dashboard links working by redirecting to My Profile.
    @GetMapping("/dashboard")
    public String dashboard() {

        return "redirect:/captain/profile";
    }

    // Show login page.
    @GetMapping("/login")
    public String loginPage(Model model) {

        model.addAttribute("view", "login");

        return "captain/portal";
    }

    // Log in using email and password.
    @PostMapping("/login")
    public String login(
            @RequestParam String email,
            @RequestParam String password,
            HttpSession session,
            Model model) {

        try {
            TeamCaptainResponse captain =
                    captainService.authenticate(email, password);

            session.setAttribute(
                    SESSION_CAPTAIN_ID,
                    captain.id());

            return "redirect:/captain/profile";

        } catch (ResponseStatusException e) {

            model.addAttribute("view", "login");
            model.addAttribute("error", e.getReason());
            model.addAttribute("email", email);

            return "captain/portal";
        }
    }

    // Show registration page.
    @GetMapping("/signup")
    public String signupPage(Model model) {

        model.addAttribute("view", "signup");

        return "captain/portal";
    }

    // Create a captain account without asking for a team name.
    @PostMapping("/signup")
    public String signup(
            @RequestParam(defaultValue = "") String name,
            @RequestParam(defaultValue = "") String email,
            @RequestParam(defaultValue = "") String password,
            HttpSession session,
            Model model) {

        // The existing registration DTO requires teamName.
        // Use an internal placeholder until the captain creates a team.
        TeamCaptainRegistrationRequest request =
                new TeamCaptainRegistrationRequest(
                        name.trim(),
                        email.trim(),
                        password,
                        "No Team Yet"
                );

        Set<ConstraintViolation<TeamCaptainRegistrationRequest>> errors =
                validator.validate(request);

        if (!errors.isEmpty()) {

            model.addAttribute("view", "signup");

            model.addAttribute(
                    "error",
                    "Please enter a valid name, email, and password " +
                    "(8 to 72 characters).");

            return "captain/portal";
        }

        try {
            TeamCaptainResponse saved =
                    captainService.register(request);

            session.setAttribute(
                    SESSION_CAPTAIN_ID,
                    saved.id());

            return "redirect:/captain/profile";

        } catch (ResponseStatusException e) {

            model.addAttribute("view", "signup");
            model.addAttribute("error", e.getReason());

            return "captain/portal";
        }
    }

    // Show the current captain's profile.
    @GetMapping("/profile")
    public String profile(
            HttpSession session,
            Model model) {

        Long captainId = sessionId(session);

        if (captainId == null) {
            return "redirect:/captain/login";
        }

        TeamCaptainResponse captain =
                captainService.getProfile(captainId);

        model.addAttribute("view", "profile");
        model.addAttribute("captain", captain);

        return "captain/portal";
    }

    // Show edit profile form.
    @GetMapping("/profile/edit")
    public String editProfilePage(
            HttpSession session,
            Model model) {

        Long captainId = sessionId(session);

        if (captainId == null) {
            return "redirect:/captain/login";
        }

        model.addAttribute("view", "edit");

        model.addAttribute(
                "captain",
                captainService.getProfile(captainId));

        return "captain/portal";
    }

    // Save captain profile changes.
    @PostMapping("/profile/edit")
    public String updateProfile(
            @Valid @ModelAttribute TeamCaptainUpdateRequest request,
            BindingResult validation,
            HttpSession session,
            Model model,
            RedirectAttributes redirect) {

        Long captainId = sessionId(session);

        if (captainId == null) {
            return "redirect:/captain/login";
        }

        if (validation.hasErrors()) {

            model.addAttribute("view", "edit");

            model.addAttribute(
                    "error",
                    "Please enter a valid name and email.");

            model.addAttribute(
                    "captain",
                    captainService.getProfile(captainId));

            return "captain/portal";
        }

        try {
            captainService.updateProfile(captainId, request);

            redirect.addFlashAttribute(
                    "message",
                    "Profile updated successfully.");

            return "redirect:/captain/profile";

        } catch (ResponseStatusException e) {

            model.addAttribute("view", "edit");
            model.addAttribute("error", e.getReason());

            model.addAttribute(
                    "captain",
                    captainService.getProfile(captainId));

            return "captain/portal";
        }
    }

    // Actually log the user out.
    @PostMapping("/logout")
    public String logout(HttpSession session) {

        session.invalidate();

        // Return to the main RecLeague login/home page.
        return "redirect:/";
    }

    private Long sessionId(HttpSession session) {

        Object value =
                session.getAttribute(SESSION_CAPTAIN_ID);

        return value instanceof Long
                ? (Long) value
                : null;
    }
}
