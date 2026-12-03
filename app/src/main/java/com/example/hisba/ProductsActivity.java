package com.example.hisba;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.hisba.adapters.ProductAdapter;
import com.example.hisba.database.AppDatabase;
import com.example.hisba.database.ProductEntity;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProductsActivity extends AppCompatActivity {

    private AppDatabase db;
    private ProductAdapter adapter;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private TextView tvTotalItemsCount, tvLowStockCount, tvEmptyProducts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_products);

        db = AppDatabase.getInstance(this);

        tvTotalItemsCount = findViewById(R.id.tvTotalItemsCount);
        tvLowStockCount = findViewById(R.id.tvLowStockCount);
        tvEmptyProducts = findViewById(R.id.tvEmptyProducts);

        RecyclerView rvProducts = findViewById(R.id.rvProducts);
        rvProducts.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProductAdapter();
        rvProducts.setAdapter(adapter);

        findViewById(R.id.btnBackProducts).setOnClickListener(v -> finish());
        findViewById(R.id.fabAddProduct).setOnClickListener(v -> showAddProductSheet());

        loadProducts();
    }

    private void showAddProductSheet() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = LayoutInflater.from(this).inflate(R.layout.bottom_sheet_add_product, null);
        dialog.setContentView(view);

        TextInputEditText etName = view.findViewById(R.id.etProductName);
        TextInputEditText etBuy = view.findViewById(R.id.etBuyPrice);
        TextInputEditText etSell = view.findViewById(R.id.etSellPrice);
        TextInputEditText etQty = view.findViewById(R.id.etStockQty);
        MaterialButton btnSave = view.findViewById(R.id.btnSaveProduct);

        btnSave.setOnClickListener(v -> {
            String name = etName.getText() != null ? etName.getText().toString().trim() : "";
            String buyStr = etBuy.getText() != null ? etBuy.getText().toString().trim() : "";
            String sellStr = etSell.getText() != null ? etSell.getText().toString().trim() : "";
            String qtyStr = etQty.getText() != null ? etQty.getText().toString().trim() : "";

            if (name.isEmpty() || buyStr.isEmpty() || sellStr.isEmpty() || qtyStr.isEmpty()) {
                Toast.makeText(this, "يرجى تعبئة جميع الحقول", Toast.LENGTH_SHORT).show();
                return;
            }

            double buyPrice = Double.parseDouble(buyStr);
            double sellPrice = Double.parseDouble(sellStr);
            int qty = Integer.parseInt(qtyStr);

            executor.execute(() -> {
                db.hisbaDao().insertProduct(new ProductEntity(name, buyPrice, sellPrice, qty));
                mainHandler.post(() -> {
                    dialog.dismiss();
                    loadProducts();
                    Toast.makeText(this, "تمت إضافة الصنف للمخزون ✓", Toast.LENGTH_SHORT).show();
                });
            });
        });

        dialog.show();
    }

    private void loadProducts() {
        executor.execute(() -> {
            List<ProductEntity> list = db.hisbaDao().getAllProducts();
            int lowStock = db.hisbaDao().getLowStockCount();

            mainHandler.post(() -> {
                adapter.setProducts(list);
                tvTotalItemsCount.setText(list.size() + " صنف");
                tvLowStockCount.setText(String.valueOf(lowStock));
                tvEmptyProducts.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
            });
        });
    }
}