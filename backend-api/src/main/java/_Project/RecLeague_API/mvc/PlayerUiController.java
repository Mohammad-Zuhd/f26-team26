package _Project.RecLeague_API.mvc;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import _Project.RecLeague_API.dto.JoinRequestRequest;
import _Project.RecLeague_API.dto.JoinRequestResponse;
import _Project.RecLeague_API.dto.ReviewRequest;
import _Project.RecLeague_API.dto.ReviewResponse;
import _Project.RecLeague_API.entity.Player;
import _Project.RecLeague_API.service.PlayerService;
import _Project.RecLeague_API.service.ReviewService;
import _Project.RecLeague_API.service.RosterService;
import _Project.RecLeague_API.service.TeamBrowseService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

// The web pages for the Player (customer) side.
// User Story 1: create / modify my player profile  -> /player/signup, /player/profile, /player/profile/edit
// User Story 2: view teams with open roster spots  -> /player/teams, /player/teams/{teamId}
// User Story 3: request to join a team              -> /player/teams/{teamId}/join, /player/my-teams
// User Story 4: write a review for my team           -> /player/teams/{teamId}/reviews
//
// How it works: the browser asks for a page, this controller asks the SERVICE for real data
// from Neon, puts that data in the "Model" (basically a box of values), and returns a template
// name. FreeMarker fills the template with the data and sends finished HTML back to the browser.
// The controller never talks to the repositories directly, only to the services,
// same layering as our REST controllers.
@Controller
@RequestMapping("/player")
public class PlayerUiController {

    // The name we store the logged-in player's ID under in the session.

    static final String SESSION_PLAYER_ID = "playerId";

    // The 3 skill levels the dropdown shows. Same values our API and SRS use.
    private static final List<String> SKILL_LEVELS = List.of("Beginner", "Intermediate", "Advanced");

    private final PlayerService playerService;
    private final TeamBrowseService teamBrowseService;
    private final RosterService rosterService;   // join requests (US-3), already built in Milestone 3
    private final ReviewService reviewService;   // reviews (US-4), already built in Milestone 3

    // Spring hands us all four services (constructor injection)
    public PlayerUiController(PlayerService playerService,
                              TeamBrowseService teamBrowseService,
                              RosterService rosterService,
                              ReviewService reviewService) {
        this.playerService = playerService;
        this.teamBrowseService = teamBrowseService;
        this.rosterService = rosterService;
        this.reviewService = reviewService;
    }

    // this is for US 1 -- Create / modify customer profile

    // GET /player/signup -> shows an empty profile form
    @GetMapping("/signup")
    public String signupForm(Model model) {
        // An empty Player so the form's fields have something to read from
        return showProfileForm(model, new Player(), "Create Your Player Profile", "/player/signup");
    }

    // POST /player/signup -> the form was submitted, try to create the player

    @PostMapping("/signup")
    public String createProfile(@Valid @ModelAttribute("player") Player player,
                                BindingResult result,
                                HttpSession session,
                                Model model,
                                RedirectAttributes redirect) {
        // Bad input (blank name, bad email...) -> same form again, with what they typed still in it
        if (result.hasErrors()) {
            return showProfileForm(model, player, "Create Your Player Profile", "/player/signup");
        }
        try {
            // PlayerService saves it to Neon (and sets accountStatus to ACTIVE for us)
            Player saved = playerService.createPlayer(player);
            // "Log them in" by remembering their new ID in the session
            session.setAttribute(SESSION_PLAYER_ID, saved.getId());
            redirect.addFlashAttribute("message", "Welcome to RecLeague, " + saved.getName() + "! Your profile was created.");
            return "redirect:/player/profile";
        } catch (ResponseStatusException e) {
            // The service throws 409 CONFLICT when the email is already taken.
            // We show that message on the form instead of an error page.
            model.addAttribute("formError", e.getReason());
            return showProfileForm(model, player, "Create Your Player Profile", "/player/signup");
        }
    }

    // GET /player/login -> "Find my profile" page (type your email)
    @GetMapping("/login")
    public String loginForm() {
        return "player/login";
    }

