package com.xclone.service;

import com.xclone.model.FeedItemDto;
import com.xclone.model.Retweet;
import com.xclone.model.Tweet;
import com.xclone.repository.RetweetRepository;
import com.xclone.repository.TweetRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class FeedService {

    private final TweetRepository tweetRepository;
    private final RetweetRepository retweetRepository;

    public FeedService(TweetRepository tweetRepository, RetweetRepository retweetRepository) {
        this.tweetRepository = tweetRepository;
        this.retweetRepository = retweetRepository;
    }

    public List<FeedItemDto> getGlobalFeed() {
        List<FeedItemDto> feedItems = new ArrayList<>();

        // 1. Normal tweetleri ekle
        List<Tweet> tweets = tweetRepository.findAll();
        for (Tweet tweet : tweets) {
            FeedItemDto item = new FeedItemDto();
            item.setId(tweet.getId());
            item.setContent(tweet.getContent());
            item.setCreatedAt(tweet.getCreatedAt());
            item.setTweetOwner(tweet.getUser());
            item.setRetweeterUser(null);
            item.setLikes(tweet.getLikes());
            item.setComments(tweet.getComments());
            item.setRetweet(false);
            feedItems.add(item);
        }

        // 2. Retweetleri ekle
        List<Retweet> retweets = retweetRepository.findAll();
        for (Retweet rt : retweets) {
            FeedItemDto item = new FeedItemDto();
            item.setId(rt.getTweet().getId()); // Asıl tweet ID'si (beğeni/yorum uyumu için)
            item.setContent(rt.getTweet().getContent());
            item.setCreatedAt(rt.getCreatedAt()); // Retweetin yapılma zamanı
            item.setTweetOwner(rt.getTweet().getUser());
            item.setRetweeterUser(rt.getUser()); // Retweetleyen kişi
            item.setLikes(rt.getTweet().getLikes());
            item.setComments(rt.getTweet().getComments());
            item.setRetweet(true);
            feedItems.add(item);
        }

        // 3. Tarihe göre en yen suspensión sırala
        feedItems.sort(Comparator.comparing(FeedItemDto::getCreatedAt).reversed());

        return feedItems;
    }
}