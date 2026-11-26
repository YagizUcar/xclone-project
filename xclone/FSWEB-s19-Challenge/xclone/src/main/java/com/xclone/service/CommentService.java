package com.xclone.service;

import com.xclone.model.Comment;
import com.xclone.model.Retweet;
import com.xclone.model.Tweet;
import com.xclone.model.User;
import com.xclone.repository.CommentRepository;
import com.xclone.repository.RetweetRepository;
import com.xclone.repository.TweetRepository;
import com.xclone.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final UserRepository userRepository;
    private final TweetRepository tweetRepository;
    private final RetweetRepository retweetRepository;

    public CommentService(CommentRepository commentRepository, UserRepository userRepository, TweetRepository tweetRepository, RetweetRepository retweetRepository) {
        this.commentRepository = commentRepository;
        this.userRepository = userRepository;
        this.tweetRepository = tweetRepository;
        this.retweetRepository = retweetRepository;
    }

    public Comment addComment(Long userId, Long tweetIdOrRetweetId, String content, boolean isRetweetItem) {
        Long actualTweetId = tweetIdOrRetweetId;
        if (isRetweetItem) {
            Optional<Retweet> rt = retweetRepository.findById(tweetIdOrRetweetId);
            if (rt.isPresent()) {
                actualTweetId = rt.get().getTweet().getId();
            }
        }

        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));
        Tweet tweet = tweetRepository.findById(actualTweetId).orElseThrow(() -> new RuntimeException("Tweet bulunamadı"));

        Comment comment = new Comment();
        comment.setContent(content);
        comment.setUser(user);
        comment.setTweet(tweet);
        return commentRepository.save(comment);
    }

    public Comment updateComment(Long commentId, Long userId, String newContent) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Yorum bulunamadı"));

        if (!comment.getUser().getId().equals(userId)) {
            throw new RuntimeException("Bu yorumu sadece yazan kişi güncelleyebilir!");
        }
        comment.setContent(newContent);
        return commentRepository.save(comment);
    }

    public void deleteComment(Long commentId, Long userId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Yorum bulunamadı"));

        boolean isCommentOwner = comment.getUser().getId().equals(userId);
        boolean isTweetOwner = comment.getTweet().getUser().getId().equals(userId);

        if (!isCommentOwner && !isTweetOwner) {
            throw new RuntimeException("Bu yorumu silmeye yetkiniz yok!");
        }
        commentRepository.delete(comment);
    }

    public List<Comment> getCommentsByTweet(Long tweetId) {
        return commentRepository.findByTweetId(tweetId);
    }
}