    // POST /player/login -> look the email up, and if it exists, remember that player
    @PostMapping("/login")
    public String login(@RequestParam(defaultValue = "") String email,
                        HttpSession session,
                        Model model) {
        if (email.isBlank()) {
            model.addAttribute("formError", "Please enter the email you signed up with.");
            return "player/login";
        }
        try {
            Player player = playerService.getPlayerByEmail(email);
            // A SysAdmin can suspend a player, so we don't let suspended accounts in
            if ("SUSPENDED".equals(player.getAccountStatus())) {
                model.addAttribute("formError", "This account is suspended. Please contact RecLeague support.");
                model.addAttribute("email", email);
                return "player/login";
            }
            session.setAttribute(SESSION_PLAYER_ID, player.getId());
            return "redirect:/player/profile";
        } catch (ResponseStatusException e) {
            // 404 from the service = no one has that email. Show the message on the page.
            model.addAttribute("formError", e.getReason());
            model.addAttribute("email", email);
            return "player/login";
        }
    }

    // POST /player/logout -> forget who's logged in and go back home
    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.removeAttribute(SESSION_PLAYER_ID);
        return "redirect:/";
    }

    // GET /player/profile -> "My Profile" page, showing the real data from Neon
    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        Long playerId = currentPlayerId(session);
        if (playerId == null) {
            // Not logged in -> send them to find their profile first
            return "redirect:/player/login";
        }
        // If this ID was deleted by a SysAdmin, getPlayerById throws a 404
        // and PlayerUiExceptionHandler shows a friendly error page.
        model.addAttribute("player", playerService.getPlayerById(playerId));
        return "player/profile";
    }

    // GET /player/profile/edit -> same form as signup, but filled in with their current info
    @GetMapping("/profile/edit")
    public String editForm(HttpSession session, Model model) {
        Long playerId = currentPlayerId(session);
        if (playerId == null) {
            return "redirect:/player/login";
        }
        Player player = playerService.getPlayerById(playerId);
        return showProfileForm(model, player, "Edit My Profile", "/player/profile/edit");
    }

    // POST /player/profile/edit -> save the changes
    @PostMapping("/profile/edit")
    public String updateProfile(@Valid @ModelAttribute("player") Player player,
                                BindingResult result,
                                HttpSession session,
                                Model model,
                                RedirectAttributes redirect) {
        Long playerId = currentPlayerId(session);
        if (playerId == null) {
            return "redirect:/player/login";
        }
        if (result.hasErrors()) {
            return showProfileForm(model, player, "Edit My Profile", "/player/profile/edit");
        }
        try {
            // We use the ID from the SESSION, not from the form,
            // so nobody can edit someone else's profile by changing a hidden field.
            playerService.updatePlayer(playerId, player);
            redirect.addFlashAttribute("message", "Your profile was saved.");
            return "redirect:/player/profile";
        } catch (ResponseStatusException e) {
            if (e.getStatusCode().equals(HttpStatus.NOT_FOUND)) {
                throw e; // player was deleted -> let the error page handle it
            }
            // 409: they changed their email to one another player already uses
            model.addAttribute("formError", e.getReason());
            return showProfileForm(model, player, "Edit My Profile", "/player/profile/edit");
        }
    }

    // this is the US 2 -- View available services (teams with open roster spots)


    // GET /player/teams?sport=...&skillLevel=...&location=...&schedule=...
    // That means you can refresh or share the link and get the same results.
    @GetMapping("/teams")
    public String browseTeams(@RequestParam(required = false) String sport,
                              @RequestParam(required = false) String skillLevel,
                              @RequestParam(required = false) String location,
                              @RequestParam(required = false) String schedule,
                              Model model) {
        // The actual list of teams, straight from the database through the service
        model.addAttribute("teams", teamBrowseService.browse(sport, skillLevel, location, schedule));

        // Options for the dropdowns (sports come from the database, not hardcoded)
        model.addAttribute("sports", teamBrowseService.getSportsWithOpenSpots());
        model.addAttribute("skillLevels", SKILL_LEVELS);

        // Send the filters back so the form remembers what the player searched for.
        // We turn null into "" because FreeMarker complains about missing values.
        model.addAttribute("sport", sport == null ? "" : sport);
        model.addAttribute("skillLevel", skillLevel == null ? "" : skillLevel);
        model.addAttribute("location", location == null ? "" : location);
        model.addAttribute("schedule", schedule == null ? "" : schedule);
        return "player/browse-teams";
    }

    // GET /player/teams/{teamId} -> "View Team" page
    // Final iteration: this page is also where a player joins the team (US-3)
    // and reads/writes reviews (US-4).
    @GetMapping("/teams/{teamId}")
    public String teamDetails(@PathVariable Long teamId, HttpSession session, Model model) {
        model.addAttribute("team", teamBrowseService.getTeam(teamId));
        model.addAttribute("openSpots", teamBrowseService.getOpenSpotsForTeam(teamId));

        // Every review for this team, so other players can read them (US-4)
        model.addAttribute("reviews", reviewService.listReviews(teamId));

        // What is MY relationship with this team? This decides which buttons the page shows:
        //   ""        -> not logged in, or never asked to join  -> show "Request to Join"
        //   PENDING   -> waiting on the captain                 -> show "Pending"
        //   APPROVED  -> I'm on the roster                      -> show the review form
        //   DECLINED  -> captain said no                         -> can ask again
        String myStatus = "";
        boolean alreadyReviewed = false;
        Long playerId = currentPlayerId(session);
        if (playerId != null) {
            for (JoinRequestResponse request : rosterService.playerRequests(playerId)) {
                if (request.teamId().equals(teamId)) {
                    myStatus = request.status();   // the newest request wins (they come in id order)
                }
            }
            for (ReviewResponse review : reviewService.playerReviews(playerId)) {
                if (review.teamId().equals(teamId)) {
                    alreadyReviewed = true;        // one review per team, so we hide the form after
                }
            }
        }
        model.addAttribute("myStatus", myStatus);
        model.addAttribute("alreadyReviewed", alreadyReviewed);
        return "player/team-detail";
    }

    // this is US 3 -- Subscribe to available services (request to join a team)

    // POST /player/teams/{teamId}/join -> the "Request to Join" form on the team page
    @PostMapping("/teams/{teamId}/join")
    public String requestToJoin(@PathVariable Long teamId,
                                @RequestParam(defaultValue = "") String preferredPosition,
                                HttpSession session,
                                RedirectAttributes redirect) {
        Long playerId = currentPlayerId(session);
        if (playerId == null) {
            return "redirect:/player/login";   // you have to be a player to join a team
        }
        if (preferredPosition.isBlank()) {
            redirect.addFlashAttribute("flashError", "Please enter the position you want to play.");
            return "redirect:/player/teams/" + teamId;
        }
        try {
            // RosterService saves a join_requests row with status PENDING.
            // The captain approves or declines it on their Roster page.
            rosterService.requestToJoin(playerId, teamId, new JoinRequestRequest(preferredPosition));
            redirect.addFlashAttribute("message", "Request sent! The captain will review it.");
            return "redirect:/player/my-teams";
        } catch (ResponseStatusException e) {
            // 409 = I already have a pending request or I'm already on the team
            // 400 = my account is suspended
            redirect.addFlashAttribute("flashError", e.getReason());
            return "redirect:/player/teams/" + teamId;
        }
    }

    // GET /player/my-teams -> every team I asked to join (with status) and every review I wrote
    @GetMapping("/my-teams")
    public String myTeams(HttpSession session, Model model) {
        Long playerId = currentPlayerId(session);
        if (playerId == null) {
            return "redirect:/player/login";
        }
        List<JoinRequestResponse> requests = rosterService.playerRequests(playerId);
        List<ReviewResponse> reviews = reviewService.playerReviews(playerId);

        // Join requests and reviews only store the team's ID, so we build a little lookup table
        // of "team ID -> team name" to show real names on the page.
        // The keys are Strings because FreeMarker looks things up in a map by text.
        Map<String, String> teamNames = new HashMap<>();
        for (JoinRequestResponse request : requests) {
            teamNames.computeIfAbsent(request.teamId().toString(), id -> teamName(request.teamId()));
        }
        for (ReviewResponse review : reviews) {
            teamNames.computeIfAbsent(review.teamId().toString(), id -> teamName(review.teamId()));
        }

        model.addAttribute("requests", requests);
        model.addAttribute("reviews", reviews);
        model.addAttribute("teamNames", teamNames);
        return "player/my-teams";
    }

    // POST /player/requests/{requestId}/cancel -> take back a request the captain hasn't answered
    @PostMapping("/requests/{requestId}/cancel")
    public String cancelRequest(@PathVariable Long requestId,
                                HttpSession session,
                                RedirectAttributes redirect) {
        Long playerId = currentPlayerId(session);
        if (playerId == null) {
            return "redirect:/player/login";
        }
        try {
            // The service only finds requests that belong to THIS player (404 otherwise),
            // and only PENDING ones can be cancelled (409 otherwise)
            rosterService.cancelRequest(playerId, requestId);
            redirect.addFlashAttribute("message", "Your request was cancelled.");
        } catch (ResponseStatusException e) {
            redirect.addFlashAttribute("flashError", e.getReason());
        }
        return "redirect:/player/my-teams";
    }

    // this is US 4 -- Write reviews for subscribed services

    // POST /player/teams/{teamId}/reviews -> the review form on the team page
    @PostMapping("/teams/{teamId}/reviews")
    public String writeReview(@PathVariable Long teamId,
                              @RequestParam(required = false) Integer rating,
                              @RequestParam(defaultValue = "") String comment,
                              HttpSession session,
                              RedirectAttributes redirect) {
        Long playerId = currentPlayerId(session);
        if (playerId == null) {
            return "redirect:/player/login";
        }
        // Same rules as ReviewRequest (@Min 1, @Max 5, @NotBlank), checked here
        // so the player gets a friendly message instead of an error page
        if (rating == null || rating < 1 || rating > 5) {
            redirect.addFlashAttribute("flashError", "Please pick a rating from 1 to 5.");
            return "redirect:/player/teams/" + teamId;
        }
        if (comment.isBlank()) {
            redirect.addFlashAttribute("flashError", "Please write a short comment.");
            return "redirect:/player/teams/" + teamId;
        }
        try {
            // ReviewService checks that I'm an APPROVED member of this team before saving (400 if not)
            reviewService.create(playerId, teamId, new ReviewRequest(rating, comment));
            redirect.addFlashAttribute("message", "Thanks! Your review was posted.");
        } catch (ResponseStatusException e) {
            redirect.addFlashAttribute("flashError", e.getReason());
        }
        return "redirect:/player/teams/" + teamId;
    }

    // POST /player/reviews/{reviewId}/delete -> remove one of MY reviews (from the My Teams page)
    @PostMapping("/reviews/{reviewId}/delete")
    public String deleteReview(@PathVariable Long reviewId,
                               HttpSession session,
                               RedirectAttributes redirect) {
        Long playerId = currentPlayerId(session);
        if (playerId == null) {
            return "redirect:/player/login";
        }
        try {
            // The service only finds reviews this player wrote, so you can't delete someone else's
            reviewService.deleteReview(playerId, reviewId);
            redirect.addFlashAttribute("message", "Your review was deleted.");
        } catch (ResponseStatusException e) {
            redirect.addFlashAttribute("flashError", e.getReason());
        }
        return "redirect:/player/my-teams";
    }


    // One place that sets up the profile form, used for both "create" and "edit"
    private String showProfileForm(Model model, Player player, String formTitle, String formAction) {
        model.addAttribute("player", player);
        model.addAttribute("formTitle", formTitle);
        model.addAttribute("formAction", formAction);
        model.addAttribute("skillLevels", SKILL_LEVELS);
        return "player/profile-form";
    }

    // Looks up a team's name from its ID (used by the My Teams page)
    private String teamName(Long teamId) {
        return teamBrowseService.getTeam(teamId).teamName();
    }

    // Reads the logged-in player's ID out of the session, or null if nobody is logged in
    private Long currentPlayerId(HttpSession session) {
        Object id = session.getAttribute(SESSION_PLAYER_ID);
        return (id instanceof Long playerId) ? playerId : null;
    }
}
