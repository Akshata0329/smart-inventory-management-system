package com.inventory.service;

import java.util.List;
import com.inventory.dao.CustomerDAO;
import com.inventory.dao.CustomerDAOImpl;
import com.inventory.dao.BillDAO;
import com.inventory.dao.BillDAOImpl;
import com.inventory.model.Customer;
import com.inventory.model.Bill;

/**
 * Service Layer class for managing Customer profiles and purchase histories.
 */
public class CustomerService {
    private final CustomerDAO customerDAO;
    private final BillDAO billDAO;

    public CustomerService() {
        this.customerDAO = new CustomerDAOImpl();
        this.billDAO = new BillDAOImpl();
    }

    public CustomerService(CustomerDAO customerDAO, BillDAO billDAO) {
        this.customerDAO = customerDAO;
        this.billDAO = billDAO;
    }

    /**
     * Registers a new customer, automatically generating their QR Code and saving the token.
     */
    public boolean addCustomer(Customer customer) throws ServiceException {
        validateCustomer(customer);
        
        // Check duplicate phone
        Customer existing = customerDAO.getCustomerByPhone(customer.getPhone());
        if (existing != null) {
            throw new ServiceException("A customer with this phone number already exists.");
        }
        
        // Write standard temp placeholder
        customer.setQrCode("TEMP_PLACEHOLDER");
        boolean result = customerDAO.addCustomer(customer);
        if (result) {
            // Set unique token using database generated ID
            String qrToken = "QR_CUST_" + customer.getCustomerId();
            customer.setQrCode(qrToken);
            
            // Generate QR Code PNG
            boolean qrGenerated = com.inventory.utils.QRCodeUtil.generateCustomerQRCode(customer);
            if (qrGenerated) {
                customerDAO.updateCustomer(customer);
            }
            
            NotificationService.showCustomerRegistered();
        }
        return result;
    }

    /**
     * Retrieves a customer by unique ID.
     */
    public Customer getCustomerById(int customerId) {
        return customerDAO.getCustomerById(customerId);
    }

    /**
     * Retrieves a customer by phone number.
     */
    public Customer getCustomerByPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return null;
        }
        return customerDAO.getCustomerByPhone(phone.trim());
    }

    /**
     * Retrieves a customer by QR code token.
     */
    public Customer getCustomerByQRCode(String qrCode) {
        if (qrCode == null || qrCode.trim().isEmpty()) {
            return null;
        }
        return customerDAO.getCustomerByQRCode(qrCode.trim());
    }

    /**
     * Retrieves all registered customers.
     */
    public List<Customer> getAllCustomers() {
        return customerDAO.getAllCustomers();
    }

    /**
     * Updates an existing customer's information.
     */
    public boolean updateCustomer(Customer customer) throws ServiceException {
        if (customer.getCustomerId() <= 0) {
            throw new ServiceException("Invalid Customer ID for update.");
        }
        validateCustomer(customer);
        
        // Ensure updated phone does not conflict with another customer
        Customer existing = customerDAO.getCustomerByPhone(customer.getPhone());
        if (existing != null && existing.getCustomerId() != customer.getCustomerId()) {
            throw new ServiceException("Another customer with this phone number already exists.");
        }

        return customerDAO.updateCustomer(customer);
    }

    /**
     * Deletes a customer profile.
     */
    public boolean deleteCustomer(int customerId) {
        return customerDAO.deleteCustomer(customerId);
    }

    /**
     * Fetches all invoice history associated with a customer.
     */
    public List<Bill> getCustomerPurchaseHistory(int customerId) {
        return billDAO.getBillsByCustomerId(customerId);
    }

    /**
     * Validates basic customer information.
     */
    private void validateCustomer(Customer customer) throws ServiceException {
        if (customer.getName() == null || customer.getName().trim().isEmpty()) {
            throw new ServiceException("Customer name cannot be empty.");
        }
        String name = customer.getName().trim();
        if (name.length() < 3 || name.length() > 50) {
            throw new ServiceException("Customer name must be between 3 and 50 characters.");
        }
        if (!name.matches("^[a-zA-Z\\s]+$")) {
            throw new ServiceException("Customer name can only contain alphabets and spaces.");
        }
        
        if (customer.getPhone() == null || customer.getPhone().trim().isEmpty()) {
            throw new ServiceException("Customer phone number cannot be empty.");
        }
        String phone = customer.getPhone().trim();
        if (!phone.matches("^[6-9][0-9]{9}$")) {
            throw new ServiceException("Phone number must contain exactly 10 digits and start with 6, 7, 8, or 9.");
        }
        
        if (customer.getLoyaltyPoints() < 0) {
            throw new ServiceException("Loyalty points cannot be negative.");
        }
    }
}
