package com.budgetwise.database;

import com.budgetwise.model.Expense;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ExpenseRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void insertAndRetrieveExpenseVerifiesFields() {
        Path testDb = tempDir.resolve("test-budgetwise.db");
        System.setProperty("budgetwise.db.path", testDb.toString());
        DatabaseManager.initializeDatabase();

        LocalDate date = LocalDate.of(2026, 10, 23);
        BigDecimal amount = new BigDecimal("19.50");
        Expense expense = new Expense(0, amount, "Food", date, "Lunch near campus");

        ExpenseRepository.insertExpense(expense);

        List<Expense> expenses = ExpenseRepository.getAllExpenses();
        assertFalse(expenses.isEmpty());

        Expense saved = expenses.get(expenses.size() - 1);
        assertEquals(0, amount.compareTo(saved.getAmount()));
        assertEquals("Food", saved.getCategory());
        assertEquals(date, saved.getDate());
        assertEquals("Lunch near campus", saved.getDescription());
    }

    @Test
    void deleteExpenseRemovesStoredRecord() {
        Path testDb = tempDir.resolve("delete-test-budgetwise.db");
        System.setProperty("budgetwise.db.path", testDb.toString());
        DatabaseManager.initializeDatabase();

        Expense expense = new Expense(0, new BigDecimal("12.00"), "Transport", LocalDate.of(2026, 12, 1), "Tram ticket");
        ExpenseRepository.insertExpense(expense);

        List<Expense> inserted = ExpenseRepository.getAllExpenses();
        assertFalse(inserted.isEmpty());
        long targetId = inserted.get(inserted.size() - 1).getId();

        assertTrue(ExpenseRepository.deleteExpense(targetId));

        List<Expense> remaining = ExpenseRepository.getAllExpenses();
        assertTrue(remaining.stream().noneMatch(e -> e.getId() == targetId));
    }
}