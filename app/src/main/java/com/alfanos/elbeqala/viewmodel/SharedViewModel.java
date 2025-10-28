package com.alfanos.elbeqala.viewmodel;

import android.app.Application;
import android.util.Log;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.alfanos.elbeqala.ApiService;
import com.alfanos.elbeqala.RetrofitClient;
import com.alfanos.elbeqala.model.Inventory;
import com.alfanos.elbeqala.model.Sale;
import com.alfanos.elbeqala.repository.InventoryRepository;
import com.alfanos.elbeqala.repository.SaleRepository;


import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SharedViewModel extends AndroidViewModel {
    private final MutableLiveData<List<Inventory>> inventoryList = new MutableLiveData<>();
    private final MutableLiveData<List<Sale>> salesList = new MutableLiveData<>();

    private final MutableLiveData<Double> totalPrices = new MutableLiveData<>();
    private final MutableLiveData<Double> returned = new MutableLiveData<>();
    private final MutableLiveData<Double> profit = new MutableLiveData<>();

    private final ApiService apiService = RetrofitClient.getRetrofitInstance().create(ApiService.class);

    private ExecutorService executor = Executors.newSingleThreadExecutor();

    private InventoryRepository Inventoryrepository;
    private SaleRepository Salerepository;

    public SharedViewModel(Application app) {
        super(app);
        Inventoryrepository = new InventoryRepository(app);
        Salerepository = new SaleRepository(app);

        totalPrices.postValue(0.0);
        returned.postValue(0.0);
        profit.postValue(0.0);

        fetchInventory();
        fetchSales();

    }

    public ApiService getApi() {
        return apiService;
    }

    public LiveData<List<Inventory>> getInventoryList() {
        return inventoryList;
    }

    public LiveData<List<Sale>> getSalesList() {
        return salesList;
    }


    public Inventory getInventoryID(int id){
        List<Inventory> temp = getInventoryList().getValue();
        assert temp != null;
        for (Inventory inventory : temp) {
            if(inventory.productID == id) {
                return inventory;
            }
        }
        return null ;
    }

    public LiveData<Double> getTotalPrices() { return totalPrices; }
    public LiveData<Double> getReturned() { return returned; }
    public LiveData<Double> getProfit() { return profit; }

    public void fetchInventory() {
        apiService.getInventory().enqueue(new Callback<List<Inventory>>() {
            @Override
            public void onResponse(Call<List<Inventory>> call, Response<List<Inventory>> response) {
                if(response.isSuccessful() && response.body() != null){
                    inventoryList.postValue(response.body());

                    double total = 0.0;
                    for (Inventory inv : response.body()) {
                        total += inv.unitPrice * inv.productQuantity;
                    }

                    totalPrices.postValue(total);

                    executor.execute(() -> {
                        Inventoryrepository.deleteAll();
                        Inventoryrepository.insertAll(response.body());
                    });

                }
            }

            @Override
            public void onFailure(Call<List<Inventory>> call, Throwable t) {
                try {
                    executor.execute(() -> {
                        List<Inventory> localList = Inventoryrepository.getAllInventory();
                        inventoryList.postValue(localList);
                        double total = 0.0;
                        for (Inventory inv : localList) {
                            total += inv.unitPrice * inv.productQuantity;
                        }
                        totalPrices.postValue(total);
                    });
                } catch (Exception exception) {

                }
            }
        });
    }

    public void fetchSales() {
        apiService.getSales().enqueue(new Callback<List<Sale>>() {
            @Override
            public void onResponse(Call<List<Sale>> call, Response<List<Sale>> response) {
                if(response.isSuccessful() && response.body() != null){
                    salesList.postValue(response.body());

                    executor.execute(() -> {
                        Salerepository.deleteAll();
                        Salerepository.insertAll(response.body());
                    });

                    double totalReturned = 0.0;
                    double totalprofit = 0.0;
                    for (Sale sale : response.body()) {
                        totalReturned += sale.salePrice * sale.quantitySold;
                        totalprofit += (sale.salePrice - sale.unitPrice) * sale.quantitySold;
                    }
                    returned.postValue(totalReturned);
                    profit.postValue(totalprofit);
                }
            }

            @Override
            public void onFailure(Call<List<Sale>> call, Throwable t) {
                try {
                    executor.execute(() -> {
                        List<Sale> localList = Salerepository.getAllSale();
                        salesList.postValue(localList);

                        double totalReturned = 0.0;
                        double totalprofit = 0.0;
                        for (Sale sale : localList) {
                            totalReturned += sale.salePrice * sale.quantitySold;
                            totalprofit += (sale.salePrice - sale.unitPrice) * sale.quantitySold;
                        }
                        returned.postValue(totalReturned);
                        profit.postValue(totalprofit);

                    });

                } catch (Exception exception) {

                }
            }
        });
    }

}
