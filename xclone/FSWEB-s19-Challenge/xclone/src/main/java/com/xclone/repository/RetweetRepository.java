package com.xclone.repository;

import com.xclone.model.Retweet;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RetweetRepository extends JpaRepository<Retweet, Long> {
    boolean existsByUserIdAndTweetId(Long userId, Long tweetId);
    Optional<Retweet> findByUserIdAndTweetId(Long userId, Long tweetId);
}