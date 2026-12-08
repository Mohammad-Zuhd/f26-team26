package _Project.RecLeague_API.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import _Project.RecLeague_API.entity.SysAdminAccount;
import _Project.RecLeague_API.service.SysAdminAccountService;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin")
public class SysAdminPortalController {

    private static final String SESSION_ADMIN_ID = "sysAdminId";

    private final SysAdminAccountService adminService;

    public SysAdminPortalController(
            SysAdminAccountService adminService) {

        this.adminService = adminService;
    }

    // If already logged in, go to the SysAdmin dashboard.
    @GetMapping({"", "/"})
    public String start(HttpSession session) {

        return session.getAttribute(SESSION_ADMIN_ID) == null
                ? "redirect:/admin/login"
                : "redirect:/sysadmin/index.html";
    }

    // Show SysAdmin login page.
    @GetMapping("/login")
    public String loginPage(Model model) {

        model.addAttribute("view", "login");

        return "admin/portal";
    }

    // Log in using email and password.
    @PostMapping("/login")
    public String login(
            @RequestParam String email,
            @RequestParam String password,
            HttpSession session,
            Model model) {

        try {

            SysAdminAccount admin =
                    adminService.authenticate(
                            email,
                            password);

            session.setAttribute(
                    SESSION_ADMIN_ID,
                    admin.getId());

            return "redirect:/sysadmin/index.html";

        } catch (ResponseStatusException e) {

            model.addAttribute("view", "login");
            model.addAttribute("error", e.getReason());
            model.addAttribute("email", email);

            return "admin/portal";
        }
    }

    // Show SysAdmin registration page.
    @GetMapping("/signup")
    public String signupPage(Model model) {

        model.addAttribute("view", "signup");

        return "admin/portal";
    }

    // Create a SysAdmin account.
    @PostMapping("/signup")
    public String signup(
            @RequestParam(defaultValue = "") String name,
            @RequestParam(defaultValue = "") String email,
            @RequestParam(defaultValue = "") String password,
            HttpSession session,
            Model model) {

        try {

            SysAdminAccount saved =
                    adminService.register(
                            name,
                            email,
                            password);

            session.setAttribute(
                    SESSION_ADMIN_ID,
                    saved.getId());

            return "redirect:/sysadmin/index.html";

        } catch (ResponseStatusException e) {

            model.addAttribute("view", "signup");
            model.addAttribute("error", e.getReason());

            return "admin/portal";
        }
    }

    // Log out and return to homepage.
    @PostMapping("/logout")
    public String logout(HttpSession session) {

        session.invalidate();

        return "redirect:/";
    }
}