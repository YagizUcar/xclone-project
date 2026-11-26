package com.xclone.controller;

import com.xclone.model.Comment;
import com.xclone.service.CommentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3200"})
@RequestMapping("/comment")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping
    public ResponseEntity<Comment> addComment(
            @RequestParam Long userId,
            @RequestParam Long tweetId,
            @RequestParam(defaultValue = "false") boolean isRetweet,
            @RequestBody Comment comment) {
        Comment savedComment = commentService.addComment(userId, tweetId, comment.getContent(), isRetweet);
        return new ResponseEntity<>(savedComment, HttpStatus.CREATED);
    }

    @GetMapping("/tweet/{tweetId}")
    public ResponseEntity<List<Comment>> getCommentsByTweet(@PathVariable Long tweetId) {
        List<Comment> comments = commentService.getCommentsByTweet(tweetId);
        return ResponseEntity.ok(comments);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Comment> updateComment(@PathVariable Long id, @RequestParam Long userId, @RequestBody Comment comment) {
        Comment updated = commentService.updateComment(id, userId, comment.getContent());
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteComment(@PathVariable Long id, @RequestParam Long userId) {
        commentService.deleteComment(id, userId);
        return ResponseEntity.ok().build();
    }
}