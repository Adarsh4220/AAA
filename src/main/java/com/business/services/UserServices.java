
package com.business.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.business.entities.User;
import com.business.repositories.UserRepository;

@Service
public class UserServices {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;


	// Get All Users
	public List<User> getAllUser() {

		return userRepository.findAll();
	}


	// Get Single User By ID
	public User getUser(int id) {

		return userRepository.findById(id)
				.orElseThrow(() ->
						new RuntimeException("User not found with ID: " + id));
	}


	// Get Single User By Email
	public User getUserByEmail(String email) {

		return userRepository.findByUemail(email)
				.orElseThrow(() ->
						new RuntimeException("User not found with email: " + email));
	}


	// Update User
	public void updateUser(User user, int id) {

		User existingUser = getUser(id);

		user.setU_id(id);

		// Preserve existing password if no new password is provided
		if (user.getUpassword() == null ||
				user.getUpassword().isBlank()) {

			user.setUpassword(existingUser.getUpassword());
		} else {
			user.setUpassword(
					passwordEncoder.encode(user.getUpassword())
			);
		}

		userRepository.save(user);
	}


	// Delete User
	public void deleteUser(int id) {

		userRepository.deleteById(id);
	}


	// Add User / Register
	public void addUser(User user) {

		user.setUpassword(
				passwordEncoder.encode(user.getUpassword())
		);

		userRepository.save(user);
	}


	// Validate Login Credentials
	public boolean validateLoginCredentials(
			String email, String password) {

		Optional<User> optionalUser =
				userRepository.findByUemail(email);

		if (optionalUser.isEmpty()) {
			return false;
		}

		User user = optionalUser.get();

		return passwordEncoder.matches(
				password,
				user.getUpassword()
		);
	}
}
