package com.sangkon.admin.service;

import com.sangkon.admin.dto.ArticleCommentDto;
import com.sangkon.bbs.domain.Article;
import com.sangkon.bbs.domain.ArticleComment;
import com.sangkon.bbs.domain.UserAccount;
import com.sangkon.bbs.repository.ArticleCommentRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.BDDMockito.*;

@DisplayName("비즈니스 로직 - 댓글 관리")
@ExtendWith(MockitoExtension.class)
class ArticleCommentManagementServiceTest {

    @InjectMocks private ArticleCommentManagementService sut;
    @Mock private ArticleCommentRepository articleCommentRepository;

    @DisplayName("댓글 목록을 조회하면, 댓글 리스트를 반환한다.")
    @Test
    void givenNothing_whenSearchingArticleComments_thenReturnsArticleCommentList() {
        // Given
        ArticleComment expectedComment = createArticleComment(1L, "댓글 내용");
        given(articleCommentRepository.findAll()).willReturn(List.of(expectedComment));

        // When
        List<ArticleCommentDto> result = sut.getArticleComments();

        // Then
        assertThat(result).first()
                .hasFieldOrPropertyWithValue("id", expectedComment.getId())
                .hasFieldOrPropertyWithValue("content", expectedComment.getContent())
                .hasFieldOrPropertyWithValue("userAccount.nickname", expectedComment.getUserAccount().getNickname());
        then(articleCommentRepository).should().findAll();
    }

    @DisplayName("댓글 ID로 조회하면, 댓글을 반환한다.")
    @Test
    void givenArticleCommentId_whenSearchingArticleComment_thenReturnsArticleComment() {
        // Given
        Long articleCommentId = 1L;
        ArticleComment expectedComment = createArticleComment(articleCommentId, "댓글 내용");
        given(articleCommentRepository.findById(articleCommentId)).willReturn(Optional.of(expectedComment));

        // When
        ArticleCommentDto result = sut.getArticleComment(articleCommentId);

        // Then
        assertThat(result)
                .hasFieldOrPropertyWithValue("id", expectedComment.getId())
                .hasFieldOrPropertyWithValue("content", expectedComment.getContent());
        then(articleCommentRepository).should().findById(articleCommentId);
    }

    @DisplayName("존재하지 않는 댓글 ID로 조회하면, 예외를 던진다.")
    @Test
    void givenNonexistentArticleCommentId_whenSearchingArticleComment_thenThrowsException() {
        // Given
        Long articleCommentId = 999L;
        given(articleCommentRepository.findById(articleCommentId)).willReturn(Optional.empty());

        // When
        Throwable t = catchThrowable(() -> sut.getArticleComment(articleCommentId));

        // Then
        assertThat(t).isInstanceOf(NoSuchElementException.class);
        then(articleCommentRepository).should().findById(articleCommentId);
    }

    @DisplayName("댓글 ID로 삭제하면, 댓글을 삭제한다.")
    @Test
    void givenArticleCommentId_whenDeletingArticleComment_thenDeletesArticleComment() {
        // Given
        Long articleCommentId = 1L;
        willDoNothing().given(articleCommentRepository).deleteById(articleCommentId);

        // When
        sut.deleteArticleComment(articleCommentId);

        // Then
        then(articleCommentRepository).should().deleteById(articleCommentId);
    }

    private ArticleComment createArticleComment(Long id, String content) {
        UserAccount userAccount = UserAccount.of("sdTest", "pw", "sd-test@email.com", "sd-test", "test memo");
        Article article = Article.of(userAccount, "제목", "내용");
        ReflectionTestUtils.setField(article, "id", 1L);
        ArticleComment comment = ArticleComment.of(article, userAccount, content);
        ReflectionTestUtils.setField(comment, "id", id);
        return comment;
    }

}
