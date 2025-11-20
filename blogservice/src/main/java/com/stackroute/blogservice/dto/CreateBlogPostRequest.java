package com.stackroute.favoriteservice.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * DTO for creating a new blog post
 */
public class CreateBlogPostRequest {

    @NotBlank(message = "Author ID is required")
    private String authorId;

    @NotBlank(message = "Title is required")
    @Size(min = 5, max = 200, message = "Title must be between 5 and 200 characters")
    private String title;

    @NotBlank(message = "Content is required")
    @Size(min = 50, message = "Content must be at least 50 characters")
    private String content;

    @Size(max = 300, message = "Excerpt must not exceed 300 characters")
    private String excerpt;

    private String coverImageUrl;

    private List<String> tags;

    private String category;

    private Boolean isPremium;

    private Boolean publishImmediately; // If true, publish immediately instead of saving as draft

    // Constructors
    public CreateBlogPostRequest() {
        this.isPremium = false;
        this.publishImmediately = false;
    }

    public CreateBlogPostRequest(String authorId, String title, String content) {
        this();
        this.authorId = authorId;
        this.title = title;
        this.content = content;
    }

    // Getters and Setters
    public String getAuthorId() {
        return authorId;
    }

    public void setAuthorId(String authorId) {
        this.authorId = authorId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getExcerpt() {
        return excerpt;
    }

    public void setExcerpt(String excerpt) {
        this.excerpt = excerpt;
    }

    public String getCoverImageUrl() {
        return coverImageUrl;
    }

    public void setCoverImageUrl(String coverImageUrl) {
        this.coverImageUrl = coverImageUrl;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Boolean getIsPremium() {
        return isPremium;
    }

    public void setIsPremium(Boolean isPremium) {
        this.isPremium = isPremium;
    }

    public Boolean getPublishImmediately() {
        return publishImmediately;
    }

    public void setPublishImmediately(Boolean publishImmediately) {
        this.publishImmediately = publishImmediately;
    }
}
