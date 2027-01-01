package com.tracker.jobtracker.service;

import com.tracker.jobtracker.model.InterviewRound;
import com.tracker.jobtracker.model.JobApplication;
import com.tracker.jobtracker.model.User;
import com.tracker.jobtracker.repository.InterviewRoundRepository;
import com.tracker.jobtracker.repository.JobApplicationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InterviewRoundService {

    private final InterviewRoundRepository roundRepository;
    private final JobApplicationRepository applicationRepository;

    public InterviewRoundService(InterviewRoundRepository roundRepository,
                                 JobApplicationRepository applicationRepository) {
        this.roundRepository = roundRepository;
        this.applicationRepository = applicationRepository;
    }

    public List<InterviewRound> getRoundsForUser(Long applicationId, User user) {
        return roundRepository.findByApplicationIdAndApplicationUserIdOrderByInterviewDateAscIdAsc(
                applicationId, user.getId());
    }

    public InterviewRound getByIdForUser(Long roundId, User user) {
        return roundRepository.findByIdAndApplicationUserId(roundId, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Interview round not found with ID: " + roundId));
    }

    public InterviewRound saveRoundForUser(Long applicationId, InterviewRound formRound, User user) {
        JobApplication application = applicationRepository.findByIdAndUserId(applicationId, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Application not found with ID: " + applicationId));

        if (formRound.getId() != null) {
            InterviewRound existing = getByIdForUser(formRound.getId(), user);
            existing.setRoundName(formRound.getRoundName());
            existing.setStatus(formRound.getStatus());
            existing.setInterviewDate(formRound.getInterviewDate());
            existing.setMode(formRound.getMode());
            existing.setMeetingLink(formRound.getMeetingLink());
            existing.setQuestionsAsked(formRound.getQuestionsAsked());
            existing.setNotes(formRound.getNotes());
            return roundRepository.save(existing);
        }

        formRound.setApplication(application);
        return roundRepository.save(formRound);
    }

    public void deleteByIdForUser(Long roundId, User user) {
        InterviewRound existing = getByIdForUser(roundId, user);
        roundRepository.deleteById(existing.getId());
    }
}