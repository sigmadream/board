package com.sangkon.admin.controller;

import com.sangkon.admin.config.GlobalControllerConfig;
import com.sangkon.admin.config.TestSecurityConfig;
import com.sangkon.admin.dto.UserAccountDto;
import com.sangkon.admin.service.UserAccountManagementService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.BDDMockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("컨트롤러 - 회원 관리")
@Import({TestSecurityConfig.class, GlobalControllerConfig.class})
@WebMvcTest(UserAccountManagementController.class)
class UserAccountManagementControllerTest {

    private final MockMvc mvc;

    @MockitoBean private UserAccountManagementService userAccountManagementService;


    public UserAccountManagementControllerTest(@Autowired MockMvc mvc) {
        this.mvc = mvc;
    }

    @WithMockUser(username = "tester", roles = "MANAGER")
    @DisplayName("[view][GET] 회원 관리 페이지 - 정상 호출")
    @Test
    void givenNothing_whenRequestingUserAccountManagementView_thenReturnsUserAccountManagementView() throws Exception {
        // Given
        given(userAccountManagementService.getUserAccounts()).willReturn(List.of());

        // When & Then
        mvc.perform(get("/management/user-accounts"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML))
                .andExpect(view().name("management/user-accounts"))
                .andExpect(model().attribute("userAccounts", List.of()));
        then(userAccountManagementService).should().getUserAccounts();
    }

    @WithMockUser(username = "tester", roles = "MANAGER")
    @DisplayName("[data][GET] 회원 1개 - 정상 호출")
    @Test
    void givenUserAccountId_whenRequestingUserAccount_thenReturnsUserAccount() throws Exception {
        // Given
        String userId = "sd";
        UserAccountDto userAccountDto = createUserAccountDto(userId, "Sd");
        given(userAccountManagementService.getUserAccount(userId)).willReturn(userAccountDto);

        // When & Then
        mvc.perform(get("/management/user-accounts/" + userId))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.userId").value(userId))
                .andExpect(jsonPath("$.nickname").value(userAccountDto.nickname()));
        then(userAccountManagementService).should().getUserAccount(userId);
    }

    @WithMockUser(username = "tester", roles = "MANAGER")
    @DisplayName("[view][POST] 회원 삭제 - 정상 호출")
    @Test
    void givenUserAccountId_whenRequestingDeletion_thenRedirectsToUserAccountManagementView() throws Exception {
        // Given
        String userId = "sd";
        willDoNothing().given(userAccountManagementService).deleteUserAccount(userId);

        // When & Then
        mvc.perform(
                post("/management/user-accounts/" + userId)
                        .with(csrf())
        )
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/management/user-accounts"))
                .andExpect(redirectedUrl("/management/user-accounts"));
        then(userAccountManagementService).should().deleteUserAccount(userId);
    }

    @WithMockUser(username = "tester", roles = "MANAGER")
    @DisplayName("[data][GET] 회원 관리 서버 사이드 페이징 - 정상 호출")
    @Test
    void givenPageable_whenRequestingUserAccountsPage_thenReturnsPagedUserAccountsJson() throws Exception {
        // Given
        UserAccountDto dto = createUserAccountDto("sd4", "sd4");
        Page<UserAccountDto> page = new PageImpl<>(List.of(dto));
        given(userAccountManagementService.getUserAccounts(any(Pageable.class))).willReturn(page);

        // When & Then
        mvc.perform(get("/management/user-accounts/page").queryParam("page", "0").queryParam("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].userId").value(dto.userId()))
                .andExpect(jsonPath("$.content[0].nickname").value(dto.nickname()));
        then(userAccountManagementService).should().getUserAccounts(any(Pageable.class));
    }

    @WithMockUser(username = "sd4", roles = "USER")
    @DisplayName("[view][GET] 회원 관리 페이지 - 일반 사용자 접근 차단 (403)")
    @Test
    void givenRegularUser_whenRequestingUserAccountManagement_thenReturnsForbidden() throws Exception {
        mvc.perform(get("/management/user-accounts"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/management/user-accounts/page"))
                .andExpect(status().isForbidden());
        then(userAccountManagementService).shouldHaveNoInteractions();
    }


    private UserAccountDto createUserAccountDto(String userId, String nickname) {
        return UserAccountDto.of(
                userId,
                "sd-test@email.com",
                nickname,
                "test memo"
        );
    }

}
