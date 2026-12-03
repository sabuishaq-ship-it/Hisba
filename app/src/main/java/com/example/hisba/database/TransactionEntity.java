package com.example.hisba.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "transactions")
public class TransactionEntity {
    @PrimaryKey(autoGenerate = true)
    public int id;

    // نوع العملية: "SALE" (بيع نقدي), "DEBT_SALE" (بيع دين), "EXPENSE" (مصروف), "PAYMENT" (قبض دفعة من زبون)
    public String type;
    public double amount;
    public double profit; // صافي الربح المحسوب تلقائياً من البضاعة
    public String title;  // وصف مختصر (مثلاً: بيع 3 قطع كذا، أو فاتورة كهرباء)
    public int contactId; // رقم الزبون (0 إذا كانت حركة نقدية بدون زبون)
    public String contactName;
    public String imageUri; // صورة الفاتورة إن وجدت
    public long timestamp;

    public TransactionEntity(String type, double amount, double profit, String title, int contactId, String contactName, String imageUri, long timestamp) {
        this.type = type;
        this.amount = amount;
        this.profit = profit;
        this.title = title;
        this.contactId = contactId;
        this.contactName = contactName;
        this.imageUri = imageUri;
        this.timestamp = timestamp;
    }
}