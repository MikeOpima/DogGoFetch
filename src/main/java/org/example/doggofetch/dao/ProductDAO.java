package org.example.doggofetch.dao;

import org.example.doggofetch.pojo.Product;

import java.util.ArrayList;

/**
 * ProductDAO
 * FEB2026
 */
public interface ProductDAO {
    ArrayList<Product> getAllProducts();
    Product getProduct(int id);
    boolean updateProduct(Product product);
    boolean deleteProduct(int id);
    void createProduct(Product product);
    int getProductCount(int categoryId);
}
