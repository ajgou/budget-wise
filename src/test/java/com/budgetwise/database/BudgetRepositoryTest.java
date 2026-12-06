package com.budgetwise.database;

import com.budgetwise.model.Budget;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.*;

class BudgetRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void saveAndRetrieveMonthlyBudgetVerifiesFields() {
        Path testDb = tempDir.resolve("test-budgetwise.db");
        System.setProperty("budgetwise.db.path", testDb.toString());
        DatabaseManager.initializeDatabase();

        YearMonth month = YearMonth.of(2026, 12);
        BigDecimal limit = new BigDecimal("500.00");
        Budget budget = new Budget(month, limit);

        BudgetRepository.saveOrUpdateBudget(budget);

        Budget saved = BudgetRepository.getBudgetForMonth(month);
        assertNotNull(saved);
        assertEquals(month, saved.getMonth());
        assertEquals(0, limit.compareTo(saved.getMonthlyLimit()));
    }
}