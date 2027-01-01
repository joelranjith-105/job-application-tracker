package com.tracker.jobtracker.service;

import com.tracker.jobtracker.model.JobApplication;
import com.tracker.jobtracker.model.User;
import com.tracker.jobtracker.repository.JobApplicationRepository;
import com.tracker.jobtracker.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final JobApplicationRepository applicationRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       JobApplicationRepository applicationRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.applicationRepository = applicationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email.trim().toLowerCase());
    }

    public User registerUser(User user) {
        user.setFullName(user.getFullName().trim());
        user.setEmail(user.getEmail().trim().toLowerCase());
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("USER");

        User savedUser = userRepository.save(user);

        // Attach any existing sample applications (from before login was added) to the first registered user
        List<JobApplication> unassigned = applicationRepository.findByUserIsNull();
        if (!unassigned.isEmpty()) {
            for (JobApplication app : unassigned) {
                app.setUser(savedUser);
            }
            applicationRepository.saveAll(unassigned);
        }

        return savedUser;
    }

    public User getByEmail(String email) {
        return userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + email));
    }
}