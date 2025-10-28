package com.alfanos.elbeqala.ui;

import static android.view.View.GONE;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.alfanos.elbeqala.ApiService;
import com.alfanos.elbeqala.MainActivity;
import com.alfanos.elbeqala.R;
import com.alfanos.elbeqala.model.Inventory;
import com.alfanos.elbeqala.model.Sale;
import com.alfanos.elbeqala.viewmodel.SharedViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class InventoryFragment extends Fragment {
    private SharedViewModel sharedModel = MainActivity.viewModel;

    private ListView listView;
    private ArrayAdapter<Inventory> adapter;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_inventory, container, false);

        listView = view.findViewById(R.id.listView);

        setupListAdapter(container);
        setupFab(view, inflater, container);

        return view;
    }

    private void setupListAdapter(ViewGroup container) {
        adapter = new ArrayAdapter<Inventory>(requireContext(), R.layout.list_item, R.id.item_id, new ArrayList<>()) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                Inventory item = getItem(position);

                if (item != null) {
                    ((TextView) view.findViewById(R.id.item_id)).setText("ID: " + item.productID);
                    ((TextView) view.findViewById(R.id.item_name)).setText("🛒 " + item.productName);
                    ((TextView) view.findViewById(R.id.item_category)).setText(item.productCategory);
                    ((TextView) view.findViewById(R.id.item_unitPrice)).setText("جملة: " + item.unitPrice);
                    ((TextView) view.findViewById(R.id.item_quantity)).setText("كمية: " + item.productQuantity);
                }

                return view;
            }
        };

        listView.setAdapter(adapter);
        listView.setOnItemClickListener((adapterView, v, position, id) -> showItemDialog(adapter.getItem(position),container));
    }

    private void showItemDialog(Inventory item,ViewGroup container) {
        if (item == null) return;

        View dialogView = getLayoutInflater().inflate(R.layout.adddialog,container,false);
        EditText etName = dialogView.findViewById(R.id.e2);

        etName.setText(item.productName);
        etName.setHint("الاسم الجديد");

        EditText etCategory = dialogView.findViewById(R.id.e3);
        etCategory.setVisibility(GONE);
        EditText etUnitPrice = dialogView.findViewById(R.id.e4);
        etUnitPrice.setVisibility(GONE);
        EditText etSalePrice = dialogView.findViewById(R.id.e5);
        EditText etQuantity = dialogView.findViewById(R.id.e6);

        etSalePrice.setHint("س.البيع " + item.salePrice);
        etQuantity.setHint("اشتريت كام");

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("المنتج #" + item.productID)
                .setView(dialogView)
                .setPositiveButton("حفظ", (dialog,witch) -> {
                    Inventory inventory = new Inventory();
                    inventory.productName = etName.getText().toString().trim();
                    inventory.productCategory = item.productCategory;
                    inventory.salePrice = !etSalePrice.getText().toString().isEmpty() ? Double.parseDouble(etSalePrice.getText().toString().trim()) : item.salePrice + (item.salePrice / 4);
                    inventory.unitPrice = item.unitPrice;
                    inventory.productQuantity =  item.productQuantity + (!etQuantity.getText().toString().isEmpty() ? Integer.parseInt(etQuantity.getText().toString()) : 0);

                    sharedModel.getApi().EditInventoryItem(item.productID,inventory).enqueue(new Callback<Void>() {
                        @Override
                        public void onResponse(Call<Void> call, Response<Void> response) {
                            if (response.isSuccessful()) {
                                Snackbar.make(requireContext(), requireView(), " تم تعديل " + item.productName, 750).show();
                                sharedModel.fetchInventory();
                            }
                        }

                        @Override
                        public void onFailure(Call<Void> call, Throwable t) {

                        }
                    });
                })
                .setNegativeButton("حذف", (dialog, which) -> {
                    new MaterialAlertDialogBuilder(requireContext())
                            .setTitle("تأكيد الحذف")
                            .setMessage("هل أنت متأكد من حذف " + item.productName + "؟")
                            .setPositiveButton("نعم", (d, w) -> {

                                sharedModel.getApi().DeleteInventoryItem(item.productID).enqueue(new Callback<Void>() {
                                    @Override
                                    public void onResponse(Call<Void> call, Response<Void> response) {
                                        if (response.isSuccessful()) {
                                            Snackbar.make(requireContext(),requireView() ,"تم حذف " + item.productName, 750).show();
                                            sharedModel.fetchInventory();
                                        }


                                    }

                                    @Override
                                    public void onFailure(Call<Void> call, Throwable t) {

                                    }
                                });

                            })
                            .setNegativeButton("إلغاء", null)
                            .show();
                })
                .show();
    }

    private void setupFab(View rootView, LayoutInflater inflater, ViewGroup container) {
        FloatingActionButton fab = rootView.findViewById(R.id.fab);
        fab.setOnClickListener(v -> {
            View dialogView = inflater.inflate(R.layout.adddialog, container, false);

            EditText etName = dialogView.findViewById(R.id.e2);
            EditText etCategory = dialogView.findViewById(R.id.e3);
            EditText etUnitPrice = dialogView.findViewById(R.id.e4);
            EditText etSalePrice = dialogView.findViewById(R.id.e5);
            EditText etQuantity = dialogView.findViewById(R.id.e6);

            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle("إضافة منتج جديد")
                    .setView(dialogView)
                    .setPositiveButton("إضافة", (dialog, which) -> {
                        try {
                            Inventory inv = new Inventory();
                            inv.productName = etName.getText().toString().trim();
                            inv.productCategory = etCategory.getText().toString().trim();
                            inv.unitPrice = Double.parseDouble(etUnitPrice.getText().toString());
                            inv.salePrice = Double.parseDouble(etSalePrice.getText().toString());
                            inv.productQuantity = Integer.parseInt(etQuantity.getText().toString());

                            sharedModel.getApi().addInventory(inv).enqueue(new Callback<Void>() {

                                @Override
                                public void onResponse(Call<Void> call, Response<Void> response) {
                                    if (response.isSuccessful()) {
                                        Toast.makeText(requireContext(), "تمت الإضافة بنجاح!", Toast.LENGTH_SHORT).show();
                                        sharedModel.fetchInventory();
                                    } else {
                                        Toast.makeText(requireContext(), "فشل الإضافة (" + response.code() + ")", Toast.LENGTH_SHORT).show();
                                    }
                                }

                                @Override
                                public void onFailure(Call<Void> call, Throwable t) {
                                    Toast.makeText(requireContext(), "خطأ في الاتصال: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                                }
                            });

                        } catch (Exception ex) {
                            Toast.makeText(requireContext(), "خطأ في الإدخال: " + ex.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("إلغاء", null)
                    .show();
        });
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sharedModel.getInventoryList().observe(getViewLifecycleOwner(), items -> {
            if(items != null && !items.isEmpty()) {
                adapter.clear();
                adapter.addAll(items);
                adapter.notifyDataSetChanged();
            }
        });
    }


}