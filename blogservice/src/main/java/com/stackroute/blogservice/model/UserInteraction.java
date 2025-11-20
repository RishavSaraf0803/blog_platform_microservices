package com.stackroute.favoriteservice.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;

import java.time.LocalDateTime;

@Document(collection = "user_interactions")
@CompoundIndexes({
    @CompoundIndex(name = "user_post_idx", def = "{'userId': 1, 'postId': 1}", unique = true)
})
public class UserInteraction {
    
    @Id
    private String interactionId;
    
    private String userId;
    
    private String postId;
    
    private Boolean isClapped = false;
    
    private Integer clapsCount = 0;
    
    private Boolean isBookmarked = false;
    
    private Boolean isRead = false;
    
    private LocalDateTime lastReadAt;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    // Constructors
    public UserInteraction() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public UserInteraction(String userId, String postId) {
        this();
        this.userId = userId;
        this.postId = postId;
    }
    
    // Getters and Setters
    public String getInteractionId() { return interactionId; }
    public void setInteractionId(String interactionId) { this.interactionId = interactionId; }
    
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    
    public String getPostId() { return postId; }
    public void setPostId(String postId) { this.postId = postId; }
    
    public Boolean getIsClapped() { return isClapped; }
    public void setIsClapped(Boolean isClapped) { this.isClapped = isClapped; }
    
    public Integer getClapsCount() { return clapsCount; }
    public void setClapsCount(Integer clapsCount) { this.clapsCount = clapsCount; }
    
    public Boolean getIsBookmarked() { return isBookmarked; }
    public void setIsBookmarked(Boolean isBookmarked) { this.isBookmarked = isBookmarked; }
    
    public Boolean getIsRead() { return isRead; }
    public void setIsRead(Boolean isRead) { this.isRead = isRead; }
    
    public LocalDateTime getLastReadAt() { return lastReadAt; }
    public void setLastReadAt(LocalDateTime lastReadAt) { this.lastReadAt = lastReadAt; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    
    @Override
    public String toString() {
        return "UserInteraction{" +
                "interactionId='" + interactionId + '\'' +
                ", userId='" + userId + '\'' +
                ", postId='" + postId + '\'' +
                ", isClapped=" + isClapped +
                ", isBookmarked=" + isBookmarked +
                ", isRead=" + isRead +
                '}';
    }
}
