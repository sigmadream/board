package com.sangkon.bbs.config;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;

import com.sangkon.admin.service.AdminAccountService;
import com.sangkon.admin.service.VisitCounterService;
import com.sangkon.bbs.dto.UserAccountDto;
import com.sangkon.bbs.service.UserAccountService;
import com.sangkon.config.SecurityConfig;
import java.util.Optional;
import org.mockito.Mockito;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.event.annotation.BeforeTestMethod;

@Import(SecurityConfig.class)
@TestConfiguration
public class TestSecurityConfig {

  private final UserAccountService userAccountService =
      Mockito.mock(UserAccountService.class);
  private final AdminAccountService adminAccountService =
      Mockito.mock(AdminAccountService.class);
  private final VisitCounterService visitCounterService =
      Mockito.mock(VisitCounterService.class);

  @Bean
  public UserAccountService userAccountService() {
    return userAccountService;
  }

  @Bean
  public AdminAccountService adminAccountService() {
    return adminAccountService;
  }

  @Bean
  public VisitCounterService visitCounterService() {
    return visitCounterService;
  }

  @BeforeTestMethod
  public void securitySetUp() {
    Mockito.reset(userAccountService, adminAccountService);
    given(adminAccountService.searchUser(anyString()))
        .willReturn(Optional.empty());
    given(userAccountService.searchUser(anyString()))
        .willReturn(Optional.of(createUserAccountDto()));
    given(userAccountService.saveUser(anyString(), anyString(), anyString(),
                                      anyString(), anyString()))
        .willReturn(createUserAccountDto());
  }

  private UserAccountDto createUserAccountDto() {
    return UserAccountDto.of("sdTest", "password", "sdTest@test.com", "SDTest",
                             "Mee?");
  }
}
