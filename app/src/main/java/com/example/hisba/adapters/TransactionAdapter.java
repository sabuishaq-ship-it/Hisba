package com.example.hisba.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.hisba.R;
import com.example.hisba.database.TransactionEntity;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {

    private List<TransactionEntity> list = new ArrayList<>();
    private final SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a • dd/MM", Locale.getDefault());

    public void setTransactions(List<TransactionEntity> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TransactionEntity item = list.get(position);
        holder.tvTitle.setText(item.title);

        String timeStr = sdf.format(new Date(item.timestamp));

        switch (item.type) {
            case "SALE":
                holder.tvIcon.setText("↗");
                holder.tvAmount.setText("+" + item.amount + " ₪");
                holder.tvAmount.setTextColor(Color.parseColor("#10B981"));
                holder.tvSub.setText(timeStr + (item.profit > 0 ? " • ربح: +" + item.profit + " ₪" : ""));
                break;
            case "DEBT_SALE":
                holder.tvIcon.setText("⏳");
                holder.tvAmount.setText(item.amount + " ₪ (دين)");
                holder.tvAmount.setTextColor(Color.parseColor("#F59E0B"));
                holder.tvSub.setText("الزبون: " + item.contactName + " • " + timeStr);
                break;
            case "EXPENSE":
                holder.tvIcon.setText("↙");
                holder.tvAmount.setText("-" + item.amount + " ₪");
                holder.tvAmount.setTextColor(Color.parseColor("#EF4444"));
                holder.tvSub.setText("مصروف • " + timeStr);
                break;
            case "PAYMENT":
                holder.tvIcon.setText("🤝");
                holder.tvAmount.setText("+" + item.amount + " ₪");
                holder.tvAmount.setTextColor(Color.parseColor("#0F766E"));
                holder.tvSub.setText("دفعة من: " + item.contactName + " • " + timeStr);
                break;
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvIcon, tvTitle, tvSub, tvAmount;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvIcon = itemView.findViewById(R.id.tvTypeIcon);
            tvTitle = itemView.findViewById(R.id.tvTransactionTitle);
            tvSub = itemView.findViewById(R.id.tvTransactionSub);
            tvAmount = itemView.findViewById(R.id.tvTransactionAmount);
        }
    }
}