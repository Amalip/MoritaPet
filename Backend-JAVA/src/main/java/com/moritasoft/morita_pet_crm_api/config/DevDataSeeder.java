package com.moritasoft.morita_pet_crm_api.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.moritasoft.morita_pet_crm_api.companies.Company;
import com.moritasoft.morita_pet_crm_api.companies.CompanyRepository;
import com.moritasoft.morita_pet_crm_api.users.Role;
import com.moritasoft.morita_pet_crm_api.users.User;
import com.moritasoft.morita_pet_crm_api.users.UserRepository;

@Component
@Profile({"default", "dev"})
public class DevDataSeeder implements ApplicationRunner {

    private static final String COMPANY_NAME = "MoritaTest";
    private static final String COMPANY_SLUG = "morita-test";
    private static final String PRIMARY_COLOR = "#A86B38";
    private static final String SECONDARY_COLOR = "#2D3138";
    private static final String ADMIN_FULL_NAME = "Administrador";
    private static final String ADMIN_USERNAME = "Amalip";
    private static final String ADMIN_PASSWORD = "admin123";

    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DevDataSeeder(
            CompanyRepository companyRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (companyRepository.count() != 0) {
            return;
        }

        Company company = companyRepository.save(new Company(
                COMPANY_NAME,
                COMPANY_SLUG,
                null,
                PRIMARY_COLOR,
                SECONDARY_COLOR,
                true));

        userRepository.save(new User(
                company,
                ADMIN_FULL_NAME,
                ADMIN_USERNAME,
                passwordEncoder.encode(ADMIN_PASSWORD),
                Role.ADMIN,
                true));
    }
}
