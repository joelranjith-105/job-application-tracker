package com.tracker.jobtracker.controller;

import com.tracker.jobtracker.model.InterviewRound;
import com.tracker.jobtracker.model.InterviewStatus;
import com.tracker.jobtracker.model.JobApplication;
import com.tracker.jobtracker.model.User;
import com.tracker.jobtracker.service.InterviewRoundService;
import com.tracker.jobtracker.service.JobApplicationService;
import com.tracker.jobtracker.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/applications/{applicationId}/rounds")
public class InterviewRoundController {

    private final InterviewRoundService roundService;
    private final JobApplicationService applicationService;
    private final UserService userService;

    public InterviewRoundController(InterviewRoundService roundService,
                                    JobApplicationService applicationService,
                                    UserService userService) {
        this.roundService = roundService;
        this.applicationService = applicationService;
        this.userService = userService;
    }

    @GetMapping
    public String viewRounds(
            @PathVariable Long applicationId,
            @RequestParam(required = false) Long editId,
            Principal principal,
            Model model) {

        User currentUser = userService.getByEmail(principal.getName());
        JobApplication application = applicationService.getByIdForUser(applicationId, currentUser);
        InterviewRound roundForm = new InterviewRound();

        if (editId != null) {
            InterviewRound existing = roundService.getByIdForUser(editId, currentUser);
            if (existing.getApplication().getId().equals(applicationId)) {
                roundForm = existing;
            }
        }

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("jobApp", application);
        model.addAttribute("rounds", roundService.getRoundsForUser(applicationId, currentUser));
        model.addAttribute("roundForm", roundForm);
        model.addAttribute("interviewStatuses", InterviewStatus.values());
        return "interview-rounds";
    }

    @PostMapping("/save")
    public String saveRound(
            @PathVariable Long applicationId,
            @Valid @ModelAttribute("roundForm") InterviewRound roundForm,
            BindingResult result,
            Principal principal,
            Model model,
            RedirectAttributes redirectAttributes) {

        User currentUser = userService.getByEmail(principal.getName());

        if (result.hasErrors()) {
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("jobApp", applicationService.getByIdForUser(applicationId, currentUser));
            model.addAttribute("rounds", roundService.getRoundsForUser(applicationId, currentUser));
            model.addAttribute("interviewStatuses", InterviewStatus.values());
            return "interview-rounds";
        }

        boolean isNew = (roundForm.getId() == null);
        roundService.saveRoundForUser(applicationId, roundForm, currentUser);
        redirectAttributes.addFlashAttribute("successMessage",
                isNew ? "Interview round added!" : "Interview round updated!");
        return "redirect:/applications/" + applicationId + "/rounds";
    }

    @PostMapping("/delete/{roundId}")
    public String deleteRound(
            @PathVariable Long applicationId,
            @PathVariable Long roundId,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        User currentUser = userService.getByEmail(principal.getName());
        roundService.deleteByIdForUser(roundId, currentUser);
        redirectAttributes.addFlashAttribute("successMessage", "Interview round deleted.");
        return "redirect:/applications/" + applicationId + "/rounds";
    }
}