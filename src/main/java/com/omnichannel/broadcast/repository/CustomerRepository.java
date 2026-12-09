
package com.omnichannel.broadcast.repository;

import com.omnichannel.broadcast.entity.Customer;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class CustomerRepository {

    @PersistenceContext(unitName = "broadcastPU")
    private EntityManager entityManager;

    public Customer save(Customer customer) {
        entityManager.persist(customer);
        return customer;
    }

    public Optional<Customer> findById(UUID id) {
        return Optional.ofNullable(
            entityManager.find(Customer.class, id)
        );
    }

    public List<Customer> findAll() {
        return entityManager.createQuery(
            "SELECT c FROM Customer c ORDER BY c.createdAt DESC",
            Customer.class
        ).getResultList();
    }

    public List<Customer> findActiveCustomers() {
        return entityManager.createQuery(
            "SELECT c FROM Customer c WHERE c.status = :status",
            Customer.class
        )
        .setParameter("status", "ACTIVE")
        .getResultList();
    }

    public long count() {
        return entityManager.createQuery(
            "SELECT COUNT(c) FROM Customer c",
            Long.class
        ).getSingleResult();
    }

    public void delete(UUID id) {
        findById(id).ifPresent(entityManager::remove);
    }


    public Optional<Customer> findByPhoneNumber(String phoneNumber) {
        return entityManager.createQuery(
                "SELECT c FROM Customer c WHERE c.phoneNumber = :phoneNumber",
                Customer.class
            )
            .setParameter("phoneNumber", phoneNumber)
            .getResultStream()
            .findFirst();
    }

}

