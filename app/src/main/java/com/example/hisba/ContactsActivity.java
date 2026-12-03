package com.example.hisba;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.hisba.adapters.ContactAdapter;
import com.example.hisba.database.AppDatabase;
import com.example.hisba.database.ContactEntity;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ContactsActivity extends AppCompatActivity {

    private AppDatabase db;
    private ContactAdapter adapter;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private TextView tvEmptyContacts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contacts);

        db = AppDatabase.getInstance(this);
        tvEmptyContacts = findViewById(R.id.tvEmptyContacts);

        RecyclerView rv = findViewById(R.id.rvContacts);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ContactAdapter();
        rv.setAdapter(adapter);

        findViewById(R.id.btnBackContacts).setOnClickListener(v -> finish());

        loadContacts();
    }

    private void loadContacts() {
        executor.execute(() -> {
            List<ContactEntity> list = db.hisbaDao().getAllContacts();
            mainHandler.post(() -> {
                adapter.setContacts(list);
                tvEmptyContacts.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
            });
        });
    }
}