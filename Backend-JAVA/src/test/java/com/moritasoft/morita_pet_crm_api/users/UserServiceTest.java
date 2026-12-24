package com.moritasoft.morita_pet_crm_api.users;

import static com.moritasoft.morita_pet_crm_api.TestFixtures.COMPANY_ID;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.PAGE_NUMBER;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.PAGE_SIZE;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.PAGE_TOTAL_ELEMENTS;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.PAGE_TOTAL_PAGES;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.USER_CREATED_AT;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.USER_ID;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.USERNAME;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.USER_FULL_NAME;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.moritasoft.morita_pet_crm_api.TestFixtures;
import com.moritasoft.morita_pet_crm_api.utils.ApiMessages;
import com.moritasoft.morita_pet_crm_api.utils.PagedResponse;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Nested
    class ListByCompanyTests {

        @Test
        void listByCompany_shouldReturnUsersList() {
            // GIVEN
            Pageable pageable = PageRequest.of(PAGE_NUMBER, PAGE_SIZE);
            User user = TestFixtures.activeUser(TestFixtures.activeCompany());
            Page<User> page = new PageImpl<>(List.of(user), pageable, PAGE_TOTAL_ELEMENTS);
            when(userRepository.findAllByCompanyId(COMPANY_ID, pageable)).thenReturn(page);

            // WHEN
            PagedResponse<UserResponse> response =
                    userService.listByCompany(COMPANY_ID, pageable);

            // THEN
            assertThat(response.content()).hasSize(PAGE_TOTAL_ELEMENTS);
            assertThat(response.content().getFirst().id()).isEqualTo(USER_ID);
            assertThat(response.content().getFirst().fullName()).isEqualTo(USER_FULL_NAME);
            assertThat(response.content().getFirst().username()).isEqualTo(USERNAME);
            assertThat(response.content().getFirst().role()).isEqualTo(Role.ADMIN);
            assertThat(response.content().getFirst().active()).isTrue();
            assertThat(response.content().getFirst().createdAt()).isEqualTo(USER_CREATED_AT);
            assertThat(response.page()).isEqualTo(PAGE_NUMBER);
            assertThat(response.size()).isEqualTo(PAGE_SIZE);
            assertThat(response.totalElements()).isEqualTo(PAGE_TOTAL_ELEMENTS);
            assertThat(response.totalPages()).isEqualTo(PAGE_TOTAL_PAGES);
            assertThat(response.first()).isTrue();
            assertThat(response.last()).isTrue();

            verify(userRepository).findAllByCompanyId(COMPANY_ID, pageable);
        }

        @Test
        void listByCompany_shouldReturnEmptyUsersList() {
            // GIVEN
            Pageable pageable = PageRequest.of(PAGE_NUMBER, PAGE_SIZE);
            when(userRepository.findAllByCompanyId(COMPANY_ID, pageable))
                    .thenReturn(Page.empty(pageable));

            // WHEN
            PagedResponse<UserResponse> response =
                    userService.listByCompany(COMPANY_ID, pageable);

            // THEN
            assertThat(response.content()).isEmpty();
            assertThat(response.page()).isEqualTo(PAGE_NUMBER);
            assertThat(response.size()).isEqualTo(PAGE_SIZE);
            assertThat(response.totalElements()).isZero();
            assertThat(response.totalPages()).isZero();
            assertThat(response.first()).isTrue();
            assertThat(response.last()).isTrue();

            verify(userRepository).findAllByCompanyId(COMPANY_ID, pageable);
        }

        @Test
        void listByCompany_shouldRejectInvalidSort() {
            // GIVEN
            Pageable pageable = PageRequest.of(
                    PAGE_NUMBER,
                    PAGE_SIZE,
                    Sort.by("password"));

            // WHEN & THEN
            assertThatThrownBy(() -> userService.listByCompany(COMPANY_ID, pageable))
                    .isInstanceOf(ResponseStatusException.class)
                    .satisfies(ex -> {
                        ResponseStatusException rse = (ResponseStatusException) ex;
                        assertThat(rse.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
                        assertThat(rse.getReason()).isEqualTo(ApiMessages.INVALID_SORT_PARAMETER);
                    });

            verifyNoInteractions(userRepository);
        }
    }
}
