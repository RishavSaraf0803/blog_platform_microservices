package com.stackroute.favoriteservice.config;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.MongoTemplate;

/**
 * MongoDB Configuration - Creates indexes for performance optimization
 */
@Configuration
public class MongoConfig {

    private static final Logger logger = LoggerFactory.getLogger(MongoConfig.class);

    @Autowired
    private MongoTemplate mongoTemplate;

    @Bean
    public CommandLineRunner initializeMongoIndexes() {
        return args -> {
            logger.info("Initializing MongoDB indexes for blog service...");

            // Blog Posts Collection Indexes
            MongoCollection<Document> blogPostsCollection =
                mongoTemplate.getCollection("blog_posts");

            // Index on authorId for faster author queries
            blogPostsCollection.createIndex(
                Indexes.ascending("authorId"),
                new IndexOptions().name("idx_authorId")
            );

            // Index on status for filtering published/draft posts
            blogPostsCollection.createIndex(
                Indexes.ascending("status"),
                new IndexOptions().name("idx_status")
            );

            // Index on category for category filtering
            blogPostsCollection.createIndex(
                Indexes.ascending("category"),
                new IndexOptions().name("idx_category")
            );

            // Index on tags for tag-based search
            blogPostsCollection.createIndex(
                Indexes.ascending("tags"),
                new IndexOptions().name("idx_tags")
            );

            // Index on publishedAt for sorting by publish date
            blogPostsCollection.createIndex(
                Indexes.descending("publishedAt"),
                new IndexOptions().name("idx_publishedAt")
            );

            // Compound index for trending posts (status + claps + views)
            blogPostsCollection.createIndex(
                Indexes.compoundIndex(
                    Indexes.ascending("status"),
                    Indexes.descending("claps"),
                    Indexes.descending("views")
                ),
                new IndexOptions().name("idx_trending")
            );

            // Compound index for author's published posts
            blogPostsCollection.createIndex(
                Indexes.compoundIndex(
                    Indexes.ascending("authorId"),
                    Indexes.ascending("status"),
                    Indexes.descending("publishedAt")
                ),
                new IndexOptions().name("idx_author_posts")
            );

            // Compound index for category posts
            blogPostsCollection.createIndex(
                Indexes.compoundIndex(
                    Indexes.ascending("category"),
                    Indexes.ascending("status"),
                    Indexes.descending("publishedAt")
                ),
                new IndexOptions().name("idx_category_posts")
            );

            // Text index for full-text search on title and content
            blogPostsCollection.createIndex(
                Indexes.compoundIndex(
                    Indexes.text("title"),
                    Indexes.text("content"),
                    Indexes.text("excerpt")
                ),
                new IndexOptions().name("idx_text_search")
            );

            // User Interactions Collection Indexes
            MongoCollection<Document> userInteractionsCollection =
                mongoTemplate.getCollection("user_interactions");

            // Unique compound index on userId and postId
            userInteractionsCollection.createIndex(
                Indexes.compoundIndex(
                    Indexes.ascending("userId"),
                    Indexes.ascending("postId")
                ),
                new IndexOptions().name("idx_user_post").unique(true)
            );

            // Index on userId for user-specific queries
            userInteractionsCollection.createIndex(
                Indexes.ascending("userId"),
                new IndexOptions().name("idx_userId")
            );

            // Index on postId for post-specific queries
            userInteractionsCollection.createIndex(
                Indexes.ascending("postId"),
                new IndexOptions().name("idx_postId")
            );

            // Index on isBookmarked for bookmark queries
            userInteractionsCollection.createIndex(
                Indexes.compoundIndex(
                    Indexes.ascending("userId"),
                    Indexes.ascending("isBookmarked")
                ),
                new IndexOptions().name("idx_bookmarks")
            );

            // Index on lastReadAt for reading history
            userInteractionsCollection.createIndex(
                Indexes.descending("lastReadAt"),
                new IndexOptions().name("idx_lastReadAt")
            );

            logger.info("✅ MongoDB indexes created successfully");
        };
    }
}
