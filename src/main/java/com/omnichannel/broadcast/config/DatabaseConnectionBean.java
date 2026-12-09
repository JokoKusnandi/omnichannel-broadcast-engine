
package com.omnichannel.broadcast.config;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;

import jakarta.annotation.Resource;

import javax.sql.DataSource;
import java.sql.Connection;

@Named
@RequestScoped
public class DatabaseConnectionBean {

    @Resource(lookup = "java:/jdbc/broadcastDS")
    private DataSource dataSource;

    private String message;

    public void testConnection() {

        try (Connection connection = dataSource.getConnection()) {
            if (connection.isValid(5)) {
                message = "SUCCESS: Connected to PostgreSQL!";
            } else {
                message = "FAILED: Database connection invalid.";
            }

        } catch (Exception e) {

            message = "ERROR: " + e.getMessage();

            e.printStackTrace();
        }
    }

    public String getMessage() {
        return message;
    }
}
