package com.xclone.service;

import com.xclone.model.Tweet;
import com.xclone.model.User;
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

class TweetServiceTest {

    @Mock
    private TweetRepository tweetRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TweetService tweetService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createTweet_ShouldReturnCreatedTweet() {
        User mockUser = new User();
        mockUser.setId(1L);
        mockUser.setUsername("testuser");

        when(userRepository.findById(1L)).thenReturn(Optional.of(mockUser));
        when(tweetRepository.save(any(Tweet.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Tweet created = tweetService.createTweet(1L, "Merhaba X Clone!");

        assertNotNull(created);
        assertEquals("Merhaba X Clone!", created.getContent());
        assertEquals(mockUser, created.getUser());
        verify(tweetRepository, times(1)).save(any(Tweet.class));
    }

    @Test
    void deleteTweet_ShouldDelete_WhenUserIsOwner() {
        User mockUser = new User();
        mockUser.setId(1L);

        Tweet mockTweet = new Tweet();
        mockTweet.setId(10L);
        mockTweet.setUser(mockUser);

        when(tweetRepository.findById(10L)).thenReturn(Optional.of(mockTweet));
        doNothing().when(tweetRepository).delete(mockTweet);

        assertDoesNotThrow(() -> tweetService.deleteTweet(10L, 1L));
        verify(tweetRepository, times(1)).delete(mockTweet);
    }

    @Test
    void deleteTweet_ShouldThrowException_WhenUserNotOwner() {
        User owner = new User();
        owner.setId(1L);

        User otherUser = new User();
        otherUser.setId(2L);

        Tweet mockTweet = new Tweet();
        mockTweet.setId(10L);
        mockTweet.setUser(owner);

        when(tweetRepository.findById(10L)).thenReturn(Optional.of(mockTweet));

        Exception exception = assertThrows(RuntimeException.class, () -> {
            tweetService.deleteTweet(10L, 2L);
        });

        assertEquals("Bu tweeti silmeye yetkiniz yok!", exception.getMessage());
        verify(tweetRepository, never()).delete(any(Tweet.class));
    }
}