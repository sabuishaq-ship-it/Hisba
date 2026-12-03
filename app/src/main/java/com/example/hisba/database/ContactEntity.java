package com.example.hisba.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "contacts")
public class ContactEntity {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String name;
    public String phone;
    public double balance; // الرصيد: موجب يعني لنا فلوس عنده (مديون لنا)

    public ContactEntity(String name, String phone, double balance) {
        this.name = name;
        this.phone = phone;
        this.balance = balance;
    }
}