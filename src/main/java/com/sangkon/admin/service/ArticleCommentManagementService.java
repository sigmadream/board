package com.sangkon.admin.service;

import com.sangkon.admin.dto.ArticleCommentDto;
import com.sangkon.bbs.repository.ArticleCommentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@RequiredArgsConstructor
@Transactional
@Service
public class ArticleCommentManagementService {

    private final ArticleCommentRepository articleCommentRepository;

    @Transactional(readOnly = true)
    public List<ArticleCommentDto> getArticleComments() {
        return articleCommentRepository.findAll().stream()
                .map(ArticleCommentDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<ArticleCommentDto> getArticleComments(Pageable pageable) {
        return articleCommentRepository.findAll(pageable).map(ArticleCommentDto::from);
    }

    @Transactional(readOnly = true)
    public ArticleCommentDto getArticleComment(Long articleCommentId) {
        return articleCommentRepository.findById(articleCommentId)
                .map(ArticleCommentDto::from)
                .orElseThrow(() -> new NoSuchElementException("댓글이 없습니다 - articleCommentId: " + articleCommentId));
    }

    public void deleteArticleComment(Long articleCommentId) {
        articleCommentRepository.deleteById(articleCommentId);
    }

}
