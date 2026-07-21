package com.mfoteino.letsplay.user;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface UserRepository extends MongoRepository<UserDocument, String> {

	Optional<UserDocument> findByEmail(String email);

	boolean existsByEmail(String email);

}


/*
[`UserRepository.java`] is the database-access interface:
public interface UserRepository
        extends MongoRepository<UserDocument, String>
By extending MongoRepository, it automatically receives methods such as:
findAll()
findById(id)
save(user)
deleteById(id)


It also declares:
Optional<UserDocument> findByEmail(String email);
boolean existsByEmail(String email);
Spring Data reads these method names and creates the MongoDB queries automatically.
 We do not write the implementation ourselves.


*/

