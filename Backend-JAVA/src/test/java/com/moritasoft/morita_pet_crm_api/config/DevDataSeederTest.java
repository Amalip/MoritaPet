package com.moritasoft.morita_pet_crm_api.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Profile;

class DevDataSeederTest {

    @Test
    void devDataSeeder_shouldOnlyRunInDevProfile() {
        // GIVEN
        Profile profile = DevDataSeeder.class.getAnnotation(Profile.class);

        // THEN
        assertThat(profile).isNotNull();
        assertThat(profile.value()).containsExactly("dev");
    }
}
