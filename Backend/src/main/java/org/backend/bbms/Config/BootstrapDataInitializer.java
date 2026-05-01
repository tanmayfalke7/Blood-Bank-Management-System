package org.backend.bbms.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.entity.ComponentType;
import org.backend.bbms.entity.Donor;
import org.backend.bbms.entity.User;
import org.backend.bbms.repositories.ComponentTypeRepository;
import org.backend.bbms.repositories.DonorRepository;
import org.backend.bbms.repositories.UserRepository;
import org.backend.bbms.services.HospitalService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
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
    private final ComponentTypeRepository componentTypeRepository;
    private final PasswordEncoder passwordEncoder;
    private final HospitalService hospitalService;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        ensureAdminAccount();
        backfillLegacyEmailVerification();
        ensureDefaultComponentTypes();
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
                    .emailVerified(true)
                    .passwordResetVersion(0)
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
        if (!admin.isEmailVerified()) {
            admin.setEmailVerified(true);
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

    private void backfillLegacyEmailVerification() {
        List<User> users = userRepository.findAll();
        int verified = 0;

        for (User user : users) {
            if (!user.isEmailVerified() && user.getEmailVerificationSentAt() == null) {
                user.setEmailVerified(true);
                userRepository.save(user);
                verified++;
            }
        }

        if (verified > 0) {
            log.info("Marked {} legacy users as email verified", verified);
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
                    .eligible(false)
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

    private void ensureDefaultComponentTypes() {
        ensureComponentType(
                "Packed Red Blood Cells (PRBC)",
                "Red cell component separated from whole blood",
                BigDecimal.valueOf(2),
                BigDecimal.valueOf(6),
                42,
                "Store in blood bank refrigerator at 2-6 C with temperature monitoring");
        ensureComponentType(
                "Fresh Frozen Plasma (FFP)",
                "Plasma separated and frozen within 8 hours of collection",
                BigDecimal.valueOf(-25),
                BigDecimal.valueOf(-18),
                365,
                "Store in freezer at -18 C or below");
        ensureComponentType(
                "Platelet Concentrate",
                "Platelets separated from whole blood",
                BigDecimal.valueOf(20),
                BigDecimal.valueOf(24),
                5,
                "Store at 20-24 C with continuous agitation");
        ensureComponentType(
                "Cryoprecipitate",
                "Frozen component rich in fibrinogen and Factor VIII",
                BigDecimal.valueOf(-25),
                BigDecimal.valueOf(-18),
                365,
                "Store frozen at -18 C or below");
    }

    private void ensureComponentType(String name,
                                     String description,
                                     BigDecimal tempMin,
                                     BigDecimal tempMax,
                                     int expiryDays,
                                     String requirements) {
        ComponentType componentType = componentTypeRepository.findByName(name).orElse(null);
        if (componentType == null) {
            componentType = ComponentType.builder()
                    .name(name)
                    .description(description)
                    .storageTempMin(tempMin)
                    .storageTempMax(tempMax)
                    .defaultExpiryDays(expiryDays)
                    .storageRequirements(requirements)
                    .isActive(true)
                    .build();
            componentTypeRepository.save(componentType);
            log.info("Seeded component type: {}", name);
            return;
        }

        boolean changed = false;
        if (!Boolean.TRUE.equals(componentType.getIsActive())) {
            componentType.setIsActive(true);
            changed = true;
        }
        if (changed) {
            componentTypeRepository.save(componentType);
            log.info("Activated component type: {}", name);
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
