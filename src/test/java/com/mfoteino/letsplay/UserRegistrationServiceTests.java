package com.mfoteino.letsplay;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.mfoteino.letsplay.user.DuplicateEmailException;
import com.mfoteino.letsplay.user.UserDocument;
import com.mfoteino.letsplay.user.UserRegistrationService;
import com.mfoteino.letsplay.user.UserRepository;
import com.mfoteino.letsplay.user.api.UserCreateRequest;

@ExtendWith(MockitoExtension.class)
class UserRegistrationServiceTests {

	@Mock
	private UserRepository userRepository;

	@Mock
	private PasswordEncoder passwordEncoder;

	@InjectMocks
	private UserRegistrationService registrationService;

	@Test
	void translatesDatabaseDuplicateWithoutRetainingDatabaseDetails() {
		var request = new UserCreateRequest("Ada Lovelace", "Ada@Example.COM", "p5-service-test-password");
		when(userRepository.existsByEmail("ada@example.com")).thenReturn(false);
		when(passwordEncoder.encode(request.password())).thenReturn("{bcrypt}encoded-value");
		when(userRepository.save(any(UserDocument.class)))
				.thenThrow(new DuplicateKeyException("duplicate key for ada@example.com"));

		DuplicateEmailException thrown = assertThrows(
				DuplicateEmailException.class,
				() -> registrationService.register(request));

		assertThat(thrown)
				.hasMessage("Email is already registered")
				.hasNoCause();

		var documentCaptor = ArgumentCaptor.forClass(UserDocument.class);
		verify(userRepository).save(documentCaptor.capture());
		assertThat(documentCaptor.getValue())
				.extracting(
						UserDocument::getEmail,
						UserDocument::getPasswordHash,
						UserDocument::getRole)
				.containsExactly("ada@example.com", "{bcrypt}encoded-value", "user");
	}

}
