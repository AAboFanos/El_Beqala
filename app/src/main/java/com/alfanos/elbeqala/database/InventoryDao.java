package com.alfanos.elbeqala.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import com.alfanos.elbeqala.model.Inventory;

import java.util.List;

@Dao
public interface InventoryDao {


    @Query("SELECT * FROM inventory_table")
    List<Inventory> getAllInventorySync();


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertInventory(Inventory inventory);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertInventoryAll(List<Inventory> list);

    @Update
    void updateInventory(Inventory inventory);

    @Delete
    void deleteInventory(Inventory inventory);

    @Query("DELETE FROM inventory_table")
    void deleteAllInventory();
}