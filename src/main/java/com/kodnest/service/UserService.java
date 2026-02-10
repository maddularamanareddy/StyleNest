package com.kodnest.service;

import com.kodnest.entity.User;

public interface UserService {
	public User registerUser(User user);
	public void forgotPassword(String email, String newPassword);

}
