package com.blogplatform.subscriptionservice.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;

import java.time.LocalDateTime;

@Document(collection = "follows")
@CompoundIndexes({
    @CompoundIndex(name = "follower_following_idx", def = "{'followerId': 1, 'followingId': 1}", unique = true)
})
public class Follow {
    
    @Id
    private String followId;
    
    private String followerId; // User who is following
    
    private String followingId; // User being followed
    
    private LocalDateTime followedAt;
    
    private Boolean isActive = true;
    
    // Constructors
    public Follow() {
        this.followedAt = LocalDateTime.now();
    }
    
    public Follow(String followerId, String followingId) {
        this();
        this.followerId = followerId;
        this.followingId = followingId;
    }
    
    // Getters and Setters
    public String getFollowId() { return followId; }
    public void setFollowId(String followId) { this.followId = followId; }
    
    public String getFollowerId() { return followerId; }
    public void setFollowerId(String followerId) { this.followerId = followerId; }
    
    public String getFollowingId() { return followingId; }
    public void setFollowingId(String followingId) { this.followingId = followingId; }
    
    public LocalDateTime getFollowedAt() { return followedAt; }
    public void setFollowedAt(LocalDateTime followedAt) { this.followedAt = followedAt; }
    
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
    
    @Override
    public String toString() {
        return "Follow{" +
                "followId='" + followId + '\'' +
                ", followerId='" + followerId + '\'' +
                ", followingId='" + followingId + '\'' +
                ", followedAt=" + followedAt +
                ", isActive=" + isActive +
                '}';
    }
}
