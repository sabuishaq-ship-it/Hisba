package com.example.hisba.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "products")
public class ProductEntity {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String name;
    public double buyPrice;  // سعر التكلفة
    public double sellPrice; // سعر البيع
    public int stockQuantity;

    public ProductEntity(String name, double buyPrice, double sellPrice, int stockQuantity) {
        this.name = name;
        this.buyPrice = buyPrice;
        this.sellPrice = sellPrice;
        this.stockQuantity = stockQuantity;
    }
}