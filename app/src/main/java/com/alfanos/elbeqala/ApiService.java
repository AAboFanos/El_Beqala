package com.alfanos.elbeqala;

import com.alfanos.elbeqala.model.Inventory;
import com.alfanos.elbeqala.model.Sale;

import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface ApiService {

        @GET("api/inventory")
        Call<List<Inventory>> getInventory();

        @GET("api/inventory/{id}")
        Call<Inventory> getInventoryItem(@Path("id") int id);

        @POST("api/inventory")
        Call<Void> addInventory(@Body Inventory item);

        @PUT("api/inventory/{id}")
        Call<Void> EditInventoryItem(@Path("id") int id, @Body Inventory inventory);

        @DELETE("api/inventory/{id}")
        Call<Void> DeleteInventoryItem(@Path("id") int id);

        // Sales
        @GET("api/sales")
        Call<List<Sale>> getSales();

        @GET("api/sales/{id}")
        Call<Sale> getSaleItem(@Path("id") int id);

        @POST("api/sales")
        Call<Void> addSaleItem(@Body Sale sale);

        @PUT("api/sales/{id}")
        Call<Sale> EditSaleItem(@Path("id") int id, @Body Sale sale);

        @DELETE("api/sales/{id}")
        Call<Void> DeleteSaleItem(@Path("id") int id);

}