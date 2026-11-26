package com.sangkon.admin.controller;

import com.sangkon.admin.config.GlobalControllerConfig;
import com.sangkon.admin.config.TestSecurityConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("View 어드민 루트 컨트롤러")
@Import({TestSecurityConfig.class, GlobalControllerConfig.class})
@WebMvcTest(AdminMainController.class)
class AdminMainControllerTest {

    private final MockMvc mvc;

    public AdminMainControllerTest(@Autowired MockMvc mvc) {
        this.mvc = mvc;
    }

    @WithMockUser(username = "sd2", roles = "MANAGER")
    @DisplayName("[view][GET] 어드민 루트 페이지 - 관리자 권한 정상 호출")
    @Test
    void givenManagerRole_whenRequestingAdminRootView_thenForwardsToArticleManagementView() throws Exception {
        // Given

        // When & Then
        mvc.perform(get("/admin"))
                .andExpect(status().isOk())
                .andExpect(view().name("forward:/management/articles"))
                .andExpect(forwardedUrl("/management/articles"));
    }

    @WithMockUser(username = "sd4", roles = "USER")
    @DisplayName("[view][GET] 어드민 루트 페이지 - 일반 사용자 접근 차단 (403)")
    @Test
    void givenUserRole_whenRequestingAdminRootView_thenReturnsForbidden() throws Exception {
        // Given

        // When & Then
        mvc.perform(get("/admin"))
                .andExpect(status().isForbidden());
    }

}
