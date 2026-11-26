package com.sangkon.bbs.controller;

import com.sangkon.bbs.dto.request.ArticleCommentRequest;
import com.sangkon.bbs.service.ArticleCommentService;
import com.sangkon.config.BoardUserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@RequiredArgsConstructor
@RequestMapping("/comments")
@Controller
public class ArticleCommentController {

    private final ArticleCommentService articleCommentService;

    @PostMapping("/new")
    public String postNewArticleComment(
            @AuthenticationPrincipal BoardUserPrincipal boardPrincipal,
            @Valid ArticleCommentRequest articleCommentRequest,
            BindingResult bindingResult
    ) {
        if (bindingResult.hasErrors()) {
            return articleCommentRequest.articleId() != null
                    ? "redirect:/articles/" + articleCommentRequest.articleId()
                    : "redirect:/articles";
        }
        articleCommentService.saveArticleComment(articleCommentRequest.toDto(boardPrincipal.toUserAccountDto()));

        return "redirect:/articles/" + articleCommentRequest.articleId();
    }

    @PostMapping("/{commentId}/delete")
    public String deleteArticleComment(
            @PathVariable Long commentId,
            @AuthenticationPrincipal BoardUserPrincipal boardPrincipal,
            Long articleId
    ) {
        articleCommentService.deleteArticleComment(commentId, boardPrincipal.getUsername());

        return "redirect:/articles/" + articleId;
    }

}
