package com.jyx.inventory.service;

import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

import java.sql.SQLException;

@Service
public interface ItemService {

    @Retryable
    void retryService();

    @Retryable(retryFor = SQLException.class)
    void retryServiceWithRecovery(String sql) throws SQLException;

    @Recover
    void recover(SQLException e, String sql);

    @Retryable(retryFor = SQLException.class, maxAttempts = 2, backoff = @Backoff(delay = 100))
    void retryServiceWithCustomization(String sql) throws SQLException;


    // with custom properties file
    @Service
    public interface MyService {

        @Retryable(retryFor = SQLException.class, maxAttemptsExpression = "${retry.maxAttempts}",
                backoff = @Backoff(delayExpression = "${retry.maxDelay}"))
        void retryServiceWithExternalConfiguration(String sql) throws SQLException;
    }

    //Using RetryTemplate
}
