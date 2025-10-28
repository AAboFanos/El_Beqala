package com.alfanos.elbeqala.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;

import com.alfanos.elbeqala.database.InventoryDatabase;
import com.alfanos.elbeqala.database.*;
import com.alfanos.elbeqala.model.Inventory;
import com.alfanos.elbeqala.model.Sale;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SaleRepository {

    private SaleDao saleDao;
    private ExecutorService executorService = Executors.newSingleThreadExecutor();

    private List<Sale> allSale;

    public SaleRepository(Application application) {
        InventoryDatabase db = InventoryDatabase.getInstance(application);
        saleDao = db.saleDao();
        executorService.execute(() -> {
            allSale = saleDao.getAllSaleSync();
        }); ;
    }

    public List<Sale> getAllSale() {
        return allSale;
    }
    public void insertAll(List<Sale> list) {
        executorService.execute(() -> saleDao.insertSaleAll(list));
    }
    public void insert(Sale sale) {
        executorService.execute(() -> saleDao.insertSale(sale));
    }

    public void update(Sale sale) {
        executorService.execute(() -> saleDao.updateSale(sale));
    }

    public void delete(Sale sale) {
        executorService.execute(() -> saleDao.deleteSale(sale));
    }

    public void deleteAll() {
        executorService.execute(() -> saleDao.deleteAllSale());
    }

}