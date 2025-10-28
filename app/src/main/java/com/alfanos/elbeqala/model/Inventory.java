package com.alfanos.elbeqala.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;
@Entity(tableName = "inventory_table")
public class Inventory {
        /*
        public int productID;
        public String productName;
        public String productCategory;
        public int productQuantity;
        public double unitPrice;
        public double salePrice;
        public String lastUpdated;
        public Inventory() {}

        public Inventory(int productID, String productName, String productCategory,
                         int productQuantity, double unitPrice, double salePrice, String lastUpdated) {
                this.productID = productID;
                this.productName = productName;
                this.productCategory = productCategory;
                this.productQuantity = productQuantity;
                this.unitPrice = unitPrice;
                this.salePrice = salePrice;
                this.lastUpdated = lastUpdated;
        }
        */
                @PrimaryKey(autoGenerate = true)
                public int productID;

                @ColumnInfo(name = "productName")
                public String productName;

                @ColumnInfo(name = "productCategory")
                public String productCategory;

                @ColumnInfo(name = "unitPrice")
                public double unitPrice;

                @ColumnInfo(name = "salePrice")
                public double salePrice;

                @ColumnInfo(name = "productQuantity")
                public int productQuantity;

                @ColumnInfo(name = "lastUpdated")
                public String lastUpdated;



}