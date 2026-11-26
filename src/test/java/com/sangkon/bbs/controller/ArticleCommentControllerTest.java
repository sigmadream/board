package com.sangkon.bbs.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willDoNothing;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.sangkon.bbs.config.TestSecurityConfig;
import com.sangkon.bbs.dto.ArticleCommentDto;
import com.sangkon.bbs.dto.request.ArticleCommentRequest;
import com.sangkon.bbs.service.ArticleCommentService;
import com.sangkon.bbs.util.FormDataEncoder;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.TestExecutionEvent;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;


@DisplayName("View 컨트롤러 - 댓글")
@Import({TestSecurityConfig.class, FormDataEncoder.class})
@WebMvcTest(ArticleCommentController.class)
class ArticleCommentControllerTest {

  private final MockMvc mvc;

  private final FormDataEncoder formDataEncoder;

  @MockitoBean private ArticleCommentService articleCommentService;

  public ArticleCommentControllerTest(
      @Autowired MockMvc mvc, @Autowired FormDataEncoder formDataEncoder) {
    this.mvc = mvc;
    this.formDataEncoder = formDataEncoder;
  }

  @WithUserDetails(value = "sdTest",
                   setupBefore = TestExecutionEvent.TEST_EXECUTION)
  @DisplayName("[view][POST] 댓글 등록 - 정상 호출")
  @Test
  void
  givenArticleCommentInfo_whenRequesting_thenSavesNewArticleComment()
      throws Exception {
    // Given
    long articleId = 1L;
    ArticleCommentRequest request =
        ArticleCommentRequest.of(articleId, "test comment");
    willDoNothing()
        .given(articleCommentService)
        .saveArticleComment(any(ArticleCommentDto.class));

    // When & Then
    mvc.perform(post("/comments/new")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .content(formDataEncoder.encode(request))
                    .with(csrf()))
        .andExpect(status().is3xxRedirection())
        .andExpect(view().name("redirect:/articles/" + articleId))
        .andExpect(redirectedUrl("/articles/" + articleId));
    then(articleCommentService)
        .should()
        .saveArticleComment(any(ArticleCommentDto.class));
  }

  @WithUserDetails(value = "sdTest",
                   setupBefore = TestExecutionEvent.TEST_EXECUTION)
  @DisplayName("[view][GET] 댓글 삭제 - 정상 호출")
  @Test
  void
  givenArticleCommentIdToDelete_whenRequesting_thenDeletesArticleComment()
      throws Exception {
    // Given
    long articleId = 1L;
    long articleCommentId = 1L;
    String userId = "sdTest";
    willDoNothing()
        .given(articleCommentService)
        .deleteArticleComment(articleCommentId, userId);

    // When & Then
    mvc.perform(
           post("/comments/" + articleCommentId + "/delete")
               .contentType(MediaType.APPLICATION_FORM_URLENCODED)
               .content(formDataEncoder.encode(Map.of("articleId", articleId)))
               .with(csrf()))
        .andExpect(status().is3xxRedirection())
        .andExpect(view().name("redirect:/articles/" + articleId))
        .andExpect(redirectedUrl("/articles/" + articleId));
    then(articleCommentService)
        .should()
        .deleteArticleComment(articleCommentId, userId);
  }

  @WithUserDetails(value = "sdTest",
                   setupBefore = TestExecutionEvent.TEST_EXECUTION)
  @DisplayName("[view][POST] 대댓글 등록 - 정상 호출")
  @Test
  void
  givenArticleCommentInfoWithParentCommentId_whenRequesting_thenSavesNewChildComment()
      throws Exception {
    // Given
    long articleId = 1L;
    ArticleCommentRequest request =
        ArticleCommentRequest.of(articleId, 1L, "test comment");
    willDoNothing()
        .given(articleCommentService)
        .saveArticleComment(any(ArticleCommentDto.class));

    // When & Then
    mvc.perform(post("/comments/new")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .content(formDataEncoder.encode(request))
                    .with(csrf()))
        .andExpect(status().is3xxRedirection())
        .andExpect(view().name("redirect:/articles/" + articleId))
        .andExpect(redirectedUrl("/articles/" + articleId));
    then(articleCommentService)
        .should()
        .saveArticleComment(any(ArticleCommentDto.class));
  }

  @WithUserDetails(value = "sdTest",
                   setupBefore = TestExecutionEvent.TEST_EXECUTION)
  @DisplayName("[view][POST] 댓글 등록 - 빈 댓글 입력 시 저장하지 않고 리다이렉트")
  @Test
  void givenBlankContent_whenSavingArticleComment_thenRedirectsWithoutSaving()
      throws Exception {
    // Given
    long articleId = 1L;
    ArticleCommentRequest invalidRequest =
        ArticleCommentRequest.of(articleId, "   ");

    // When & Then
    mvc.perform(post("/comments/new")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .content(formDataEncoder.encode(invalidRequest))
                    .with(csrf()))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/articles/" + articleId));
    then(articleCommentService).shouldHaveNoInteractions();
  }
}
