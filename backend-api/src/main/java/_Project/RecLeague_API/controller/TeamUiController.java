
package _Project.RecLeague_API.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import _Project.RecLeague_API.dto.OpenSpotRequest;
import _Project.RecLeague_API.dto.OpenSpotResponse;
import _Project.RecLeague_API.dto.ReviewReplyRequest;
import _Project.RecLeague_API.dto.TeamRequest;
import _Project.RecLeague_API.dto.TeamResponse;
import _Project.RecLeague_API.service.GameService;
import _Project.RecLeague_API.service.OpenSpotService;
import _Project.RecLeague_API.service.ReviewService;
import _Project.RecLeague_API.service.RosterService;
import _Project.RecLeague_API.service.TeamService;
import jakarta.validation.Valid;

@Controller
public class TeamUiController {

    private final TeamService teamService;
    private final OpenSpotService openSpotService;
    private final GameService gameService;
    private final RosterService rosterService;
    private final ReviewService reviewService;

    public TeamUiController(TeamService teamService,
                            OpenSpotService openSpotService,
                            GameService gameService,
                            RosterService rosterService,
                            ReviewService reviewService) {

        this.teamService = teamService;
        this.openSpotService = openSpotService;
        this.gameService = gameService;
        this.rosterService = rosterService;
        this.reviewService = reviewService;
    }

    // US-5: View teams
    @GetMapping("/captains/{captainId}/teams")
    public String manageTeams(@PathVariable Long captainId,
                              Model model) {

        model.addAttribute("captainId", captainId);
        model.addAttribute("teams", teamService.listTeams(captainId));

        return "manage-teams";
    }

    // US-5: Create team
    @PostMapping("/captains/{captainId}/teams")
    public String createTeam(@PathVariable Long captainId,
                             @Valid @ModelAttribute TeamRequest request,
                             BindingResult result,
                             Model model) {

        if (result.hasErrors()) {
            model.addAttribute("captainId", captainId);
            model.addAttribute("teams", teamService.listTeams(captainId));
            model.addAttribute("error", "Please enter valid team information.");

            return "manage-teams";
        }

        teamService.create(captainId, request);

        return "redirect:/captains/" + captainId + "/teams";
    }

    // US-5: Update team
    @PostMapping("/captains/{captainId}/teams/{teamId}/edit")
    public String updateTeam(@PathVariable Long captainId,
                             @PathVariable Long teamId,
                             @Valid @ModelAttribute TeamRequest request,
                             BindingResult result,
                             RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute(
                    "error", "Please enter valid team information.");

            return "redirect:/captains/" + captainId + "/teams";
        }

        try {
            teamService.update(captainId, teamId, request);

        } catch (ResponseStatusException e) {
            redirectAttributes.addFlashAttribute(
                    "error", "The selected team could not be found.");
        }

