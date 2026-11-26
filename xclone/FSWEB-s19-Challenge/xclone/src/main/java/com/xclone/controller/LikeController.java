package com.xclone.controller;

import com.xclone.service.LikeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3200"})
public class LikeController {

    private final LikeService likeService;

    public LikeController(LikeService likeService) {
        this.likeService = likeService;
    }

    @PostMapping("/like")
    public ResponseEntity<?> likeTweet(@RequestParam Long userId, @RequestParam Long tweetId, @RequestParam(defaultValue = "false") boolean isRetweet) {
        try {
            likeService.likeTweet(userId, tweetId, isRetweet);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/dislike")
    public ResponseEntity<?> dislikeTweet(@RequestParam Long userId, @RequestParam Long tweetId) {
        try {
            likeService.dislikeTweet(userId, tweetId);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}