package com.sangkon.admin.controller;

import com.sangkon.admin.config.GlobalControllerConfig;
import com.sangkon.admin.config.TestSecurityConfig;
import com.sangkon.admin.dto.ArticleDto;
import com.sangkon.admin.dto.UserAccountDto;
import com.sangkon.admin.service.ArticleManagementService;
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

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.BDDMockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("컨트롤러 - 게시글 관리")
@Import({TestSecurityConfig.class, GlobalControllerConfig.class})
@WebMvcTest(ArticleManagementController.class)
class ArticleManagementControllerTest {

    private final MockMvc mvc;

    @MockitoBean private ArticleManagementService articleManagementService;

    public ArticleManagementControllerTest(@Autowired MockMvc mvc) {
        this.mvc = mvc;
    }

    @WithMockUser(username = "tester", roles = "MANAGER")
    @DisplayName("[view][GET] 게시글 관리 페이지 - 정상 호출")
    @Test
    void givenNothing_whenRequestingArticleManagementView_thenReturnsArticleManagementView() throws Exception {
        // Given
        given(articleManagementService.getArticles()).willReturn(List.of());

        // When & Then
        mvc.perform(get("/management/articles"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML))
                .andExpect(view().name("management/articles"))
                .andExpect(model().attribute("articles", List.of()));
        then(articleManagementService).should().getArticles();
    }

    @WithMockUser(username = "tester", roles = "MANAGER")
    @DisplayName("[data][GET] 게시글 1개 - 정상 호출")
    @Test
    void givenArticleId_whenRequestingArticle_thenReturnsArticle() throws Exception {
        // Given
        Long articleId = 1L;
        ArticleDto articleDto = createArticleDto("title", "content");
        given(articleManagementService.getArticle(articleId)).willReturn(articleDto);

        // When & Then
        mvc.perform(get("/management/articles/" + articleId))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(articleId))
                .andExpect(jsonPath("$.title").value(articleDto.title()))
                .andExpect(jsonPath("$.content").value(articleDto.content()))
                .andExpect(jsonPath("$.userAccount.nickname").value(articleDto.userAccount().nickname()));
        then(articleManagementService).should().getArticle(articleId);
    }

    @WithMockUser(username = "tester", roles = "MANAGER")
    @DisplayName("[view][POST] 게시글 삭제 - 정상 호출")
    @Test
    void givenArticleId_whenRequestingDeletion_thenRedirectsToArticleManagementView() throws Exception {
        // Given
        Long articleId = 1L;
        willDoNothing().given(articleManagementService).deleteArticle(articleId);

        // When & Then
        mvc.perform(
                post("/management/articles/" + articleId)
                        .with(csrf())
                )
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/management/articles"))
                .andExpect(redirectedUrl("/management/articles"));
        then(articleManagementService).should().deleteArticle(articleId);
    }

    @WithMockUser(username = "tester", roles = "MANAGER")
    @DisplayName("[data][GET] 게시글 관리 서버 사이드 페이징 - 정상 호출")
    @Test
    void givenPageable_whenRequestingArticlesPage_thenReturnsPagedArticlesJson() throws Exception {
        // Given
        ArticleDto articleDto = createArticleDto("제목", "내용");
        Page<ArticleDto> page = new PageImpl<>(List.of(articleDto));
        given(articleManagementService.getArticles(any(Pageable.class))).willReturn(page);

        // When & Then
        mvc.perform(get("/management/articles/page").queryParam("page", "0").queryParam("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].id").value(articleDto.id()))
                .andExpect(jsonPath("$.content[0].title").value(articleDto.title()));
        then(articleManagementService).should().getArticles(any(Pageable.class));
    }

    @WithMockUser(username = "sd4", roles = "USER")
    @DisplayName("[view][GET] 게시글 관리 페이지 - 일반 사용자 접근 차단 (403)")
    @Test
    void givenRegularUser_whenRequestingArticleManagement_thenReturnsForbidden() throws Exception {
        // Given

        // When & Then
        mvc.perform(get("/management/articles"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/management/articles/page"))
                .andExpect(status().isForbidden());
        then(articleManagementService).shouldHaveNoInteractions();
    }


    private ArticleDto createArticleDto(String title, String content) {
        return ArticleDto.of(
                1L,
                createUserAccountDto(),
                title,
                content,
                null,
                LocalDateTime.now(),
                "Sd",
                LocalDateTime.now(),
                "Sd"
        );
    }

    private UserAccountDto createUserAccountDto() {
        return UserAccountDto.of(
                "sdTest",
                "sd-test@email.com",
                "sd-test",
                "test memo"
        );
    }

}
