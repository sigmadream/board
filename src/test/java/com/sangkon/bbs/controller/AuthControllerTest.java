package com.sangkon.bbs.controller;

import static org.mockito.BDDMockito.then;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sangkon.bbs.config.TestSecurityConfig;
import com.sangkon.bbs.service.ArticleService;
import com.sangkon.bbs.service.PaginationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;


@DisplayName("View 컨트롤러 - 인증")
@Import(TestSecurityConfig.class)
@WebMvcTest(Void.class)
public class AuthControllerTest {

  private final MockMvc mvc;

  @MockitoBean private ArticleService articleService;
  @MockitoBean private PaginationService paginationService;

  public AuthControllerTest(@Autowired MockMvc mvc) { this.mvc = mvc; }

  @DisplayName("[view][GET] 로그인 페이지 - 정상 호출")
  @Test
  public void givenNothing_whenTryingToLogIn_thenReturnsLogInView()
      throws Exception {
    // Given

    // When & Then
    mvc.perform(get("/login"))
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML));
    then(articleService).shouldHaveNoInteractions();
    then(paginationService).shouldHaveNoInteractions();
  }
}
