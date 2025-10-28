package com.alfanos.elbeqala.database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.alfanos.elbeqala.model.Inventory;
import com.alfanos.elbeqala.model.Sale;

@Database(entities = {Inventory.class, Sale.class}, version = 2, exportSchema = false)
public abstract class InventoryDatabase extends RoomDatabase {

    private static InventoryDatabase instance;
    public abstract InventoryDao inventoryDao();
    public abstract SaleDao saleDao();

    public static synchronized InventoryDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                    context.getApplicationContext(),
                    InventoryDatabase.class,
                    "elbeqala_database"
            ).fallbackToDestructiveMigration().build();
        }
        return instance;
    }
}