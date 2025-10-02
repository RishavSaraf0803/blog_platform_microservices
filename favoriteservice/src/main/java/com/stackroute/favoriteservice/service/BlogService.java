package com.stackroute.favoriteservice.service;

import com.stackroute.favoriteservice.model.BlogPost;
import com.stackroute.favoriteservice.model.UserInteraction;
import com.stackroute.favoriteservice.repository.BlogPostRepository;
import com.stackroute.favoriteservice.repository.UserInteractionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class BlogService {
    
    @Autowired
    private BlogPostRepository blogPostRepository;
    
    @Autowired
    private UserInteractionRepository userInteractionRepository;
    
    // Create a new blog post
    public BlogPost createPost(BlogPost blogPost) {
        blogPost.setCreatedAt(LocalDateTime.now());
        blogPost.setUpdatedAt(LocalDateTime.now());
        blogPost.setStatus("DRAFT");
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
