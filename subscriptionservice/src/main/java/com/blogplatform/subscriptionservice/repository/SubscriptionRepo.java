package com.blogplatform.subscriptionservice.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;


import com.blogplatform.subscriptionservice.model.SubscriptionUser;

@Repository
public interface SubscriptionRepo extends MongoRepository<SubscriptionUser,String>{

}
