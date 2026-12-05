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
    boolean createProduct(Product product);
    Product findBySku(int sku);
    int getProductCount(int categoryId);
}
