package com.alfanos.elbeqala.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import com.alfanos.elbeqala.model.Inventory;
import com.alfanos.elbeqala.model.Sale;

import java.util.List;
@Dao
public interface SaleDao {



    @Query("SELECT * FROM sale_table")
    List<Sale> getAllSaleSync();


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertSale(Sale sale);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertSaleAll(List<Sale> list);

    @Update
    void updateSale(Sale sale);

    @Delete
    void deleteSale(Sale sale);

    @Query("DELETE FROM sale_table")
    void deleteAllSale();
}