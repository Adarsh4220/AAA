package com.business.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import com.business.entities.User;
import com.business.services.UserServices;

import java.util.List;

@Controller
public class UserController
{
	@Autowired
	private UserServices services;

	@PostMapping("/addingUser")
	public String addUser(@ModelAttribute User user) {

		System.out.println(user);

		services.addUser(user);

		return "redirect:/login";
	}

	@PutMapping("/updatingUser/{id}")
	public String updateUser(User user, @PathVariable("id") int id)
	{
		this.services.updateUser(user, id);
		return "redirect:/Update_User";
	}

	@GetMapping("/users")
	public List<User> getUser() {
		return services.getAllUser();
	}
	@DeleteMapping("/deleteUser/{id}")
	public String deleteUser(@PathVariable("id" )int id)
	{
		this.services.deleteUser(id);
		return "redirect:/Users";
	}
	@GetMapping("/register")
	public String register() {
		return "Register";
	}


}
