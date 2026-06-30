package com.inventory.service;

import java.util.List;
import com.inventory.dao.ProductDAO;
import com.inventory.dao.ProductDAOImpl;
import com.inventory.model.Product;

/**
 * Service Layer class for managing Product business logic.
 * Decouples DAO operations from validations and user alerts.
 */
public class ProductService {
    private final ProductDAO productDAO;

    public ProductService() {
        this.productDAO = new ProductDAOImpl();
    }

    // Allows injection for testing if needed
    public ProductService(ProductDAO productDAO) {
        this.productDAO = productDAO;
    }

    /**
     * Adds a product after validating its properties.
     */
    public boolean addProduct(Product product) throws ServiceException {
        validateProduct(product);
        
        // Check for duplicate name and category
        List<Product> allProducts = productDAO.getAllProducts();
        if (allProducts != null) {
            for (Product p : allProducts) {
                if (p.getName().trim().equalsIgnoreCase(product.getName().trim()) &&
                    p.getCategory().trim().equalsIgnoreCase(product.getCategory().trim())) {
                    throw new ServiceException("A product with this name and category already exists.");
                }
            }
        }

        boolean result = productDAO.addProduct(product);
        if (result) {
            NotificationService.showProductAdded();
            checkLowStock(product);
        }
        return result;
    }

    /**
     * Retrieves a product by its unique ID.
     */
    public Product getProductById(int productId) {
        return productDAO.getProductById(productId);
    }

    /**
     * Retrieves all products.
     */
    public List<Product> getAllProducts() {
        return productDAO.getAllProducts();
    }

    /**
     * Updates an existing product after validating its details.
     */
    public boolean updateProduct(Product product) throws ServiceException {
        if (product.getProductId() <= 0) {
            throw new ServiceException("Invalid Product ID for update.");
        }
        validateProduct(product);

        // Check for duplicate name and category (excluding current product ID)
        List<Product> allProducts = productDAO.getAllProducts();
        if (allProducts != null) {
            for (Product p : allProducts) {
                if (p.getProductId() != product.getProductId() &&
                    p.getName().trim().equalsIgnoreCase(product.getName().trim()) &&
                    p.getCategory().trim().equalsIgnoreCase(product.getCategory().trim())) {
                    throw new ServiceException("Another product with this name and category already exists.");
                }
            }
        }

        boolean result = productDAO.updateProduct(product);
        if (result) {
            NotificationService.showProductUpdated();
            checkLowStock(product);
        }
        return result;
    }

    /**
     * Deletes a product.
     */
    public boolean deleteProduct(int productId) {
        return productDAO.deleteProduct(productId);
    }

    /**
     * Searches products by keyword.
     */
    public List<Product> searchProducts(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllProducts();
        }
        return productDAO.searchProducts(keyword.trim());
    }

    /**
     * Updates stock level directly and triggers low stock alert if needed.
     */
    public boolean updateStock(int productId, int quantity) throws ServiceException {
        if (quantity < 0) {
            throw new ServiceException("Quantity cannot be negative.");
        }
        Product product = productDAO.getProductById(productId);
        if (product == null) {
            throw new ServiceException("Product not found.");
        }
        
        boolean result = productDAO.updateStock(productId, quantity);
        if (result) {
            NotificationService.showStockUpdated();
            product.setQuantity(quantity);
            checkLowStock(product);
        }
        return result;
    }

    /**
     * Validates basic product properties.
     */
    private void validateProduct(Product product) throws ServiceException {
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            throw new ServiceException("Product name cannot be empty.");
        }
        String name = product.getName().trim();
        if (name.length() < 3 || name.length() > 50) {
            throw new ServiceException("Product Name must be between 3 and 50 characters.");
        }
        if (product.getCategory() == null || product.getCategory().trim().isEmpty()) {
            throw new ServiceException("Product category cannot be empty.");
        }
        if (product.getPrice() <= 0) {
            throw new ServiceException("Product price must be greater than 0.");
        }
        if (product.getQuantity() < 0) {
            throw new ServiceException("Product quantity cannot be negative.");
        }
        if (product.getMinimumStock() < 0) {
            throw new ServiceException("Product minimum stock cannot be negative.");
        }
        if (product.getProductId() == 0 && product.getMinimumStock() > product.getQuantity()) {
            throw new ServiceException("Minimum stock alert threshold cannot exceed initial available quantity for new products.");
        }
    }

    /**
     * Internal check to trigger a low-stock alert when threshold is crossed.
     */
    private void checkLowStock(Product product) {
        if (product.getQuantity() <= product.getMinimumStock()) {
            NotificationService.showLowStockDetected(product.getName(), product.getQuantity());
        }
    }
}
