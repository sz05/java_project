package com.billing.service;

import com.billing.database.DBConnection;
import com.billing.database.DatabaseInitializer;
import com.billing.model.Customer;
import com.billing.util.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CustomerServiceTest {

    @TempDir
    Path tempDir;

    private final CustomerService customerService = new CustomerService();

    @BeforeEach
    void setUp() throws Exception {
        DBConnection.setDatabaseUrl("jdbc:sqlite:" + tempDir.resolve("test.db"));
        DatabaseInitializer.initialize();
    }

    @Test
    void blankNameIsRejected() {
        Customer customer = new Customer();
        customer.setName("");
        assertThrows(ValidationException.class, () -> customerService.addCustomer(customer));
    }

    @Test
    void invalidEmailIsRejected() {
        Customer customer = new Customer();
        customer.setName("Ravi");
        customer.setEmail("ravi-at-mail");
        assertThrows(ValidationException.class, () -> customerService.addCustomer(customer));
    }

    @Test
    void searchWorksByNameAndPhone() throws Exception {
        Customer customer = new Customer();
        customer.setName("Ravi Kumar");
        customer.setPhone("9876543210");
        customerService.addCustomer(customer);

        assertEquals(1, customerService.searchCustomers("ravi").size());
        assertEquals(1, customerService.searchCustomers("98765").size());
        assertEquals(0, customerService.searchCustomers("Suresh").size());
    }

    @Test
    void customerCanBeEdited() throws Exception {
        Customer customer = new Customer();
        customer.setName("Ravi");
        customerService.addCustomer(customer);

        Customer saved = customerService.searchCustomers("Ravi").get(0);
        saved.setName("Ravi Sharma");
        saved.setPhone("9000000001");
        customerService.updateCustomer(saved);

        Customer updated = customerService.searchCustomers("Sharma").get(0);
        assertEquals("9000000001", updated.getPhone());
    }
}
