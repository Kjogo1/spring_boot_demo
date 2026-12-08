package com.example.demo.service;

import com.example.demo.dto.CreateUserRequest;
import com.example.demo.dto.UpdateUserRequest;
import com.example.demo.dto.UserResponse;
import com.example.demo.exception.DuplicateUserException;
import com.example.demo.exception.UserNotFoundException;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

	private final UserRepository userRepository;

	@Transactional(readOnly = true)
	public List<UserResponse> findAll() {
		return userRepository.findAll().stream()
				.map(UserResponse::from)
				.toList();
	}

	@Transactional(readOnly = true)
	public UserResponse findById(Long id) {
		User user = userRepository.findById(id)
				.orElseThrow(() -> new UserNotFoundException(id));
		return UserResponse.from(user);
	}

	@Transactional
	public UserResponse create(CreateUserRequest request) {
		if (userRepository.existsByUsername(request.username())) {
			throw new DuplicateUserException("Username already exists: " + request.username());
		}
		if (userRepository.existsByEmail(request.email())) {
			throw new DuplicateUserException("Email already exists: " + request.email());
		}

		User user = User.builder()
				.username(request.username())
				.email(request.email())
				.createdAt(Instant.now())
				.build();

		return UserResponse.from(userRepository.save(user));
	}

	@Transactional
	public UserResponse update(Long id, UpdateUserRequest request) {
		User existing = userRepository.findById(id)
				.orElseThrow(() -> new UserNotFoundException(id));

		if (!existing.getUsername().equals(request.username())
				&& userRepository.existsByUsername(request.username())) {
			throw new DuplicateUserException("Username already exists: " + request.username());
		}
		if (!existing.getEmail().equals(request.email())
				&& userRepository.existsByEmail(request.email())) {
			throw new DuplicateUserException("Email already exists: " + request.email());
		}

		existing.setUsername(request.username());
		existing.setEmail(request.email());

		return UserResponse.from(userRepository.save(existing));
	}

	@Transactional
	public void delete(Long id) {
		if (!userRepository.existsById(id)) {
			throw new UserNotFoundException(id);
		}
		userRepository.deleteById(id);
	}

}
