package com.tracker.jobtracker.controller;

import com.tracker.jobtracker.model.ApplicationStatus;
import com.tracker.jobtracker.model.JobApplication;
import com.tracker.jobtracker.model.User;
import com.tracker.jobtracker.service.JobApplicationService;
import com.tracker.jobtracker.service.ReminderService;
import com.tracker.jobtracker.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.time.LocalDate;

@Controller
public class JobApplicationController {

    private final JobApplicationService service;
    private final ReminderService reminderService;
    private final UserService userService;

    public JobApplicationController(JobApplicationService service,
                                    ReminderService reminderService,
                                    UserService userService) {
        this.service = service;
        this.reminderService = reminderService;
        this.userService = userService;
    }

    @GetMapping("/")
    public String dashboard(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) ApplicationStatus status,
            @RequestParam(required = false) String type,
            Principal principal,
            Model model) {

        User currentUser = userService.getByEmail(principal.getName());

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("applications", service.searchApplicationsForUser(currentUser, keyword, status, type));
        model.addAttribute("allApplications", service.searchApplicationsForUser(currentUser, null, null, null));
        model.addAttribute("stats", service.getDashboardStatsForUser(currentUser));
        model.addAttribute("statuses", ApplicationStatus.values());
        model.addAttribute("reminders", reminderService.getAllRemindersForUser(currentUser));
        model.addAttribute("dueReminderCount", reminderService.getDueCountForUser(currentUser));
        model.addAttribute("today", LocalDate.now());
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedType", type);
        return "index";
    }

    @GetMapping("/applications/new")
    public String showCreateForm(Principal principal, Model model) {
        User currentUser = userService.getByEmail(principal.getName());

        JobApplication application = new JobApplication();
        application.setAppliedDate(LocalDate.now());
        application.setStatus(ApplicationStatus.APPLIED);
        application.setApplicationType("Internship");

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("application", application);
        model.addAttribute("statuses", ApplicationStatus.values());
        model.addAttribute("pageTitle", "Add New Application");
        return "application-form";
    }

    @PostMapping("/applications/save")
    public String saveApplication(
            @Valid @ModelAttribute("application") JobApplication application,
            BindingResult result,
            Principal principal,
            Model model,
            RedirectAttributes redirectAttributes) {

        User currentUser = userService.getByEmail(principal.getName());

        if (result.hasErrors()) {
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("statuses", ApplicationStatus.values());
            model.addAttribute("pageTitle", application.getId() == null ? "Add New Application" : "Edit Application");
            return "application-form";
        }

        boolean isNew = (application.getId() == null);
        service.saveForUser(application, currentUser);
        redirectAttributes.addFlashAttribute("successMessage",
                isNew ? "Application added successfully!" : "Application updated successfully!");
        return "redirect:/";
    }

    @GetMapping("/applications/edit/{id}")
    public String showEditForm(@PathVariable Long id, Principal principal, Model model) {
        User currentUser = userService.getByEmail(principal.getName());
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("application", service.getByIdForUser(id, currentUser));
        model.addAttribute("statuses", ApplicationStatus.values());
        model.addAttribute("pageTitle", "Edit Application");
        return "application-form";
    }

    @PostMapping("/applications/delete/{id}")
    public String deleteApplication(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        User currentUser = userService.getByEmail(principal.getName());
        service.deleteByIdForUser(id, currentUser);
        redirectAttributes.addFlashAttribute("successMessage", "Application deleted.");
        return "redirect:/";
    }

    @GetMapping("/applications/export")
    public ResponseEntity<byte[]> exportCsv(Principal principal) {
        User currentUser = userService.getByEmail(principal.getName());
        byte[] csvBytes = service.generateCsvForUser(currentUser).getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=job-applications.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csvBytes);
    }
}