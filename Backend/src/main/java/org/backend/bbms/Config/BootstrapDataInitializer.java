package org.backend.bbms.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.entity.Donor;
import org.backend.bbms.entity.User;
import org.backend.bbms.repositories.DonorRepository;
import org.backend.bbms.repositories.UserRepository;
import org.backend.bbms.services.HospitalService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class BootstrapDataInitializer implements ApplicationRunner {

    private static final String ADMIN_EMAIL = "202301040103@mitaoe.ac.in";
    private static final String ADMIN_PASSWORD = "Admin@123";
    private static final String ADMIN_USERNAME = "202301040103";
    private static final String ADMIN_PHONE = "202301040103";

    private final UserRepository userRepository;
    private final DonorRepository donorRepository;
    private final PasswordEncoder passwordEncoder;
    private final HospitalService hospitalService;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        ensureAdminAccount();
        backfillDonorProfiles();
        backfillHospitalProfiles();
    }

    private void ensureAdminAccount() {
        User admin = userRepository.findByEmail(ADMIN_EMAIL);
        if (admin == null) {
            User newAdmin = User.builder()
                    .username(ADMIN_USERNAME)
                    .email(ADMIN_EMAIL)
                    .phone(uniquePhone(ADMIN_PHONE))
                    .password(passwordEncoder.encode(ADMIN_PASSWORD))
                    .roles(User.Roles.ADMIN)
                    .active(true)
                    .build();
            userRepository.save(newAdmin);
            log.info("Seeded default admin account: {}", ADMIN_EMAIL);
            return;
        }

        boolean changed = false;
        if (admin.getRoles() != User.Roles.ADMIN) {
            admin.setRoles(User.Roles.ADMIN);
            changed = true;
        }
        if (!admin.isActive()) {
            admin.setActive(true);
            changed = true;
        }
        if (admin.getPassword() == null || admin.getPassword().isBlank()) {
            admin.setPassword(passwordEncoder.encode(ADMIN_PASSWORD));
            changed = true;
        }
        if (changed) {
            userRepository.save(admin);
            log.info("Updated default admin account: {}", ADMIN_EMAIL);
        }
    }

    private void backfillDonorProfiles() {
        List<User> donorUsers = userRepository.findAllByRoles(User.Roles.DONOR);
        int created = 0;
        for (User user : donorUsers) {
            if (donorRepository.existsByUserUserId(user.getUserId())) {
                continue;
            }
            Donor donor = Donor.builder()
                    .user(user)
                    .name(user.getUsername())
                    .eligible(true)
                    .createdAt(LocalDate.now())
                    .age(0)
                    .build();
            donorRepository.save(donor);
            created++;
        }
        if (created > 0) {
            log.info("Backfilled {} donor profiles from users table", created);
        }
    }

    private void backfillHospitalProfiles() {
        List<User> hospitalUsers = userRepository.findAllByRoles(User.Roles.HOSPITAL);
        int ensured = 0;
        for (User user : hospitalUsers) {
            hospitalService.ensureHospitalProfile(user, user.getUsername());
            ensured++;
        }
        if (ensured > 0) {
            log.info("Ensured hospital profiles for {} hospital users", ensured);
        }
    }

    private String uniquePhone(String basePhone) {
        String phone = basePhone;
        int suffix = 1;
        while (userRepository.existsByPhone(phone)) {
            phone = basePhone + suffix++;
        }
        return phone;
    }
}
