package com.billing.service;

import com.billing.dao.CustomerDAO;
import com.billing.model.Customer;
import com.billing.util.TimeUtils;
import com.billing.util.ValidationException;
import com.billing.util.ValidationUtils;

import java.sql.SQLException;
import java.util.List;

public class CustomerService {

    private final CustomerDAO customerDAO = new CustomerDAO();

    public List<Customer> searchCustomers(String keyword) throws SQLException {
        return customerDAO.search(keyword);
    }

    public int countCustomers() throws SQLException {
        return customerDAO.count();
    }

    public void addCustomer(Customer customer) throws ValidationException, SQLException {
        validate(customer);
        String now = TimeUtils.now();
        customer.setCreatedAt(now);
        customer.setUpdatedAt(now);
        customerDAO.insert(customer);
    }

    public void updateCustomer(Customer customer) throws ValidationException, SQLException {
        validate(customer);
        customer.setUpdatedAt(TimeUtils.now());
        customerDAO.update(customer);
    }

    private void validate(Customer customer) throws ValidationException {
        if (ValidationUtils.isBlank(customer.getName())) {
            throw new ValidationException("Customer name is required.");
        }

        customer.setName(customer.getName().trim());
        customer.setPhone(ValidationUtils.emptyToNull(customer.getPhone()));
        customer.setEmail(ValidationUtils.emptyToNull(customer.getEmail()));
        customer.setAddress(ValidationUtils.emptyToNull(customer.getAddress()));

        if (customer.getPhone() != null && !ValidationUtils.isValidPhone(customer.getPhone())) {
            throw new ValidationException("Please enter a valid phone number (7 to 15 digits).");
        }
        if (customer.getEmail() != null && !ValidationUtils.isValidEmail(customer.getEmail())) {
            throw new ValidationException("Please enter a valid email address.");
        }
    }
}
