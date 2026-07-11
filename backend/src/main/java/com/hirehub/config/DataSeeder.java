package com.hirehub.config;

import com.hirehub.auth.Role;
import com.hirehub.auth.User;
import com.hirehub.auth.UserRepository;
import com.hirehub.job.Job;
import com.hirehub.job.JobRepository;
import com.hirehub.job.JobStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds demo data the first time the app starts on an empty database (dev profile only).
 *
 * A CommandLineRunner bean runs once, right after the app is fully started.
 * Ready-made logins for demoing:
 *   recruiter@demo.com / password123   (RECRUITER)
 *   candidate@demo.com / password123   (CANDIDATE)
 */
@Component
@Profile("dev")
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return; // already seeded on a previous run
        }

        User recruiter = userRepository.save(User.builder()
                .email("recruiter@demo.com")
                .password(passwordEncoder.encode("password123"))
                .fullName("Demo Recruiter")
                .role(Role.RECRUITER)
                .build());

        userRepository.save(User.builder()
                .email("candidate@demo.com")
                .password(passwordEncoder.encode("password123"))
                .fullName("Demo Candidate")
                .role(Role.CANDIDATE)
                .build());

        jobRepository.save(Job.builder()
                .title("Java Backend Developer")
                .description("Build Spring Boot microservices and REST APIs on AWS.")
                .location("Visakhapatnam")
                .skills("Java,Spring Boot,Microservices,AWS")
                .employmentType("FULL_TIME")
                .minSalary(600000.0).maxSalary(1200000.0)
                .status(JobStatus.OPEN)
                .recruiter(recruiter)
                .build());

        jobRepository.save(Job.builder()
                .title("Full Stack Engineer (Java + React)")
                .description("Java/Spring backend with a React frontend.")
                .location("Hyderabad")
                .skills("Java,Spring Boot,React,JavaScript")
                .employmentType("FULL_TIME")
                .minSalary(800000.0).maxSalary(1500000.0)
                .status(JobStatus.OPEN)
                .recruiter(recruiter)
                .build());
    }
}
