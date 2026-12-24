package com.moritasoft.morita_pet_crm_api.users;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.moritasoft.morita_pet_crm_api.utils.PagedResponse;
import com.moritasoft.morita_pet_crm_api.utils.PaginationSortValidator;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public PagedResponse<UserResponse> listByCompany(Long companyId, Pageable pageable) {
        PaginationSortValidator.validate(
                pageable,
                PaginationSortValidator.USER_SORT_PROPERTIES);

        Page<UserResponse> page = userRepository
                .findAllByCompanyId(companyId, pageable)
                .map(UserResponse::from);

        return PagedResponse.from(page);
    }
}
