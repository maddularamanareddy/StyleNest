package com.kodnest.service;

import java.util.Map;

import com.kodnest.entity.User;

public interface OrderService {
	
	public Map<String,Object> getOrdersForUser(User user);

}
