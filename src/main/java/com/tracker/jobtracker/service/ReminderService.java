package com.tracker.jobtracker.service;

import com.tracker.jobtracker.model.JobApplication;
import com.tracker.jobtracker.model.Reminder;
import com.tracker.jobtracker.model.User;
import com.tracker.jobtracker.repository.JobApplicationRepository;
import com.tracker.jobtracker.repository.ReminderRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ReminderService {

    private final ReminderRepository reminderRepository;
    private final JobApplicationRepository applicationRepository;

    public ReminderService(ReminderRepository reminderRepository,
                           JobApplicationRepository applicationRepository) {
        this.reminderRepository = reminderRepository;
        this.applicationRepository = applicationRepository;
    }

    public List<Reminder> getAllRemindersForUser(User user) {
        return reminderRepository.findAllByUserIdOrdered(user.getId());
    }

    public long getDueCountForUser(User user) {
        return reminderRepository.countByApplicationUserIdAndCompletedFalseAndReminderDateLessThanEqual(
                user.getId(), LocalDate.now());
    }

    public void createReminderForUser(Long applicationId, LocalDate reminderDate, String message, User user) {
        JobApplication application = applicationRepository.findByIdAndUserId(applicationId, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Application not found with ID: " + applicationId));

        Reminder reminder = new Reminder();
        reminder.setApplication(application);
        reminder.setReminderDate(reminderDate);
        reminder.setMessage(message.trim());
        reminder.setCompleted(false);
        reminderRepository.save(reminder);
    }

    public void toggleCompletedForUser(Long id, User user) {
        Reminder reminder = reminderRepository.findByIdAndApplicationUserId(id, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Reminder not found with ID: " + id));
        reminder.setCompleted(!reminder.isCompleted());
        reminderRepository.save(reminder);
    }

    public void deleteByIdForUser(Long id, User user) {
        Reminder reminder = reminderRepository.findByIdAndApplicationUserId(id, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Reminder not found with ID: " + id));
        reminderRepository.deleteById(reminder.getId());
    }
}