        return "redirect:/captains/" + captainId + "/teams";
    }

    // US-5: Delete team
    @PostMapping("/captains/{captainId}/teams/delete")
    public String deleteTeam(@PathVariable Long captainId,
                             @RequestParam Long teamToRemove,
                             RedirectAttributes redirectAttributes) {

        try {
            teamService.delete(captainId, teamToRemove);

        } catch (ResponseStatusException e) {
            redirectAttributes.addFlashAttribute(
                    "error", "The selected team could not be found.");
        }

        return "redirect:/captains/" + captainId + "/teams";
    }

    // US-6: View open spots and games
    @GetMapping("/captains/{captainId}/spots")
    public String manageSpots(@PathVariable Long captainId,
                              Model model) {

        List<TeamResponse> teams = teamService.listTeams(captainId);
        List<OpenSpotResponse> spots = new ArrayList<>();

        for (TeamResponse team : teams) {
            spots.addAll(openSpotService.listSpots(captainId, team.id()));
        }

        model.addAttribute("captainId", captainId);
        model.addAttribute("teams", teams);
        model.addAttribute("spots", spots);

        return "post-open-spots";
    }

    // US-6: Create open spot
    @PostMapping("/captains/{captainId}/spots")
    public String createSpot(@PathVariable Long captainId,
                             @RequestParam Long teamId,
                             @Valid @ModelAttribute OpenSpotRequest request,
                             BindingResult result,
                             RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute(
                    "error", "Please enter valid open spot information.");

            return "redirect:/captains/" + captainId + "/spots";
        }

        try {
            openSpotService.create(captainId, teamId, request);

        } catch (ResponseStatusException e) {
            redirectAttributes.addFlashAttribute("error", e.getReason());
        }

        return "redirect:/captains/" + captainId + "/spots";
    }

    // US-6: Update open spot
    @PostMapping("/captains/{captainId}/spots/{teamId}/{spotId}/edit")
    public String updateSpot(@PathVariable Long captainId,
                             @PathVariable Long teamId,
                             @PathVariable Long spotId,
                             @Valid @ModelAttribute OpenSpotRequest request,
                             BindingResult result,
                             RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute(
                    "error", "Please enter valid open spot information.");

            return "redirect:/captains/" + captainId + "/spots";
        }

        try {
            openSpotService.update(captainId, teamId, spotId, request);

        } catch (ResponseStatusException e) {
            redirectAttributes.addFlashAttribute("error", e.getReason());
        }

        return "redirect:/captains/" + captainId + "/spots";
    }

    // US-6: Close open spot or game opening
    @PostMapping("/captains/{captainId}/spots/{teamId}/{spotId}/close")
    public String closeSpot(@PathVariable Long captainId,
                            @PathVariable Long teamId,
                            @PathVariable Long spotId,
                            RedirectAttributes redirectAttributes) {

        try {
            openSpotService.close(captainId, teamId, spotId);

        } catch (ResponseStatusException e) {
            redirectAttributes.addFlashAttribute("error", e.getReason());
        }

        return "redirect:/captains/" + captainId + "/spots";
    }

    // US-6: Delete a closed posting
    @PostMapping("/captains/{captainId}/spots/{teamId}/{spotId}/delete")
    public String deleteClosedSpot(@PathVariable Long captainId,
                                   @PathVariable Long teamId,
                                   @PathVariable Long spotId,
                                   RedirectAttributes redirectAttributes) {

        try {
            openSpotService.deleteClosed(captainId, teamId, spotId);

            redirectAttributes.addFlashAttribute(
                    "success", "Closed posting deleted successfully.");

        } catch (ResponseStatusException e) {
            redirectAttributes.addFlashAttribute("error", e.getReason());
        }

        return "redirect:/captains/" + captainId + "/spots";
    }

    // US-6: Create game
    @PostMapping("/captains/{captainId}/games")
    public String createGame(@PathVariable Long captainId,
                             @RequestParam Long teamId,
                             @Valid @ModelAttribute OpenSpotRequest request,
                             BindingResult result,
                             RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute(
                    "error", "Please enter valid game information.");

            return "redirect:/captains/" + captainId + "/spots";
        }

        try {
            gameService.create(captainId, teamId, request);

        } catch (ResponseStatusException e) {
            redirectAttributes.addFlashAttribute("error", e.getReason());
        }

        return "redirect:/captains/" + captainId + "/spots";
    }

    // US-7: View roster and pending join requests
    @GetMapping("/captains/{captainId}/roster")
    public String viewRoster(@PathVariable Long captainId,
                             @RequestParam(required = false) Long teamId,
                             Model model) {

        List<TeamResponse> teams = teamService.listTeams(captainId);
        TeamResponse selectedTeam = null;

        if (!teams.isEmpty()) {
            if (teamId == null) {
                selectedTeam = teams.get(0);
            } else {
                selectedTeam = teams.stream()
                        .filter(team -> team.id().equals(teamId))
                        .findFirst()
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Team not found."));
            }
        }

        model.addAttribute("captainId", captainId);
        model.addAttribute("teams", teams);
        model.addAttribute("selectedTeam", selectedTeam);

        if (selectedTeam != null) {
            model.addAttribute(
                    "members",
                    rosterService.roster(captainId, selectedTeam.id()));

            model.addAttribute(
                    "requests",
                    rosterService.pendingRequests(captainId, selectedTeam.id()));
        }

        return "roster";
    }

    // US-7: Approve join request
    @PostMapping("/captains/{captainId}/teams/{teamId}/requests/{requestId}/approve")
    public String approveRequest(@PathVariable Long captainId,
                                 @PathVariable Long teamId,
                                 @PathVariable Long requestId) {

        rosterService.approve(captainId, teamId, requestId);

        return "redirect:/captains/" + captainId + "/roster?teamId=" + teamId;
    }

    // US-7: Decline join request
    @PostMapping("/captains/{captainId}/teams/{teamId}/requests/{requestId}/decline")
    public String declineRequest(@PathVariable Long captainId,
                                 @PathVariable Long teamId,
                                 @PathVariable Long requestId) {

        rosterService.decline(captainId, teamId, requestId);

        return "redirect:/captains/" + captainId + "/roster?teamId=" + teamId;
    }

    // US-8: View team reviews
    @GetMapping("/captains/{captainId}/reviews")
    public String viewReviews(@PathVariable Long captainId,
                              @RequestParam(required = false) Long teamId,
                              Model model) {

        List<TeamResponse> teams = teamService.listTeams(captainId);
        TeamResponse selectedTeam = null;

        if (!teams.isEmpty()) {
            if (teamId == null) {
                selectedTeam = teams.get(0);
            } else {
                selectedTeam = teams.stream()
                        .filter(team -> team.id().equals(teamId))
                        .findFirst()
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Team not found."));
            }
        }

        model.addAttribute("captainId", captainId);
        model.addAttribute("teams", teams);
        model.addAttribute("selectedTeam", selectedTeam);

        model.addAttribute(
                "reviews",
                selectedTeam == null
                        ? List.of()
                        : reviewService.listReviews(selectedTeam.id()));

        return "reviews";
    }

    // US-8: Reply to review
    @PostMapping("/captains/{captainId}/teams/{teamId}/reviews/{reviewId}/reply")
    public String replyReview(@PathVariable Long captainId,
                              @PathVariable Long teamId,
                              @PathVariable Long reviewId,
                              @RequestParam String captainReply,
                              RedirectAttributes redirectAttributes) {

        if (captainReply.isBlank() || captainReply.length() > 2000) {
            redirectAttributes.addFlashAttribute(
                    "error", "Please enter a reply of 1 to 2000 characters.");

        } else {
            try {
                reviewService.reply(
                        captainId,
                        teamId,
                        reviewId,
                        new ReviewReplyRequest(captainReply));

                redirectAttributes.addFlashAttribute(
                        "success", "Your reply was saved.");

            } catch (ResponseStatusException e) {
                redirectAttributes.addFlashAttribute("error", e.getReason());
            }
        }

        return "redirect:/captains/" + captainId + "/reviews?teamId=" + teamId;
    }
}
