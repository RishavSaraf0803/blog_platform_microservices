package com.blogplatform.blogservice.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

@Document(collection = "blog_posts")
public class BlogPost {
    
    @Id
    private String postId;
    
    @Indexed
    private String authorId;
    
    private String title;
    
    private String content;
    
    private String excerpt;
    
    private String coverImageUrl;
    
    private List<String> tags = new ArrayList<>();
    
    private String status; // DRAFT, PUBLISHED, ARCHIVED
    
    @Indexed
    private LocalDateTime publishedAt;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    private Integer claps = 0;
    
    private Integer views = 0;
    
    private Integer commentsCount = 0;
    
    private Integer readingTime; // in minutes
    
    private Boolean isPremium = false;
    
    private String category;
    
    private List<String> bookmarkedBy = new ArrayList<>();
    
    // S3 Processing fields
    private String source; // 's3', 'manual', etc.
    private String sourceKey; // S3 object key
    private String featuredImageUrl; // Featured image for S3 processed posts
    
    // Constructors
    public BlogPost() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public BlogPost(String authorId, String title, String content) {
        this();
        this.authorId = authorId;
        this.title = title;
        this.content = content;
        this.status = "DRAFT";
    }
    
    // Getters and Setters
    public String getPostId() { return postId; }
    public void setPostId(String postId) { this.postId = postId; }
    
    public String getAuthorId() { return authorId; }
    public void setAuthorId(String authorId) { this.authorId = authorId; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    
    public String getExcerpt() { return excerpt; }
    public void setExcerpt(String excerpt) { this.excerpt = excerpt; }
    
    public String getCoverImageUrl() { return coverImageUrl; }
    public void setCoverImageUrl(String coverImageUrl) { this.coverImageUrl = coverImageUrl; }
    
    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public LocalDateTime getPublishedAt() { return publishedAt; }
    public void setPublishedAt(LocalDateTime publishedAt) { this.publishedAt = publishedAt; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    
    public Integer getClaps() { return claps; }
    public void setClaps(Integer claps) { this.claps = claps; }
    
    public Integer getViews() { return views; }
    public void setViews(Integer views) { this.views = views; }
    
    public Integer getCommentsCount() { return commentsCount; }
    public void setCommentsCount(Integer commentsCount) { this.commentsCount = commentsCount; }
    
    public Integer getReadingTime() { return readingTime; }
    public void setReadingTime(Integer readingTime) { this.readingTime = readingTime; }
    
    public Boolean getIsPremium() { return isPremium; }
    public void setIsPremium(Boolean isPremium) { this.isPremium = isPremium; }
    
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    
    public List<String> getBookmarkedBy() { return bookmarkedBy; }
    public void setBookmarkedBy(List<String> bookmarkedBy) { this.bookmarkedBy = bookmarkedBy; }
    
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    
    public String getSourceKey() { return sourceKey; }
    public void setSourceKey(String sourceKey) { this.sourceKey = sourceKey; }

    public String getFeaturedImageUrl() { return featuredImageUrl; }
    public void setFeaturedImageUrl(String featuredImageUrl) { this.featuredImageUrl = featuredImageUrl; }

    @Override
    public String toString() {
        return "BlogPost{" +
                "postId='" + postId + '\'' +
                ", authorId='" + authorId + '\'' +
                ", title='" + title + '\'' +
                ", status='" + status + '\'' +
                ", claps=" + claps +
                ", views=" + views +
                '}';
    }
}