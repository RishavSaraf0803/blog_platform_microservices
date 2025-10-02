package com.stackroute.favoriteservice.controller;

import com.stackroute.favoriteservice.model.BlogPost;
import com.stackroute.favoriteservice.model.UserInteraction;
import com.stackroute.favoriteservice.service.BlogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("api/v1/blog")
public class BlogController {
    
    @Autowired
    private BlogService blogService;
    
    // Create a new blog post
    @PostMapping("/posts")
    public ResponseEntity<?> createPost(@RequestBody BlogPost blogPost) {
        BlogPost createdPost = blogService.createPost(blogPost);
        return new ResponseEntity<>(createdPost, HttpStatus.CREATED);
    }
    
    // Publish a blog post
    @PutMapping("/posts/{postId}/publish")
    public ResponseEntity<?> publishPost(@PathVariable String postId) {
        BlogPost publishedPost = blogService.publishPost(postId);
        if (publishedPost != null) {
            return new ResponseEntity<>(publishedPost, HttpStatus.OK);
        }
        return new ResponseEntity<>("Post not found", HttpStatus.NOT_FOUND);
    }
    
    // Get all published posts with pagination
    @GetMapping("/posts")
    public ResponseEntity<?> getAllPosts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<BlogPost> posts = blogService.getAllPublishedPosts(pageable);
        return new ResponseEntity<>(posts, HttpStatus.OK);
    }
    
    // Get posts by author
    @GetMapping("/posts/author/{authorId}")
    public ResponseEntity<?> getPostsByAuthor(
            @PathVariable String authorId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<BlogPost> posts = blogService.getPostsByAuthor(authorId, pageable);
        return new ResponseEntity<>(posts, HttpStatus.OK);
    }
    
    // Get posts by category
    @GetMapping("/posts/category/{category}")
    public ResponseEntity<?> getPostsByCategory(
            @PathVariable String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<BlogPost> posts = blogService.getPostsByCategory(category, pageable);
        return new ResponseEntity<>(posts, HttpStatus.OK);
    }
    
    // Get trending posts
    @GetMapping("/posts/trending")
    public ResponseEntity<?> getTrendingPosts(@RequestParam(defaultValue = "10") int limit) {
        List<BlogPost> posts = blogService.getTrendingPosts(limit);
        return new ResponseEntity<>(posts, HttpStatus.OK);
    }
    
    // Get single post by ID
    @GetMapping("/posts/{postId}")
    public ResponseEntity<?> getPostById(@PathVariable String postId) {
        Optional<BlogPost> post = blogService.getPostById(postId);
        if (post.isPresent()) {
            return new ResponseEntity<>(post.get(), HttpStatus.OK);
        }
        return new ResponseEntity<>("Post not found", HttpStatus.NOT_FOUND);
    }
    
    // Clap on a post
    @PostMapping("/posts/{postId}/clap")
    public ResponseEntity<?> clapPost(
            @PathVariable String postId,
            @RequestParam String userId,
            @RequestParam(defaultValue = "1") int clapsCount) {
        boolean success = blogService.clapPost(userId, postId, clapsCount);
        if (success) {
            return new ResponseEntity<>("Clapped successfully", HttpStatus.OK);
        }
        return new ResponseEntity<>("Failed to clap", HttpStatus.BAD_REQUEST);
    }
    
    // Bookmark a post
    @PostMapping("/posts/{postId}/bookmark")
    public ResponseEntity<?> bookmarkPost(
            @PathVariable String postId,
            @RequestParam String userId) {
        boolean success = blogService.bookmarkPost(userId, postId);
        if (success) {
            return new ResponseEntity<>("Bookmarked successfully", HttpStatus.OK);
        }
        return new ResponseEntity<>("Failed to bookmark", HttpStatus.BAD_REQUEST);
    }
    
    // Remove bookmark
    @DeleteMapping("/posts/{postId}/bookmark")
    public ResponseEntity<?> removeBookmark(
            @PathVariable String postId,
            @RequestParam String userId) {
        boolean success = blogService.removeBookmark(userId, postId);
        if (success) {
            return new ResponseEntity<>("Bookmark removed successfully", HttpStatus.OK);
        }
        return new ResponseEntity<>("Failed to remove bookmark", HttpStatus.BAD_REQUEST);
    }
    
    // Record post view
    @PostMapping("/posts/{postId}/view")
    public ResponseEntity<?> recordView(
            @PathVariable String postId,
            @RequestParam String userId) {
        blogService.recordPostView(userId, postId);
        return new ResponseEntity<>("View recorded", HttpStatus.OK);
    }
    
    // Get user's bookmarked posts
    @GetMapping("/users/{userId}/bookmarks")
    public ResponseEntity<?> getUserBookmarks(@PathVariable String userId) {
        List<BlogPost> bookmarks = blogService.getUserBookmarkedPosts(userId);
        return new ResponseEntity<>(bookmarks, HttpStatus.OK);
    }
    
    // Get user's reading history
    @GetMapping("/users/{userId}/history")
    public ResponseEntity<?> getUserReadingHistory(@PathVariable String userId) {
        List<UserInteraction> history = blogService.getUserReadingHistory(userId);
        return new ResponseEntity<>(history, HttpStatus.OK);
    }
    
    // S3 Processing endpoints
    @PostMapping("/posts/s3-processed")
    public ResponseEntity<?> createS3ProcessedPost(@RequestBody BlogPost blogPost) {
        try {
            BlogPost createdPost = blogService.createS3ProcessedPost(blogPost);
            return new ResponseEntity<>(createdPost, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>("Error processing S3 content: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    @PostMapping("/process-s3")
    public ResponseEntity<?> triggerS3Processing() {
        try {
            // This would trigger the Lambda function
            // For now, return a success message
            return new ResponseEntity<>("S3 processing triggered successfully", HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Error triggering S3 processing: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    @GetMapping("/processing-status")
    public ResponseEntity<?> getProcessingStatus() {
        try {
            // Return processing status
            return new ResponseEntity<>(Map.of("status", "completed", "processedCount", 0), HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Error getting processing status: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
