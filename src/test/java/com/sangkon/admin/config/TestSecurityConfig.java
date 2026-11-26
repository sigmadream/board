package com.sangkon.admin.config;

import com.sangkon.admin.domain.constant.RoleType;
import com.sangkon.admin.dto.AdminAccountDto;
import com.sangkon.admin.service.AdminAccountService;
import com.sangkon.bbs.service.UserAccountService;
import com.sangkon.config.SecurityConfig;
import org.mockito.Mockito;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.event.annotation.BeforeTestMethod;

import java.util.Optional;
import java.util.Set;

import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;

@Import(SecurityConfig.class)
@TestConfiguration
public class TestSecurityConfig {

    private final AdminAccountService adminAccountService = Mockito.mock(AdminAccountService.class);
    private final UserAccountService userAccountService = Mockito.mock(UserAccountService.class);

    @Bean
    public AdminAccountService adminAccountService() {
        return adminAccountService;
    }

    @Bean
    public UserAccountService userAccountService() {
        return userAccountService;
    }

    @BeforeTestMethod
    public void securitySetup() {
        Mockito.reset(adminAccountService, userAccountService);
        given(adminAccountService.searchUser(anyString()))
                .willReturn(Optional.of(createAdminAccountDto()));
        given(adminAccountService.saveUser(anyString(), anyString(), anySet(), anyString(), anyString(), anyString()))
                .willReturn(createAdminAccountDto());
    }

    private AdminAccountDto createAdminAccountDto() {
        return AdminAccountDto.of(
                "sdTest",
                "pw",
                Set.of(RoleType.USER),
                "sd-test@email.com",
                "sd-test",
                "test memo"
        );
    }

}
