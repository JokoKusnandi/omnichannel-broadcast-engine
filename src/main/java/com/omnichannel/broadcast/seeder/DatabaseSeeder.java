
package com.omnichannel.broadcast.seeder;

import com.omnichannel.broadcast.entity.Customer;
import com.omnichannel.broadcast.repository.CustomerRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.logging.Logger;

@ApplicationScoped
public class DatabaseSeeder {

    private static final Logger LOGGER =
            Logger.getLogger(DatabaseSeeder.class.getName());

    @Inject
    private CustomerRepository customerRepository;

    /**
     * Inserts mock customers that do not already exist.
     *
     * This method can safely be called multiple times.
     *
     * @return number of customers inserted
     */
    @Transactional
    public int seedCustomers() {

        List<MockCustomer> mockCustomers = List.of(
            new MockCustomer("Andi Pratama", "+628000000001"),
            new MockCustomer("Budi Santoso", "+628000000002"),
            new MockCustomer("Citra Lestari", "+628000000003"),
            new MockCustomer("Dewi Anggraini", "+628000000004"),
            new MockCustomer("Eko Saputra", "+628000000005"),
            new MockCustomer("Fitri Handayani", "+628000000006"),
            new MockCustomer("Gilang Ramadhan", "+628000000007"),
            new MockCustomer("Hendra Wijaya", "+628000000008"),
            new MockCustomer("Indah Permata", "+628000000009"),
            new MockCustomer("Joko Setiawan", "+628000000010")
        );

        int insertedCount = 0;

        for (MockCustomer mock : mockCustomers) {

            // Skip customer if phone number already exists.
            if (customerRepository
                    .findByPhoneNumber(mock.phoneNumber())
                    .isPresent()) {
                LOGGER.info(
                    "Customer already exists: " + mock.phoneNumber()
                );
                continue;
            }

            Customer customer = new Customer();
            customer.setName(mock.name());
            customer.setPhoneNumber(mock.phoneNumber());
            customer.setStatus("ACTIVE");

            customerRepository.save(customer);

            insertedCount++;

            LOGGER.info(
                "Inserted customer: " + mock.name()
            );
        }

        LOGGER.info(
            "Customer seeding completed. Inserted: " + insertedCount
        );

        return insertedCount;
    }

    private record MockCustomer(
        String name,
        String phoneNumber
    ) {}
}
