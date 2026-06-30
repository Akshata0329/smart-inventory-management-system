package com.inventory.dao;

import java.util.List;
import com.inventory.model.Customer;

/**
 * Data Access Object (DAO) Interface for Customer operations.
 * Defines standard CRUD and lookup operations.
 */
public interface CustomerDAO {

    /**
     * Inserts a new customer into the database.
     * 
     * @param customer the Customer object to insert
     * @return true if insertion was successful, false otherwise
     */
    boolean addCustomer(Customer customer);

    /**
     * Retrieves a customer by their unique ID.
     * 
     * @param customerId the ID of the customer
     * @return the Customer object if found, null otherwise
     */
    Customer getCustomerById(int customerId);

    /**
     * Retrieves a customer by their unique phone number.
     * 
     * @param phone the customer's phone number
     * @return the Customer object if found, null otherwise
     */
    Customer getCustomerByPhone(String phone);

    /**
     * Retrieves a customer by their QR code token.
     * 
     * @param qrCode the customer's QR code token
     * @return the Customer object if found, null otherwise
     */
    Customer getCustomerByQRCode(String qrCode);

    /**
     * Retrieves all customers from the database.
     * 
     * @return a List of all Customer objects
     */
    List<Customer> getAllCustomers();

    /**
     * Updates an existing customer's details in the database.
     * 
     * @param customer the Customer object containing updated details
     * @return true if the update was successful, false otherwise
     */
    boolean updateCustomer(Customer customer);

    /**
     * Deletes a customer from the database by their ID.
     * 
     * @param customerId the ID of the customer to delete
     * @return true if deletion was successful, false otherwise
     */
    boolean deleteCustomer(int customerId);
}
