package com.xclone.service;

import com.xclone.model.Tweet;
import com.xclone.model.User;
import com.xclone.repository.TweetRepository;
import com.xclone.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class TweetService {

    private final TweetRepository tweetRepository;
    private final UserRepository userRepository;

    public TweetService(TweetRepository tweetRepository, UserRepository userRepository) {
        this.tweetRepository = tweetRepository;
        this.userRepository = userRepository;
    }

    public Tweet createTweet(Long userId, String content) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı!"));

        Tweet tweet = new Tweet();
        tweet.setContent(content);
        tweet.setUser(user);
        return tweetRepository.save(tweet);
    }

    public List<Tweet> getAllTweets() {
        return tweetRepository.findAll();
    }

    public List<Tweet> getTweetsByUserId(Long userId) {
        return tweetRepository.findByUserId(userId);
    }

    public Tweet getTweetById(Long id) {
        return tweetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tweet bulunamadı!"));
    }

    public Tweet updateTweet(Long id, Long userId, String newContent) {
        Tweet tweet = getTweetById(id);
        if (!tweet.getUser().getId().equals(userId)) {
            throw new RuntimeException("Bu tweeti sadece sahibi güncelleyebilir!");
        }
        tweet.setContent(newContent);
        return tweetRepository.save(tweet);
    }

    public void deleteTweet(Long id, Long userId) {
        Tweet tweet = getTweetById(id);
        if (!tweet.getUser().getId().equals(userId)) {
            throw new RuntimeException("Bu tweeti sadece sahibi silebilir!");
        }
        tweetRepository.delete(tweet);
    }
}