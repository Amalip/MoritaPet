package com.moritasoft.morita_pet_crm_api;

import java.time.Instant;
import java.time.LocalDate;

import org.springframework.test.util.ReflectionTestUtils;

import com.moritasoft.morita_pet_crm_api.companies.Company;
import com.moritasoft.morita_pet_crm_api.owners.Owner;
import com.moritasoft.morita_pet_crm_api.pets.Pet;
import com.moritasoft.morita_pet_crm_api.users.Role;
import com.moritasoft.morita_pet_crm_api.users.User;

public final class TestFixtures {

    public static final Long COMPANY_ID = 100L;
    public static final Long OWNER_ID = 1L;
    public static final Long PET_ID = 10L;
    public static final Long USER_ID = 10L;
    public static final Long NON_EXISTENT_OWNER_ID = 999L;
    public static final Long NON_EXISTENT_PET_ID = 999L;
    public static final int PAGE_NUMBER = 0;
    public static final int PAGE_SIZE = 25;
    public static final int PAGE_TOTAL_ELEMENTS = 1;
    public static final int PAGE_TOTAL_PAGES = 1;

    public static final String COMPANY_NAME = "Morita Pet";
    public static final String COMPANY_SLUG = "morita-pet";
    public static final String COMPANY_LOGO = null;
    public static final String PRIMARY_COLOR = "#1E293B";
    public static final String SECONDARY_COLOR = "#38BDF8";
    public static final String OWNER_FULL_NAME = "Amalip";
    public static final String OWNER_FULL_NAME_UPDATED = OWNER_FULL_NAME + " UPDATED";
    public static final String PHONE_NUMBER = "+1234567890";
    public static final String EMAIL = "amalip@example.com";
    public static final String NOTES = "Some notes";
    public static final Instant LAST_VISITED = Instant.parse("2026-02-15T15:30:00Z");
    public static final String PET_NAME = "Morita";
    public static final String PET_NAME_UPDATED = "Maya";
    public static final String SPECIES = "Dog";
    public static final String BREED = "Yorkie";
    public static final LocalDate BIRTH_DATE = LocalDate.parse("2026-05-22");
    public static final String USER_FULL_NAME = "Admin MASVET";
    public static final String USERNAME = "admin";
    public static final String HASHED_PASSWORD = "$2a$10$hashedPassword";
    public static final String RAW_PASSWORD = "admin123";
    public static final long JWT_EXPIRATION_MS = 28_800_000L;
    public static final String CREATED_AT_PROPERTY = "createdAt";
    public static final Instant OWNER_CREATED_AT = Instant.parse("2026-01-10T10:00:00Z");
    public static final Instant PET_CREATED_AT = Instant.parse("2026-12-21T11:30:00Z");
    public static final Instant USER_CREATED_AT = Instant.parse("2026-01-10T10:00:00Z");

    private TestFixtures() {
    }

    public static Company activeCompany() {
        return activeCompany(COMPANY_ID);
    }

    public static Company activeCompany(Long id) {
        return company(id, true);
    }

    public static Company company(Long id, boolean active) {
        Company company = new Company(
                COMPANY_NAME,
                COMPANY_SLUG,
                COMPANY_LOGO,
                PRIMARY_COLOR,
                SECONDARY_COLOR,
                active);
        ReflectionTestUtils.setField(company, "id", id);
        return company;
    }

    public static Owner owner() {
        return owner(OWNER_ID, activeCompany());
    }

    public static Owner owner(Long id, Company company) {
        Owner owner = new Owner(
                company,
                OWNER_FULL_NAME,
                PHONE_NUMBER,
                EMAIL,
                NOTES,
                LAST_VISITED);
        ReflectionTestUtils.setField(owner, "id", id);
        ReflectionTestUtils.setField(owner, CREATED_AT_PROPERTY, OWNER_CREATED_AT);
        return owner;
    }

    public static Pet pet() {
        return pet(PET_ID, owner());
    }

    public static Pet pet(Long id, Owner owner) {
        Pet pet = new Pet(PET_NAME, SPECIES, BREED, BIRTH_DATE, owner);
        ReflectionTestUtils.setField(pet, "id", id);
        ReflectionTestUtils.setField(pet, CREATED_AT_PROPERTY, PET_CREATED_AT);
        return pet;
    }

    public static User activeUser(Company company) {
        return user(USER_ID, company, true);
    }

    public static User user(Long id, Company company, boolean active) {
        User user = new User(
                company,
                USER_FULL_NAME,
                USERNAME,
                HASHED_PASSWORD,
                Role.ADMIN,
                active);
        ReflectionTestUtils.setField(user, "id", id);
        ReflectionTestUtils.setField(user, CREATED_AT_PROPERTY, USER_CREATED_AT);
        return user;
    }
}
