package com.stackroute.favoriteservice.service;

import com.stackroute.favoriteservice.dto.CreateBlogPostRequest;
import com.stackroute.favoriteservice.dto.UpdateBlogPostRequest;
import com.stackroute.favoriteservice.exception.BlogPostNotFoundException;
import com.stackroute.favoriteservice.exception.UnauthorizedAccessException;
import com.stackroute.favoriteservice.model.BlogPost;
import com.stackroute.favoriteservice.model.UserInteraction;
import com.stackroute.favoriteservice.repository.BlogPostRepository;
import com.stackroute.favoriteservice.repository.UserInteractionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class BlogService {

    private static final Logger logger = LoggerFactory.getLogger(BlogService.class);
    private static final int AVERAGE_WORDS_PER_MINUTE = 200; // Average reading speed

    @Autowired
    private BlogPostRepository blogPostRepository;

    @Autowired
    private UserInteractionRepository userInteractionRepository;

    /**
     * Create a new blog post from DTO
     */
    public BlogPost createPostFromDTO(CreateBlogPostRequest request) {
        BlogPost blogPost = new BlogPost();
        blogPost.setAuthorId(request.getAuthorId());
        blogPost.setTitle(request.getTitle());
        blogPost.setContent(request.getContent());
        blogPost.setExcerpt(request.getExcerpt() != null ? request.getExcerpt() : generateExcerpt(request.getContent()));
        blogPost.setCoverImageUrl(request.getCoverImageUrl());
        blogPost.setTags(request.getTags() != null ? request.getTags() : new ArrayList<>());
        blogPost.setCategory(request.getCategory());
        blogPost.setIsPremium(request.getIsPremium() != null ? request.getIsPremium() : false);
        blogPost.setReadingTime(calculateReadingTime(request.getContent()));
        blogPost.setCreatedAt(LocalDateTime.now());
        blogPost.setUpdatedAt(LocalDateTime.now());
        blogPost.setClaps(0);
        blogPost.setViews(0);
        blogPost.setCommentsCount(0);
        blogPost.setBookmarkedBy(new ArrayList<>());

        // Set status based on publishImmediately flag
        if (request.getPublishImmediately() != null && request.getPublishImmediately()) {
            blogPost.setStatus("PUBLISHED");
            blogPost.setPublishedAt(LocalDateTime.now());
        } else {
            blogPost.setStatus("DRAFT");
        }

        BlogPost savedPost = blogPostRepository.save(blogPost);
        logger.info("Created blog post: {} by author: {}", savedPost.getPostId(), savedPost.getAuthorId());
        return savedPost;
    }

    /**
     * Update an existing blog post
     */
    public BlogPost updatePost(String postId, String authorId, UpdateBlogPostRequest request) {
        BlogPost existingPost = blogPostRepository.findById(postId)
                .orElseThrow(() -> new BlogPostNotFoundException("Blog post not found with id: " + postId));

        // Verify author ownership
        if (!existingPost.getAuthorId().equals(authorId)) {
            throw new UnauthorizedAccessException("You are not authorized to update this post");
        }

        // Update fields if provided
        if (request.getTitle() != null) {
            existingPost.setTitle(request.getTitle());
        }
        if (request.getContent() != null) {
            existingPost.setContent(request.getContent());
            existingPost.setReadingTime(calculateReadingTime(request.getContent()));

            // Auto-update excerpt if content changed and no custom excerpt provided
            if (request.getExcerpt() == null) {
                existingPost.setExcerpt(generateExcerpt(request.getContent()));
            }
        }
        if (request.getExcerpt() != null) {
            existingPost.setExcerpt(request.getExcerpt());
        }
        if (request.getCoverImageUrl() != null) {
            existingPost.setCoverImageUrl(request.getCoverImageUrl());
        }
        if (request.getTags() != null) {
            existingPost.setTags(request.getTags());
        }
        if (request.getCategory() != null) {
            existingPost.setCategory(request.getCategory());
        }
        if (request.getIsPremium() != null) {
            existingPost.setIsPremium(request.getIsPremium());
        }
        if (request.getStatus() != null && isValidStatus(request.getStatus())) {
            String oldStatus = existingPost.getStatus();
            existingPost.setStatus(request.getStatus());

            // If changing from DRAFT to PUBLISHED, set published date
            if ("DRAFT".equals(oldStatus) && "PUBLISHED".equals(request.getStatus())) {
                existingPost.setPublishedAt(LocalDateTime.now());
            }
        }

        existingPost.setUpdatedAt(LocalDateTime.now());

        BlogPost updatedPost = blogPostRepository.save(existingPost);
        logger.info("Updated blog post: {} by author: {}", updatedPost.getPostId(), updatedPost.getAuthorId());
        return updatedPost;
    }

    /**
     * Delete a blog post
     */
    public void deletePost(String postId, String authorId) {
        BlogPost existingPost = blogPostRepository.findById(postId)
                .orElseThrow(() -> new BlogPostNotFoundException("Blog post not found with id: " + postId));

        // Verify author ownership
        if (!existingPost.getAuthorId().equals(authorId)) {
            throw new UnauthorizedAccessException("You are not authorized to delete this post");
        }

        // Delete associated user interactions
        userInteractionRepository.deleteByPostId(postId);

        // Delete the post
        blogPostRepository.deleteById(postId);
        logger.info("Deleted blog post: {} by author: {}", postId, authorId);
    }

    /**
     * Calculate reading time based on word count
     */
    private int calculateReadingTime(String content) {
        if (content == null || content.isEmpty()) {
            return 1;
        }

        // Remove HTML tags if present
        String plainText = content.replaceAll("<[^>]*>", "");

        // Count words
        String[] words = plainText.trim().split("\\s+");
        int wordCount = words.length;

        // Calculate reading time (minimum 1 minute)
        int readingTime = (int) Math.ceil((double) wordCount / AVERAGE_WORDS_PER_MINUTE);
        return Math.max(1, readingTime);
    }

    /**
     * Generate excerpt from content
     */
    private String generateExcerpt(String content) {
        if (content == null || content.isEmpty()) {
            return "";
        }

        // Remove HTML tags
        String plainText = content.replaceAll("<[^>]*>", "");

        // Take first 150 characters
        int maxLength = 150;
        if (plainText.length() <= maxLength) {
            return plainText;
        }

        // Try to cut at last space before maxLength
        String excerpt = plainText.substring(0, maxLength);
        int lastSpace = excerpt.lastIndexOf(' ');
        if (lastSpace > 0) {
            excerpt = excerpt.substring(0, lastSpace);
        }

        return excerpt + "...";
    }

    /**
     * Validate post status
     */
    private boolean isValidStatus(String status) {
        return status.equals("DRAFT") || status.equals("PUBLISHED") || status.equals("ARCHIVED");
    }

    // Legacy create method (kept for backward compatibility)
    @Deprecated
    public BlogPost createPost(BlogPost blogPost) {
        blogPost.setCreatedAt(LocalDateTime.now());
        blogPost.setUpdatedAt(LocalDateTime.now());
        blogPost.setStatus("DRAFT");
        if (blogPost.getReadingTime() == null || blogPost.getReadingTime() == 0) {
            blogPost.setReadingTime(calculateReadingTime(blogPost.getContent()));
        }
        if (blogPost.getExcerpt() == null || blogPost.getExcerpt().isEmpty()) {
            blogPost.setExcerpt(generateExcerpt(blogPost.getContent()));
        }
        return blogPostRepository.save(blogPost);
    }
    
    // Publish a blog post
    public BlogPost publishPost(String postId) {
        Optional<BlogPost> postOpt = blogPostRepository.findById(postId);
        if (postOpt.isPresent()) {
            BlogPost post = postOpt.get();
            post.setStatus("PUBLISHED");
            post.setPublishedAt(LocalDateTime.now());
            post.setUpdatedAt(LocalDateTime.now());
            return blogPostRepository.save(post);
        }
        return null;
    }
    
    // Get all published posts with pagination
    public Page<BlogPost> getAllPublishedPosts(Pageable pageable) {
        return blogPostRepository.findByStatusOrderByPublishedAtDesc("PUBLISHED", pageable);
    }
    
    // Get posts by author
    public Page<BlogPost> getPostsByAuthor(String authorId, Pageable pageable) {
        return blogPostRepository.findByAuthorIdAndStatusOrderByPublishedAtDesc(authorId, "PUBLISHED", pageable);
    }
    
    // Get posts by category
    public Page<BlogPost> getPostsByCategory(String category, Pageable pageable) {
        return blogPostRepository.findByCategoryAndStatusOrderByPublishedAtDesc(category, "PUBLISHED", pageable);
    }
    
    // Get trending posts
    public List<BlogPost> getTrendingPosts(int limit) {
        return blogPostRepository.findTop10ByStatusOrderByClapsDescViewsDesc("PUBLISHED");
    }
    
    // Clap on a post
    public boolean clapPost(String userId, String postId, int clapsCount) {
        Optional<BlogPost> postOpt = blogPostRepository.findById(postId);
        if (postOpt.isPresent()) {
            BlogPost post = postOpt.get();
            post.setClaps(post.getClaps() + clapsCount);
            blogPostRepository.save(post);
            
            // Update user interaction
            UserInteraction interaction = getUserInteraction(userId, postId);
            interaction.setIsClapped(true);
            interaction.setClapsCount(interaction.getClapsCount() + clapsCount);
            interaction.setUpdatedAt(LocalDateTime.now());
            userInteractionRepository.save(interaction);
            
            return true;
        }
        return false;
    }
    
    // Bookmark a post
    public boolean bookmarkPost(String userId, String postId) {
        Optional<BlogPost> postOpt = blogPostRepository.findById(postId);
        if (postOpt.isPresent()) {
            BlogPost post = postOpt.get();
            if (!post.getBookmarkedBy().contains(userId)) {
                post.getBookmarkedBy().add(userId);
                blogPostRepository.save(post);
            }
            
            // Update user interaction
            UserInteraction interaction = getUserInteraction(userId, postId);
            interaction.setIsBookmarked(true);
            interaction.setUpdatedAt(LocalDateTime.now());
            userInteractionRepository.save(interaction);
            
            return true;
        }
        return false;
    }
    
    // Remove bookmark
    public boolean removeBookmark(String userId, String postId) {
        Optional<BlogPost> postOpt = blogPostRepository.findById(postId);
        if (postOpt.isPresent()) {
            BlogPost post = postOpt.get();
            post.getBookmarkedBy().remove(userId);
            blogPostRepository.save(post);
            
            // Update user interaction
            UserInteraction interaction = getUserInteraction(userId, postId);
            interaction.setIsBookmarked(false);
            interaction.setUpdatedAt(LocalDateTime.now());
            userInteractionRepository.save(interaction);
            
            return true;
        }
        return false;
    }
    
    // Record post view
    public void recordPostView(String userId, String postId) {
        Optional<BlogPost> postOpt = blogPostRepository.findById(postId);
        if (postOpt.isPresent()) {
            BlogPost post = postOpt.get();
            post.setViews(post.getViews() + 1);
            blogPostRepository.save(post);
            
            // Update user interaction
            UserInteraction interaction = getUserInteraction(userId, postId);
            interaction.setIsRead(true);
            interaction.setLastReadAt(LocalDateTime.now());
            interaction.setUpdatedAt(LocalDateTime.now());
            userInteractionRepository.save(interaction);
        }
    }
    
    // Get user's bookmarked posts
    public List<BlogPost> getUserBookmarkedPosts(String userId) {
        return blogPostRepository.findByBookmarkedByContaining(userId);
    }
    
    // Get user's reading history
    public List<UserInteraction> getUserReadingHistory(String userId) {
        return userInteractionRepository.findByUserIdAndIsReadTrueOrderByLastReadAtDesc(userId);
    }
    
    // Get post by ID
    public Optional<BlogPost> getPostById(String postId) {
        return blogPostRepository.findById(postId);
    }
    
    // Helper method to get or create user interaction
    private UserInteraction getUserInteraction(String userId, String postId) {
        Optional<UserInteraction> interactionOpt = userInteractionRepository.findByUserIdAndPostId(userId, postId);
        if (interactionOpt.isPresent()) {
            return interactionOpt.get();
        } else {
            return new UserInteraction(userId, postId);
        }
    }
    
    // Create S3 processed blog post
    public BlogPost createS3ProcessedPost(BlogPost blogPost) {
        // Check if post already exists
        Optional<BlogPost> existingPost = blogPostRepository.findBySourceAndSourceKey(blogPost.getSource(), blogPost.getSourceKey());
        
        if (existingPost.isPresent()) {
            // Update existing post
            BlogPost existing = existingPost.get();
            existing.setTitle(blogPost.getTitle());
            existing.setContent(blogPost.getContent());
            existing.setExcerpt(blogPost.getExcerpt());
            existing.setTags(blogPost.getTags());
            existing.setCategory(blogPost.getCategory());
            existing.setFeaturedImageUrl(blogPost.getFeaturedImageUrl());
            existing.setUpdatedAt(LocalDateTime.now());
            return blogPostRepository.save(existing);
        } else {
            // Create new post
            blogPost.setCreatedAt(LocalDateTime.now());
            blogPost.setUpdatedAt(LocalDateTime.now());
            blogPost.setStatus("PUBLISHED");
            blogPost.setPublishedAt(LocalDateTime.now());
            return blogPostRepository.save(blogPost);
        }
    }
}
