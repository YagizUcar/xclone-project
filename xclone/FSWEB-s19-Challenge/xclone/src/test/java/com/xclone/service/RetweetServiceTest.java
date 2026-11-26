package com.xclone.service;

import com.xclone.model.Retweet;
import com.xclone.model.Tweet;
import com.xclone.model.User;
import com.xclone.repository.RetweetRepository;
import com.xclone.repository.TweetRepository;
import com.xclone.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RetweetServiceTest {

    @Mock
    private RetweetRepository retweetRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TweetRepository tweetRepository;

    @InjectMocks
    private RetweetService retweetService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void retweet_ShouldSucceed_WhenValid() {
        User owner = new User();
        owner.setId(1L);

        User retweeter = new User();
        retweeter.setId(2L);

        Tweet tweet = new Tweet();
        tweet.setId(10L);
        tweet.setUser(owner);

        when(userRepository.findById(2L)).thenReturn(Optional.of(retweeter));
        when(tweetRepository.findById(10L)).thenReturn(Optional.of(tweet));
        when(retweetRepository.existsByUserIdAndTweetId(2L, 10L)).thenReturn(false);

        assertDoesNotThrow(() -> retweetService.retweet(2L, 10L));
        verify(retweetRepository, times(1)).save(any(Retweet.class));
    }

    @Test
    void retweet_ShouldFail_WhenSelfRetweet() {
        User user = new User();
        user.setId(1L);

        Tweet tweet = new Tweet();
        tweet.setId(10L);
        tweet.setUser(user);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(tweetRepository.findById(10L)).thenReturn(Optional.of(tweet));

        Exception exception = assertThrows(RuntimeException.class, () -> {
            retweetService.retweet(1L, 10L);
        });

        assertEquals("Kendi tweetinizi retweetleyemezsiniz!", exception.getMessage());
        verify(retweetRepository, never()).save(any(Retweet.class));
    }

    @Test
    void retweet_ShouldFail_WhenAlreadyRetweeted() {
        User owner = new User();
        owner.setId(1L);

        User retweeter = new User();
        retweeter.setId(2L);

        Tweet tweet = new Tweet();
        tweet.setId(10L);
        tweet.setUser(owner);

        when(userRepository.findById(2L)).thenReturn(Optional.of(retweeter));
        when(tweetRepository.findById(10L)).thenReturn(Optional.of(tweet));
        when(retweetRepository.existsByUserIdAndTweetId(2L, 10L)).thenReturn(true);

        Exception exception = assertThrows(RuntimeException.class, () -> {
            retweetService.retweet(2L, 10L);
        });

        assertEquals("Bu tweeti zaten retweetlediniz!", exception.getMessage());
        verify(retweetRepository, never()).save(any(Retweet.class));
    }
}