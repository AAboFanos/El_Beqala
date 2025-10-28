package com.alfanos.elbeqala.ui;

import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import com.alfanos.elbeqala.MainActivity;
import com.alfanos.elbeqala.R;
import com.alfanos.elbeqala.model.Inventory;
import com.alfanos.elbeqala.model.Sale;
import com.alfanos.elbeqala.viewmodel.SharedViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FreeSaleFragment extends Fragment {

    private SharedViewModel sharedModel = MainActivity.viewModel;
    private Spinner spinnerItems;
    private EditText etQuantity;
    private Button buttonSell,buttonAdd;
    private ListView listView;
    private Inventory currentInventory = null;
    private ArrayAdapter<String> spinnerAdapter;
    private ArrayAdapter<Sale> adapter;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_free_sale, container, false);

        spinnerItems = view.findViewById(R.id.spinnerItems);
        etQuantity = view.findViewById(R.id.et2);
        buttonAdd = view.findViewById(R.id.buttonAdd);
        buttonSell = view.findViewById(R.id.buttonSell);
        listView = view.findViewById(R.id.listView);

        adapter = new ArrayAdapter<Sale>(requireContext(), android.R.layout.simple_list_item_2, android.R.id.text1, new ArrayList<>()) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                Sale item = getItem(position);
                Inventory inventory = sharedModel.getInventoryID(item.productID);

                if (item != null) {
                    ((TextView) view.findViewById(android.R.id.text1)).setText("🛒 " + inventory.productName);
                    ((TextView) view.findViewById(android.R.id.text2)).setText(" ج.م " + item.totalPrice + " | " + item.quantitySold);
                }

                return view;
            }
        };
        listView.setAdapter(adapter);

        buttonAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (currentInventory == null) {
                    Snackbar.make(requireContext(),requireView(),"اختار منتج الاول",750).show();
                    return;
                }
                try {
                    int quantity = Integer.parseInt(etQuantity.getText().toString());
                    if (quantity > 0) {

                        Sale sale = new Sale();
                        sale.productID = currentInventory.productID;
                        sale.quantitySold = quantity;
                        sale.salePrice = currentInventory.salePrice;
                        sale.unitPrice = currentInventory.unitPrice;
                        sale.totalPrice = (quantity * currentInventory.salePrice);
                        adapter.add(sale);
                        adapter.notifyDataSetChanged();
                        double T = 0;
                        for (int i = 0; i < adapter.getCount(); i++) {
                            T += adapter.getItem(i).totalPrice;
                        }
                        buttonSell.setText("تأكيد بيع بـ " + T + " ج.م");
                    }
                } catch (Exception exception) {

                }
            }
        });


        spinnerAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, new ArrayList<>());
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerItems.setAdapter(spinnerAdapter);

        etQuantity.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (currentInventory != null && etQuantity.getText().length() > 0) {
                    try {
                        int qty = Integer.parseInt(etQuantity.getText().toString());
                        double total = qty * currentInventory.salePrice;
                        buttonAdd.setText("بيع بـ " + String.format("%.2f", total) + " ج.م");
                    } catch (NumberFormatException ignored) {

                    }
                }
            }
        });
        buttonSell.setOnClickListener(v -> addSale());
        return view;
    }

    private void addSale() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("متاكد؟")
                .setNegativeButton("لا",null)
                .setPositiveButton("بيع", new DialogInterface.OnClickListener() {

                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {

                        ProgressDialog progressDialog = new ProgressDialog(requireContext());
                        progressDialog.setTitle("جاري تسجيل المعاملات");
                        progressDialog.setProgress(50);
                        progressDialog.create();
                        progressDialog.show();

                        int count = adapter.getCount();
                        for (int temp = 0;temp < count; temp++) {
                            Sale sale = adapter.getItem(temp);
                            int finalTemp = temp;
                            sharedModel.getApi().addSaleItem(sale).enqueue(new Callback<Void>() {

                                @Override
                                public void onResponse(Call<Void> call, Response<Void> response) {
                                    if (response.isSuccessful()) {
                                        adapter.remove(sale);
                                        if(finalTemp < count) {
                                            progressDialog.cancel();

                                        }
                                    }
                                }

                                @Override
                                public void onFailure(Call<Void> call, Throwable t) {

                                }
                            });
                        }

                    }
                }).create().show();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        spinnerItems.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                sharedModel.getInventoryList().observe(getViewLifecycleOwner(), items -> {
                    if(!items.isEmpty() && items != null) {
                        currentInventory = items.get(position);
                        etQuantity.setText("1");
                        buttonAdd.setText("بيع بـ " + currentInventory.salePrice + " ج.م");
                    }
                });
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        sharedModel.getInventoryList().observe(getViewLifecycleOwner(), items -> {
            if(items != null && !items.isEmpty()) {

                List<String> itemNames = new ArrayList<>();
                for (Inventory inv : items) {
                    itemNames.add(inv.productName + " (" + inv.salePrice + " ج.م)");
                }
                spinnerAdapter.clear();
                spinnerAdapter.addAll(itemNames);
                spinnerAdapter.notifyDataSetChanged();
            }
        });

        listView.setOnItemClickListener((adapterView, v, position, id) -> {
            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle("عايز تلغيه؟").setMessage("هيتم حذفه من البيعه").setPositiveButton("نعم", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            Sale sale = adapter.getItem(position);
                            adapter.remove(sale);
                            adapter.notifyDataSetChanged();
                        }
                    }).setNegativeButton("لا",null).create().show();
            double T = 0;
            for (int i =0;i<adapter.getCount();i++) {
                T += adapter.getItem(i).totalPrice;
            }
            buttonSell.setText("تأكيد بيع بـ " + T + " ج.م");


        });

    }

}