package com.example.hisba.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.hisba.R;
import com.example.hisba.database.ProductEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

    private List<ProductEntity> products = new ArrayList<>();

    public void setProducts(List<ProductEntity> products) {
        this.products = products;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ProductEntity p = products.get(position);
        holder.tvName.setText(p.name);

        double unitProfit = p.sellPrice - p.buyPrice;
        holder.tvPrices.setText(String.format(Locale.US, "البيع: %.2f ₪ • ربح القطعة: %.2f ₪", p.sellPrice, unitProfit));

        holder.tvStock.setText("المتوفر: " + p.stockQuantity);
        if (p.stockQuantity <= 5) {
            holder.tvStock.setBackgroundColor(Color.parseColor("#FEF2F2"));
            holder.tvStock.setTextColor(Color.parseColor("#EF4444"));
        } else {
            holder.tvStock.setBackgroundColor(Color.parseColor("#ECFDF5"));
            holder.tvStock.setTextColor(Color.parseColor("#10B981"));
        }
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvPrices, tvStock;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvProductName);
            tvPrices = itemView.findViewById(R.id.tvProductPrices);
            tvStock = itemView.findViewById(R.id.tvProductStock);
        }
    }
}