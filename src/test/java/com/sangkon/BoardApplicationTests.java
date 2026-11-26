package com.sangkon;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
@SpringBootTest
class BoardApplicationTests {

    @Autowired
    private MockMvc mvc;

    @Test
    void contextLoads() {
    }

    @WithUserDetails("sd4")
    @DisplayName("일반 사용자 sd4가 게시글 상세 페이지(/articles/45)에 정상 접속하고 Admin 메뉴는 숨겨진다.")
    @Test
    void givenRegularUserSd4_whenRequestingArticle45_thenReturnsOkWithoutAdminMenu() throws Exception {
        mvc.perform(get("/articles/45"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("id=\"admin\""))));
    }

    @WithUserDetails("sd4")
    @DisplayName("일반 사용자 sd4가 관리자 페이지(/admin)에 접속하면 403을 반환한다.")
    @Test
    void givenRegularUserSd4_whenRequestingAdmin_thenReturnsForbidden() throws Exception {
        mvc.perform(get("/admin"))
                .andExpect(status().isForbidden());
    }

    @WithUserDetails("sd1")
    @DisplayName("관리자 sd1은 게시판 헤더에 Admin 링크가 표시되고 관리자 페이지에 정상 접속한다.")
    @Test
    void givenAdminSd1_whenRequestingBoardAndAdmin_thenShowsAdminLinkAndAllowsAccess() throws Exception {
        mvc.perform(get("/articles"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("id=\"admin\"")))
                .andExpect(content().string(containsString("href=\"/admin\"")));

        mvc.perform(get("/management/articles"))
                .andExpect(status().isOk());
    }

    @WithUserDetails("sd1")
    @DisplayName("관리자 sd1(BoardAdminPrincipal)도 일반 게시판에서 새 게시글을 정상 작성할 수 있다.")
    @Test
    void givenAdminSd1_whenPostingNewArticle_thenRedirectsToArticles() throws Exception {
        mvc.perform(
                        post("/articles/form")
                                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                                .param("title", "관리자 공지사항")
                                .param("content", "공지 내용입니다. #notice")
                                .with(csrf())
                )
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/articles"));
    }

    @WithUserDetails("sd4")
    @DisplayName("존재하지 않는 게시글을 조회하면 404 에러 페이지를 반환한다.")
    @Test
    void givenNonexistentArticleId_whenRequestingArticle_thenReturnsNotFound() throws Exception {
        mvc.perform(get("/articles/999999"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error/4xx"));
    }

}
