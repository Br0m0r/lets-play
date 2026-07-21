package com.mfoteino.letsplay.user;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import com.mfoteino.letsplay.product.ProductRepository;
import com.mfoteino.letsplay.user.api.UserResponse;
import com.mfoteino.letsplay.user.api.UserResponseMapper;
import com.mfoteino.letsplay.user.api.UserUpdateRequest;

@Service
public class UserService {

	private final UserRepository userRepository;
	private final ProductRepository productRepository;

	@Autowired
	public UserService(UserRepository userRepository, ProductRepository productRepository) {
		this.userRepository = userRepository;
		this.productRepository = productRepository;
	}

	public List<UserResponse> findAll() {
		return userRepository.findAll().stream()
				.map(UserResponseMapper::fromDocument)
				.toList();
	}

	public UserResponse findById(String id) {
		return userRepository.findById(id)
				.map(UserResponseMapper::fromDocument)
				.orElseThrow(UserNotFoundException::new);
	}

	public UserResponse update(String id, UserUpdateRequest request) {
		Objects.requireNonNull(request, "request must not be null");
		UserDocument user = userRepository.findById(id).orElseThrow(UserNotFoundException::new);
		String normalizedEmail = request.email().toLowerCase(Locale.ROOT);

		userRepository.findByEmail(normalizedEmail)
				.filter(existing -> !id.equals(existing.getId()))
				.ifPresent(existing -> {
					throw new DuplicateEmailException();
				});

		user.setName(request.name());
		user.setEmail(normalizedEmail);
		try {
			return UserResponseMapper.fromDocument(userRepository.save(user));
		} catch (DuplicateKeyException exception) {
			throw new DuplicateEmailException();
		}
	}

	public void delete(String id) {
		userRepository.findById(id).orElseThrow(UserNotFoundException::new);
		if (productRepository.existsByOwnerId(id)) {
			throw new UserDeletionConflictException();
		}
		userRepository.deleteById(id);
	}
}


/*
@Service tells Spring that UserService is an application service and should be created and managed as a Spring bean.
The class contains user-related business operations.
---------------
private final UserRepository userRepository;
private final ProductRepository productRepository;

These are dependencies the service needs:
userRepository reads and writes users in MongoDB.
productRepository is needed when deleting a user, so the service can check whether that user still owns products.
final means each reference must be assigned once, during construction, and cannot later be replaced.


@Autowired
public UserService(
        UserRepository userRepository,
        ProductRepository productRepository) {
This is constructor injection. When Spring creates UserService,
 it finds the required UserRepository and ProductRepository beans and passes them into this constructor.
 @Autowired explicitly tells Spring to use this constructor.



this.userRepository = userRepository;
this.productRepository = productRepository;
The parameter on the right is assigned to the class field on the left.
 this.userRepository means “the field belonging to this object,”
 while userRepository alone means the constructor parameter.
 After construction, methods such as findAll, update, and delete can use these repository dependencies.
 This keeps database access outside the controller and makes the service easier to test.



*/
