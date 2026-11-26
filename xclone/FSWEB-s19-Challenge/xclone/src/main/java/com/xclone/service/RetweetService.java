package com.xclone.service;

import com.xclone.model.Retweet;
import com.xclone.model.Tweet;
import com.xclone.model.User;
import com.xclone.repository.RetweetRepository;
import com.xclone.repository.TweetRepository;
import com.xclone.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class RetweetService {

    private final RetweetRepository retweetRepository;
    private final UserRepository userRepository;
    private final TweetRepository tweetRepository;

    public RetweetService(RetweetRepository retweetRepository, UserRepository userRepository, TweetRepository tweetRepository) {
        this.retweetRepository = retweetRepository;
        this.userRepository = userRepository;
        this.tweetRepository = tweetRepository;
    }

    public void retweet(Long userId, Long tweetId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));
        Tweet tweet = tweetRepository.findById(tweetId).orElseThrow(() -> new RuntimeException("Tweet bulunamadı"));

        // 📌 1. Kural: Kişi kendi tweetini retweetleyemez!
        if (tweet.getUser().getId().equals(userId)) {
            throw new RuntimeException("Kendi tweetinizi retweetleyemezsiniz!");
        }

        // 📌 2. Kural: Aynı tweeti birden fazla retweetleyemez!
        boolean alreadyRetweeted = retweetRepository.existsByUserIdAndTweetId(userId, tweetId);
        if (alreadyRetweeted) {
            throw new RuntimeException("Bu tweeti zaten retweetlediniz!");
        }

        Retweet retweet = new Retweet();
        retweet.setUser(user);
        retweet.setTweet(tweet);
        retweetRepository.save(retweet);
    }

    public void deleteRetweet(Long retweetId, Long userId) {
        Retweet retweet = retweetRepository.findById(retweetId)
                .orElseThrow(() -> new RuntimeException("Retweet bulunamadı"));

        if (!retweet.getUser().getId().equals(userId)) {
            throw new RuntimeException("Bu retweeti sadece sahibi silebilir!");
        }
        retweetRepository.delete(retweet);
    }
}