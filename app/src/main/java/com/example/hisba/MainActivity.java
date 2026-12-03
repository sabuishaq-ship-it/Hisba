package com.example.hisba;

import android.content.Intent;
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

import com.example.hisba.adapters.TransactionAdapter;
import com.example.hisba.database.AppDatabase;
import com.example.hisba.database.ContactEntity;
import com.example.hisba.database.TransactionEntity;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private AppDatabase db;
    private TransactionAdapter adapter;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private TextView tvCashBalance, tvNetProfit, tvTotalDebts, tvSmartInsight, tvEmptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = AppDatabase.getInstance(this);

        initViews();
        setupRecyclerView();
        setupClickListeners();
        loadDashboardData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDashboardData();
    }

    private void initViews() {
        tvCashBalance = findViewById(R.id.tvCashBalance);
        tvNetProfit = findViewById(R.id.tvNetProfit);
        tvTotalDebts = findViewById(R.id.tvTotalDebts);
        tvSmartInsight = findViewById(R.id.tvSmartInsight);
        tvEmptyState = findViewById(R.id.tvEmptyState);
    }

    private void setupRecyclerView() {
        RecyclerView rvTransactions = findViewById(R.id.rvTransactions);
        rvTransactions.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TransactionAdapter();
        rvTransactions.setAdapter(adapter);
    }

    private void setupClickListeners() {
        MaterialCardView cardQuickSale = findViewById(R.id.cardQuickSale);
        MaterialCardView cardQuickExpense = findViewById(R.id.cardQuickExpense);
        MaterialCardView cardQuickPayment = findViewById(R.id.cardQuickPayment);
        ExtendedFloatingActionButton fabAdd = findViewById(R.id.fabAddTransaction);

        cardQuickSale.setOnClickListener(v -> showAddTransactionSheet(R.id.btnTypeSale));
        cardQuickExpense.setOnClickListener(v -> showAddTransactionSheet(R.id.btnTypeExpense));
        cardQuickPayment.setOnClickListener(v -> showAddTransactionSheet(R.id.btnTypePayment));
        fabAdd.setOnClickListener(v -> showAddTransactionSheet(R.id.btnTypeSale));

        findViewById(R.id.btnProducts).setOnClickListener(v ->
                startActivity(new Intent(this, ProductsActivity.class)));

        findViewById(R.id.btnContacts).setOnClickListener(v ->
                startActivity(new Intent(this, ContactsActivity.class)));
    }

    private void showAddTransactionSheet(int defaultButtonId) {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = LayoutInflater.from(this).inflate(R.layout.bottom_sheet_add_transaction, null);
        dialog.setContentView(view);

        MaterialButtonToggleGroup toggleGroup = view.findViewById(R.id.toggleTransactionType);
        TextInputEditText etAmount = view.findViewById(R.id.etAmount);
        TextInputEditText etProfit = view.findViewById(R.id.etProfit);
        TextInputEditText etCustomerName = view.findViewById(R.id.etCustomerName);
        TextInputEditText etNote = view.findViewById(R.id.etNote);

        TextInputLayout layoutProfit = view.findViewById(R.id.layoutProfit);
        TextInputLayout layoutCustomerName = view.findViewById(R.id.layoutCustomerName);
        MaterialButton btnSave = view.findViewById(R.id.btnSaveTransaction);

        Runnable updateFieldsVisibility = () -> {
            int checkedId = toggleGroup.getCheckedButtonId();
            if (checkedId == R.id.btnTypeSale) {
                layoutProfit.setVisibility(View.VISIBLE);
                layoutCustomerName.setVisibility(View.GONE);
            } else if (checkedId == R.id.btnTypeDebtSale) {
                layoutProfit.setVisibility(View.VISIBLE);
                layoutCustomerName.setVisibility(View.VISIBLE);
            } else if (checkedId == R.id.btnTypeExpense) {
                layoutProfit.setVisibility(View.GONE);
                layoutCustomerName.setVisibility(View.GONE);
            } else if (checkedId == R.id.btnTypePayment) {
                layoutProfit.setVisibility(View.GONE);
                layoutCustomerName.setVisibility(View.VISIBLE);
            }
        };

        toggleGroup.check(defaultButtonId);
        updateFieldsVisibility.run();
        toggleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) updateFieldsVisibility.run();
        });

        btnSave.setOnClickListener(v -> {
            String amountStr = etAmount.getText() != null ? etAmount.getText().toString().trim() : "";
            if (amountStr.isEmpty()) {
                etAmount.setError("أدخل المبلغ أولاً");
                return;
            }

            double amount = Double.parseDouble(amountStr);
            String profitStr = etProfit.getText() != null ? etProfit.getText().toString().trim() : "";
            double profit = profitStr.isEmpty() ? 0.0 : Double.parseDouble(profitStr);

            String customerName = etCustomerName.getText() != null ? etCustomerName.getText().toString().trim() : "";
            String note = etNote.getText() != null ? etNote.getText().toString().trim() : "";

            int checkedId = toggleGroup.getCheckedButtonId();
            String type = "SALE";
            if (checkedId == R.id.btnTypeDebtSale) type = "DEBT_SALE";
            else if (checkedId == R.id.btnTypeExpense) type = "EXPENSE";
            else if (checkedId == R.id.btnTypePayment) type = "PAYMENT";

            if ((type.equals("DEBT_SALE") || type.equals("PAYMENT")) && customerName.isEmpty()) {
                etCustomerName.setError("اكتب اسم الزبون");
                return;
            }

            if (note.isEmpty()) {
                if (type.equals("SALE")) note = "مبيعات نقدية";
                else if (type.equals("DEBT_SALE")) note = "بيع آجل (دين)";
                else if (type.equals("EXPENSE")) note = "مصروف عام";
                else note = "قبض دفعة دين";
            }

            final String finalType = type;
            final String finalNote = note;

            executor.execute(() -> {
                int contactId = 0;

                if (finalType.equals("DEBT_SALE") || finalType.equals("PAYMENT")) {
                    List<ContactEntity> contacts = db.hisbaDao().getAllContacts();
                    ContactEntity targetContact = null;
                    for (ContactEntity c : contacts) {
                        if (c.name.equalsIgnoreCase(customerName)) {
                            targetContact = c;
                            break;
                        }
                    }

                    double delta = finalType.equals("DEBT_SALE") ? amount : -amount;

                    if (targetContact == null) {
                        long newId = db.hisbaDao().insertContact(new ContactEntity(customerName, "", Math.max(0, delta)));
                        contactId = (int) newId;
                    } else {
                        targetContact.balance = Math.max(0, targetContact.balance + delta);
                        db.hisbaDao().updateContact(targetContact);
                        contactId = targetContact.id;
                    }
                }

                TransactionEntity tx = new TransactionEntity(
                        finalType,
                        amount,
                        profit,
                        finalNote,
                        contactId,
                        customerName,
                        null,
                        System.currentTimeMillis()
                );
                db.hisbaDao().insertTransaction(tx);

                mainHandler.post(() -> {
                    dialog.dismiss();
                    loadDashboardData();
                    Toast.makeText(MainActivity.this, "تم الحفظ وتحديث الحسابات ✓", Toast.LENGTH_SHORT).show();
                });
            });
        });

        dialog.show();
    }

    private void loadDashboardData() {
        executor.execute(() -> {
            double cash = db.hisbaDao().getCashBalance();
            double profit = db.hisbaDao().getNetProfit();
            double debts = db.hisbaDao().getTotalDebtsOwedToUs();
            List<TransactionEntity> list = db.hisbaDao().getAllTransactions();

            mainHandler.post(() -> {
                tvCashBalance.setText(String.format(Locale.US, "%.2f ₪", cash));
                tvNetProfit.setText(String.format(Locale.US, "%.2f ₪", profit));
                tvTotalDebts.setText(String.format(Locale.US, "%.2f ₪", debts));

                adapter.setTransactions(list);
                tvEmptyState.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);

                if (list.isEmpty()) {
                    tvSmartInsight.setText("💡 ابدأ بتسجيل أول عملية بيع أو مصروف وسيقوم النظام بحساب أرباحك تلقائياً.");
                } else if (profit > 0) {
                    tvSmartInsight.setText(String.format(Locale.US, "📈 وضعك ممتاز! صافي أرباحك المحققة %.2f ₪ مع %.2f ₪ ديون قيد التحصيل.", profit, debts));
                } else {
                    tvSmartInsight.setText("⚠️ تنبيه: مصاريفك الحالية تفوق الأرباح المسجلة، راقب المصروفات.");
                }
            });
        });
    }
}