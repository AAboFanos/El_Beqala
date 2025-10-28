package com.alfanos.elbeqala.model;




import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;
@Entity(tableName = "sale_table")
public class Sale {

    @PrimaryKey(autoGenerate = true)
    public int saleID;

    @ColumnInfo(name = "productID")
    public int productID;
    @ColumnInfo(name = "quantitySold")
    public int quantitySold;
    @ColumnInfo(name = "unitPrice")
    public double unitPrice;
    @ColumnInfo(name = "salePrice")
    public double salePrice;
    @ColumnInfo(name = "totalPrice")
    public double totalPrice;
    @ColumnInfo(name = "saleDate")
    public String saleDate;

    public Sale() {}

}