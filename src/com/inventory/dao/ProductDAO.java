package com.inventory.dao;

import java.util.List;
import com.inventory.model.Product;

/**
 * Data Access Object (DAO) Interface for Product operations.
 * Defines standard CRUD and search operations.
 */
public interface ProductDAO {
    
    /**
     * Inserts a new product into the database.
     * 
     * @param product the Product object to insert
     * @return true if insertion was successful, false otherwise
     */
    boolean addProduct(Product product);

    /**
     * Retrieves a product by its unique ID.
     * 
     * @param productId the ID of the product
     * @return the Product object if found, null otherwise
     */
    Product getProductById(int productId);

    /**
     * Retrieves all products from the database.
     * 
     * @return a List of all Product objects
     */
    List<Product> getAllProducts();

    /**
     * Updates an existing product's details in the database.
     * 
     * @param product the Product object containing updated details
     * @return true if the update was successful, false otherwise
     */
    boolean updateProduct(Product product);

    /**
     * Deletes a product from the database by its ID.
     * 
     * @param productId the ID of the product to delete
     * @return true if deletion was successful, false otherwise
     */
    boolean deleteProduct(int productId);

    /**
     * Searches for products by a keyword matching the name or category.
     * 
     * @param keyword the search keyword
     * @return a List of Product objects matching the keyword
     */
    List<Product> searchProducts(String keyword);

    /**
     * Updates only the stock quantity of a specific product.
     * 
     * @param productId the ID of the product
     * @param quantity the new quantity of the product
     * @return true if the stock was updated successfully, false otherwise
     */
    boolean updateStock(int productId, int quantity);
}
