package com.example.hisba.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.hisba.R;
import com.example.hisba.database.ContactEntity;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ContactAdapter extends RecyclerView.Adapter<ContactAdapter.ViewHolder> {

    private List<ContactEntity> contacts = new ArrayList<>();

    public void setContacts(List<ContactEntity> contacts) {
        this.contacts = contacts;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_contact, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ContactEntity c = contacts.get(position);
        holder.tvName.setText(c.name);
        holder.tvBalance.setText(String.format(Locale.US, "الرصيد المستحق: %.2f ₪", c.balance));

        holder.btnShare.setOnClickListener(v -> {
            Context ctx = v.getContext();
            String msg = String.format(Locale.US,
                    "مرحباً %s،\nنود تذكيركم برصيدكم المستحق لدينا في تطبيق حِسبة: %.2f ₪.\nشكراً لتعاملكم معنا.",
                    c.name, c.balance);
            Intent sendIntent = new Intent(Intent.ACTION_SEND);
            sendIntent.setType("text/plain");
            sendIntent.putExtra(Intent.EXTRA_TEXT, msg);
            ctx.startActivity(Intent.createChooser(sendIntent, "مشاركة كشف الحساب عبر"));
        });
    }

    @Override
    public int getItemCount() {
        return contacts.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvBalance;
        MaterialButton btnShare;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvContactName);
            tvBalance = itemView.findViewById(R.id.tvContactBalance);
            btnShare = itemView.findViewById(R.id.btnShareStatement);
        }
    }
}