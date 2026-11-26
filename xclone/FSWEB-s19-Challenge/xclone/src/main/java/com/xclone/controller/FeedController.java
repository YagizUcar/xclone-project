package com.xclone.controller;

import com.xclone.model.FeedItemDto;
import com.xclone.service.FeedService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3200"})
@RequestMapping("/feed")
public class FeedController {

    private final FeedService feedService;

    public FeedController(FeedService feedService) {
        this.feedService = feedService;
    }

    @GetMapping("/all")
    public ResponseEntity<List<FeedItemDto>> getGlobalFeed() {
        List<FeedItemDto> feed = feedService.getGlobalFeed();
        return ResponseEntity.ok(feed);
    }
}