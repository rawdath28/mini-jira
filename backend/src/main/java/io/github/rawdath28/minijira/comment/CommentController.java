package io.github.rawdath28.minijira.comment;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.github.rawdath28.minijira.auth.CurrentUser;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "Commentaires")
@RestController
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping("/api/tickets/{ticketKey}/comments")
    public List<CommentResponse> findAll(@PathVariable String ticketKey, @AuthenticationPrincipal Jwt jwt) {
        return commentService.findAll(ticketKey, CurrentUser.from(jwt));
    }

    @PostMapping("/api/tickets/{ticketKey}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse create(@PathVariable String ticketKey,
                                  @Valid @RequestBody CommentRequest request,
                                  @AuthenticationPrincipal Jwt jwt) {
        return commentService.create(ticketKey, request, CurrentUser.from(jwt));
    }

    @PutMapping("/api/comments/{id}")
    public CommentResponse update(@PathVariable Long id,
                                  @Valid @RequestBody CommentRequest request,
                                  @AuthenticationPrincipal Jwt jwt) {
        return commentService.update(id, request, CurrentUser.from(jwt));
    }

    @DeleteMapping("/api/comments/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        commentService.delete(id, CurrentUser.from(jwt));
    }
}
