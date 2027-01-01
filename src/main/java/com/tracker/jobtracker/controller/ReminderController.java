package com.tracker.jobtracker.controller;

import com.tracker.jobtracker.model.User;
import com.tracker.jobtracker.service.ReminderService;
import com.tracker.jobtracker.service.UserService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;

@Controller
@RequestMapping("/reminders")
public class ReminderController {

    private final ReminderService reminderService;
    private final UserService userService;

    public ReminderController(ReminderService reminderService, UserService userService) {
        this.reminderService = reminderService;
        this.userService = userService;
    }

    @PostMapping("/add")
    public String addReminder(
            @RequestParam(required = false) Long applicationId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate reminderDate,
            @RequestParam(required = false) String message,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        if (applicationId == null || reminderDate == null || message == null || message.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Please select an application, choose a date, and enter a reminder note.");
            return "redirect:/";
        }

        User currentUser = userService.getByEmail(principal.getName());
        reminderService.createReminderForUser(applicationId, reminderDate, message, currentUser);
        redirectAttributes.addFlashAttribute("successMessage", "Follow-up reminder added!");
        return "redirect:/";
    }

    @PostMapping("/toggle/{id}")
    public String toggleReminder(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        User currentUser = userService.getByEmail(principal.getName());
        reminderService.toggleCompletedForUser(id, currentUser);
        redirectAttributes.addFlashAttribute("successMessage", "Reminder status updated.");
        return "redirect:/";
    }

    @PostMapping("/delete/{id}")
    public String deleteReminder(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        User currentUser = userService.getByEmail(principal.getName());
        reminderService.deleteByIdForUser(id, currentUser);
        redirectAttributes.addFlashAttribute("successMessage", "Reminder deleted.");
        return "redirect:/";
    }
}