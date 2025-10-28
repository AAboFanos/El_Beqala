package com.alfanos.elbeqala.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;

import com.alfanos.elbeqala.database.InventoryDatabase;
import com.alfanos.elbeqala.database.*;
import com.alfanos.elbeqala.model.Inventory;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class InventoryRepository {

    private InventoryDao inventoryDao;
    private ExecutorService executorService = Executors.newSingleThreadExecutor();

    private List<Inventory> allInventory;

    public InventoryRepository(Application application) {
        InventoryDatabase db = InventoryDatabase.getInstance(application);
        inventoryDao = db.inventoryDao();
        executorService.execute(() -> {
            allInventory = inventoryDao.getAllInventorySync();
        }); ;

    }

    public List<Inventory> getAllInventory() {
        return allInventory;
    }

    public void insertAll(List<Inventory> list) {
        executorService.execute(() -> inventoryDao.insertInventoryAll(list));
    }
    public void insert(Inventory inventory) {
        executorService.execute(() -> inventoryDao.insertInventory(inventory));
    }

    public void update(Inventory inventory) {
        executorService.execute(() -> inventoryDao.updateInventory(inventory));
    }

    public void delete(Inventory inventory) {
        executorService.execute(() -> inventoryDao.deleteInventory(inventory));
    }

    public void deleteAll() {
        executorService.execute(() -> inventoryDao.deleteAllInventory());
    }
}