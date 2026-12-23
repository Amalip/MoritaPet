package com.moritasoft.morita_pet_crm_api.users;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.moritasoft.morita_pet_crm_api.auth.AuthenticatedUser;
import com.moritasoft.morita_pet_crm_api.utils.ApiEndpoints;
import com.moritasoft.morita_pet_crm_api.utils.PagedResponse;
import com.moritasoft.morita_pet_crm_api.utils.PaginationConstants;
import com.moritasoft.morita_pet_crm_api.utils.SecurityConstants;

@RestController
@RequestMapping(ApiEndpoints.USERS)
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    @PreAuthorize(SecurityConstants.USER_LIST_PRE_AUTHORIZE)
    public PagedResponse<UserResponse> listUsers(
            @AuthenticationPrincipal AuthenticatedUser currentUser,
            @PageableDefault(
                    size = PaginationConstants.DEFAULT_PAGE_SIZE,
                    sort = PaginationConstants.CREATED_AT_SORT,
                    direction = Sort.Direction.ASC) Pageable pageable) {
        return userService.listByCompany(currentUser.companyId(), pageable);
    }
}
