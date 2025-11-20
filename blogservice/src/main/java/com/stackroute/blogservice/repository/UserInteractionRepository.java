package com.stackroute.favoriteservice.repository;

import com.stackroute.favoriteservice.model.UserInteraction;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserInteractionRepository extends MongoRepository<UserInteraction, String> {

    Optional<UserInteraction> findByUserIdAndPostId(String userId, String postId);

    List<UserInteraction> findByUserIdAndIsReadTrueOrderByLastReadAtDesc(String userId);

    List<UserInteraction> findByUserIdAndIsBookmarkedTrue(String userId);

    List<UserInteraction> findByUserIdAndIsClappedTrue(String userId);

    void deleteByPostId(String postId);
}
