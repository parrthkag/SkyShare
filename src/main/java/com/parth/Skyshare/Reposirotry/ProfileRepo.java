package com.parth.Skyshare.Reposirotry;

import com.parth.Skyshare.modal.Profile;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface ProfileRepo extends MongoRepository<Profile,String> {

    Optional<Profile> findByEmail(String email);
    Profile findByClerkId(String clerkId);
    Boolean existsByClerkId(String clerkId);
}
