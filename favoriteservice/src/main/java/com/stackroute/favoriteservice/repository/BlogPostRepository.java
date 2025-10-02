package com.stackroute.favoriteservice.repository;

import com.stackroute.favoriteservice.model.BlogPost;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BlogPostRepository extends MongoRepository<BlogPost, String> {
    
    Page<BlogPost> findByStatusOrderByPublishedAtDesc(String status, Pageable pageable);
    
    Page<BlogPost> findByAuthorIdAndStatusOrderByPublishedAtDesc(String authorId, String status, Pageable pageable);
    
    Page<BlogPost> findByCategoryAndStatusOrderByPublishedAtDesc(String category, String status, Pageable pageable);
    
    List<BlogPost> findTop10ByStatusOrderByClapsDescViewsDesc(String status);
    
    List<BlogPost> findByBookmarkedByContaining(String userId);
    
    @Query("{'tags': {$in: ?0}, 'status': 'PUBLISHED'}")
    List<BlogPost> findByTagsInAndStatus(List<String> tags, String status);
    
    List<BlogPost> findByAuthorId(String authorId);
    
    Optional<BlogPost> findBySourceAndSourceKey(String source, String sourceKey);
}
