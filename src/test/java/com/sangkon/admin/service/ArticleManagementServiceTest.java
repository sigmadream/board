package com.sangkon.admin.service;

import com.sangkon.admin.dto.ArticleDto;
import com.sangkon.bbs.domain.Article;
import com.sangkon.bbs.domain.UserAccount;
import com.sangkon.bbs.repository.ArticleRepository;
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

@DisplayName("비즈니스 로직 - 게시글 관리")
@ExtendWith(MockitoExtension.class)
class ArticleManagementServiceTest {

    @InjectMocks private ArticleManagementService sut;
    @Mock private ArticleRepository articleRepository;

    @DisplayName("게시글 목록을 조회하면, 게시글 리스트를 반환한다.")
    @Test
    void givenNothing_whenSearchingArticles_thenReturnsArticleList() {
        // Given
        Article expectedArticle = createArticle(1L, "제목", "내용");
        given(articleRepository.findAll()).willReturn(List.of(expectedArticle));

        // When
        List<ArticleDto> result = sut.getArticles();

        // Then
        assertThat(result).first()
                .hasFieldOrPropertyWithValue("id", expectedArticle.getId())
                .hasFieldOrPropertyWithValue("title", expectedArticle.getTitle())
                .hasFieldOrPropertyWithValue("content", expectedArticle.getContent())
                .hasFieldOrPropertyWithValue("userAccount.nickname", expectedArticle.getUserAccount().getNickname());
        then(articleRepository).should().findAll();
    }

    @DisplayName("게시글 ID로 조회하면, 게시글을 반환한다.")
    @Test
    void givenArticleId_whenSearchingArticle_thenReturnsArticle() {
        // Given
        Long articleId = 1L;
        Article expectedArticle = createArticle(articleId, "제목", "내용");
        given(articleRepository.findById(articleId)).willReturn(Optional.of(expectedArticle));

        // When
        ArticleDto result = sut.getArticle(articleId);

        // Then
        assertThat(result)
                .hasFieldOrPropertyWithValue("id", expectedArticle.getId())
                .hasFieldOrPropertyWithValue("title", expectedArticle.getTitle())
                .hasFieldOrPropertyWithValue("content", expectedArticle.getContent());
        then(articleRepository).should().findById(articleId);
    }

    @DisplayName("존재하지 않는 게시글 ID로 조회하면, 예외를 던진다.")
    @Test
    void givenNonexistentArticleId_whenSearchingArticle_thenThrowsException() {
        // Given
        Long articleId = 999L;
        given(articleRepository.findById(articleId)).willReturn(Optional.empty());

        // When
        Throwable t = catchThrowable(() -> sut.getArticle(articleId));

        // Then
        assertThat(t).isInstanceOf(NoSuchElementException.class);
        then(articleRepository).should().findById(articleId);
    }

    @DisplayName("게시글 ID로 삭제하면, 게시글을 삭제한다.")
    @Test
    void givenArticleId_whenDeletingArticle_thenDeletesArticle() {
        // Given
        Long articleId = 1L;
        willDoNothing().given(articleRepository).deleteById(articleId);

        // When
        sut.deleteArticle(articleId);

        // Then
        then(articleRepository).should().deleteById(articleId);
    }

    private Article createArticle(Long id, String title, String content) {
        UserAccount userAccount = UserAccount.of("sdTest", "pw", "sd-test@email.com", "sd-test", "test memo");
        Article article = Article.of(userAccount, title, content);
        ReflectionTestUtils.setField(article, "id", id);
        return article;
    }

}
