package com.alfanos.elbeqala.ui;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.alfanos.elbeqala.MainActivity;
import com.alfanos.elbeqala.R;
import com.alfanos.elbeqala.model.Inventory;
import com.alfanos.elbeqala.model.Sale;
import com.alfanos.elbeqala.viewmodel.*;

import java.util.ArrayList;
import java.util.List;


public class DashboardFragment extends Fragment {
    private SharedViewModel sharedModel = MainActivity.viewModel;
    private TextView totalInventoryPrices,totalReturnedMoney,cleanProfit;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_dashboard, container, false);
        totalInventoryPrices = view.findViewById(R.id.totalInventoryPrices);
        totalReturnedMoney = view.findViewById(R.id.totalReturnedMoney);
        cleanProfit = view.findViewById(R.id.cleanProfit);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        totalInventoryPrices.setText("اجمالي المخزون: " + 0.0 + " ج.م بكمية " + 0);
        totalReturnedMoney.setText("اجمالي المبيعات: " + 0.0 + " ج.م بكمية " + 0);
        cleanProfit.setText("الارباح: " + 0.0 + " ج.م");

        sharedModel.getTotalPrices().observe(getViewLifecycleOwner(), totalPrices -> {
            if(totalPrices != null) {
                sharedModel.getInventoryList().observe(getViewLifecycleOwner(), inventories -> {
                    int InventorySize = 0;
                    for (int i = 0; i < inventories.size(); i++) {
                        InventorySize += inventories.get(i).productQuantity;
                    }
                    totalInventoryPrices.setText("اجمالي المخزون: " + totalPrices + " ج.م بكمية " + InventorySize);
                });
            }
        });

        sharedModel.getReturned().observe(getViewLifecycleOwner(), ReturnedMoney -> {
            if (ReturnedMoney != null) {
                List<Sale> sales = new ArrayList<>();
                sharedModel.getSalesList().observe(getViewLifecycleOwner(),items -> {
                    if(items != null)
                        sales.addAll(items);
                });

                if(sales != null) {
                    int SalesSize = 0;
                    for (int i = 0; i < sales.size(); i++) {
                        SalesSize += sales.get(i).quantitySold;
                    }
                    totalReturnedMoney.setText("اجمالي المبيعات: " + ReturnedMoney + " ج.م بكمية " + SalesSize);
                }
            }
        });


        sharedModel.getProfit().observe(getViewLifecycleOwner(), Profit -> {
            if(Profit != null) {
                cleanProfit.setText("الارباح: " + Profit + " ج.م");
            }

        });



    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }
}