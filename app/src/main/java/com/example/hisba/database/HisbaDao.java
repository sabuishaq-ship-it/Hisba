package com.example.hisba.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface HisbaDao {

    // --- الحركات المالية ---
    @Insert
    void insertTransaction(TransactionEntity transaction);

    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    List<TransactionEntity> getAllTransactions();

    @Query("SELECT * FROM transactions WHERE contactId = :contactId ORDER BY timestamp DESC")
    List<TransactionEntity> getTransactionsByContact(int contactId);

    // حساب الكاش الفعلي في الصندوق = (المبيعات النقدية + دفعات الزبائن) - المصاريف
    @Query("SELECT COALESCE(SUM(CASE WHEN type IN ('SALE', 'PAYMENT') THEN amount WHEN type = 'EXPENSE' THEN -amount ELSE 0 END), 0) FROM transactions")
    double getCashBalance();

    // حساب إجمالي الأرباح الصافية = أرباح المبيعات - المصاريف
    @Query("SELECT COALESCE(SUM(CASE WHEN type IN ('SALE', 'DEBT_SALE') THEN profit WHEN type = 'EXPENSE' THEN -amount ELSE 0 END), 0) FROM transactions")
    double getNetProfit();

    // --- الزبائن والديون ---
    @Insert
    long insertContact(ContactEntity contact);

    @Update
    void updateContact(ContactEntity contact);

    @Query("SELECT * FROM contacts ORDER BY balance DESC")
    List<ContactEntity> getAllContacts();

    @Query("SELECT * FROM contacts WHERE id = :id LIMIT 1")
    ContactEntity getContactById(int id);

    @Query("SELECT COALESCE(SUM(balance), 0) FROM contacts WHERE balance > 0")
    double getTotalDebtsOwedToUs();

    // --- البضاعة والمخزون ---
    @Insert
    void insertProduct(ProductEntity product);

    @Update
    void updateProduct(ProductEntity product);

    @Query("SELECT * FROM products ORDER BY name ASC")
    List<ProductEntity> getAllProducts();

    @Query("SELECT COUNT(*) FROM products WHERE stockQuantity <= 5")
    int getLowStockCount();
}