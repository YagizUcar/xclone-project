package com.xclone.service;

import com.xclone.model.Like;
import com.xclone.model.Retweet;
import com.xclone.model.Tweet;
import com.xclone.model.User;
import com.xclone.repository.LikeRepository;
import com.xclone.repository.RetweetRepository;
import com.xclone.repository.TweetRepository;
import com.xclone.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class LikeService {

    private final LikeRepository likeRepository;
    private final UserRepository userRepository;
    private final TweetRepository tweetRepository;
    private final RetweetRepository retweetRepository;

    public LikeService(LikeRepository likeRepository, UserRepository userRepository, TweetRepository tweetRepository, RetweetRepository retweetRepository) {
        this.likeRepository = likeRepository;
        this.userRepository = userRepository;
        this.tweetRepository = tweetRepository;
        this.retweetRepository = retweetRepository;
    }

    public void likeTweet(Long userId, Long tweetIdOrRetweetId, boolean isRetweetItem) {
        // Eğer gelen ID bir retweet item'ına aitse, asıl tweetin ID'sini buluyoruz
        Long actualTweetId = tweetIdOrRetweetId;
        if (isRetweetItem) {
            Optional<Retweet> rt = retweetRepository.findById(tweetIdOrRetweetId);
            if (rt.isPresent()) {
                actualTweetId = rt.get().getTweet().getId();
            }
        }

        Optional<Like> existingLike = likeRepository.findByUserIdAndTweetId(userId, actualTweetId);
        if (existingLike.isPresent()) {
            likeRepository.delete(existingLike.get());
        } else {
            User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));
            Tweet tweet = tweetRepository.findById(actualTweetId).orElseThrow(() -> new RuntimeException("Tweet bulunamadı"));

            Like like = new Like();
            like.setUser(user);
            like.setTweet(tweet);
            likeRepository.save(like);
        }
    }

    public void dislikeTweet(Long userId, Long tweetId) {
        Like like = likeRepository.findByUserIdAndTweetId(userId, tweetId)
                .orElseThrow(() -> new RuntimeException("Beğeni bulunamadı!"));
        likeRepository.delete(like);
    }
}