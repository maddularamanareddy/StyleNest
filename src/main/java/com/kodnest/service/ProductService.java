package com.kodnest.service;

import java.util.List;

import com.kodnest.entity.Products;

public interface ProductService {
  public List<Products> getProductByCategory(String  categoryName);
  public List<String> getProductImages(int productId);
}
