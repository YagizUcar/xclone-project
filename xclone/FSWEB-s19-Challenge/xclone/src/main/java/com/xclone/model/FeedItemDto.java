package com.xclone.model;

import java.time.LocalDateTime;
import java.util.List;

public class FeedItemDto {
    private Long id;
    private String content;
    private LocalDateTime createdAt;
    private User tweetOwner;
    private User retweeterUser;
    private List<Like> likes;
    private List<Comment> comments;
    private boolean isRetweet;

    // Getter ve Setter'lar
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public User getTweetOwner() { return tweetOwner; }
    public void setTweetOwner(User tweetOwner) { this.tweetOwner = tweetOwner; }

    public User getRetweeterUser() { return retweeterUser; }
    public void setRetweeterUser(User retweeterUser) { this.retweeterUser = retweeterUser; }

    public List<Like> getLikes() { return likes; }
    public void setLikes(List<Like> likes) { this.likes = likes; }

    public List<Comment> getComments() { return comments; }
    public void setComments(List<Comment> comments) { this.comments = comments; }

    public boolean isRetweet() { return isRetweet; }
    public void setRetweet(boolean retweet) { isRetweet = retweet; }
}