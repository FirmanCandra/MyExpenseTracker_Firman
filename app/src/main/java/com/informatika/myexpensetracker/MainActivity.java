package com.informatika.myexpensetracker;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements ExpenseAdapter.OnExpenseClickListener {

    private TextView tvTotalExpense;
    private TextView tvTransactionCount;
    private RecyclerView rvExpenses;
    private FloatingActionButton fabAdd;
    private Spinner spFilterCategory;

    // Data asli & data yang sedang ditampilkan (setelah filter)
    private ArrayList<Expense> expenseList;
    private ArrayList<Expense> filteredList;

    private ExpenseAdapter adapter;
    private ExpenseStorage storage;

    private NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("in", "ID"));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvTotalExpense = findViewById(R.id.tvTotalExpense);
        tvTransactionCount = findViewById(R.id.tvTransactionCount);
        rvExpenses = findViewById(R.id.rvExpenses);
        fabAdd = findViewById(R.id.fabAdd);
        spFilterCategory = findViewById(R.id.spFilterCategory);

        storage = new ExpenseStorage(this);
        expenseList = storage.loadExpenses();
        filteredList = new ArrayList<>(expenseList);

        adapter = new ExpenseAdapter(filteredList, this);
        rvExpenses.setLayoutManager(new LinearLayoutManager(this));
        rvExpenses.setAdapter(adapter);

        setupFilterSpinner();
        updateSummary();

        fabAdd.setOnClickListener(v -> showAddEditDialog(null, -1));
    }

    private void setupFilterSpinner() {
        ArrayAdapter<CharSequence> filterAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.expense_categories_filter,
                android.R.layout.simple_spinner_item
        );
        filterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spFilterCategory.setAdapter(filterAdapter);

        spFilterCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selected = parent.getItemAtPosition(position).toString();
                applyFilter(selected);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                applyFilter("Semua Kategori");
            }
        });
    }

    // Terapkan filter berdasarkan kategori
    private void applyFilter(String category) {
        filteredList.clear();
        if (category.equals("Semua Kategori")) {
            filteredList.addAll(expenseList);
        } else {
            for (Expense e : expenseList) {
                if (e.getCategory().equals(category)) {
                    filteredList.add(e);
                }
            }
        }
        adapter.notifyDataSetChanged();
        updateSummary();
    }

    // Update total & jumlah transaksi (berdasarkan list yang sedang ditampilkan)
    private void updateSummary() {
        long total = 0;
        for (Expense e : filteredList) {
            total += e.getAmount();
        }
        tvTotalExpense.setText(currencyFormat.format(total));
        tvTransactionCount.setText("Jumlah transaksi: " + filteredList.size());
    }

    private void showAddEditDialog(Expense existingExpense, int positionInFilteredList) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_add_edit_expense, null);
        builder.setView(dialogView);

        EditText etName = dialogView.findViewById(R.id.etName);
        EditText etAmount = dialogView.findViewById(R.id.etAmount);
        Spinner spCategory = dialogView.findViewById(R.id.spCategory);
        TextView tvDatePicker = dialogView.findViewById(R.id.tvDatePicker);

        // Set spinner kategori
        ArrayAdapter<CharSequence> spinnerAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.expense_categories,
                android.R.layout.simple_spinner_item
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(spinnerAdapter);

        final Calendar calendar = Calendar.getInstance();

        String[] selectedDate = new String[1];
        selectedDate[0] = String.format(Locale.getDefault(), "%02d/%02d/%04d",
                calendar.get(Calendar.DAY_OF_MONTH),
                calendar.get(Calendar.MONTH) + 1,
                calendar.get(Calendar.YEAR));

        tvDatePicker.setText(selectedDate[0]);

        tvDatePicker.setOnClickListener(v -> {
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    MainActivity.this,
                    (DatePicker view, int year1, int month1, int dayOfMonth) -> {
                        selectedDate[0] = String.format(Locale.getDefault(), "%02d/%02d/%04d",
                                dayOfMonth, month1 + 1, year1);
                        tvDatePicker.setText(selectedDate[0]);
                    },
                    year, month, day
            );
            datePickerDialog.show();
        });

        if (existingExpense != null) {
            builder.setTitle("Edit Transaksi");
            etName.setText(existingExpense.getName());
            etAmount.setText(String.valueOf(existingExpense.getAmount()));
            tvDatePicker.setText(existingExpense.getDate());
            selectedDate[0] = existingExpense.getDate();

            String[] categories = getResources().getStringArray(R.array.expense_categories);
            for (int i = 0; i < categories.length; i++) {
                if (categories[i].equals(existingExpense.getCategory())) {
                    spCategory.setSelection(i);
                    break;
                }
            }
        } else {
            builder.setTitle("Tambah Transaksi");
        }

        builder.setPositiveButton("Simpan", (dialog, which) -> {
            String name = etName.getText().toString().trim();
            String amountStr = etAmount.getText().toString().trim();
            String category = spCategory.getSelectedItem().toString();
            String date = selectedDate[0];

            if (name.isEmpty() || amountStr.isEmpty()) {
                Toast.makeText(MainActivity.this, "Nama dan nominal wajib diisi", Toast.LENGTH_SHORT).show();
                return;
            }

            long amount;
            try {
                amount = Long.parseLong(amountStr);
            } catch (NumberFormatException e) {
                Toast.makeText(MainActivity.this, "Nominal tidak valid", Toast.LENGTH_SHORT).show();
                return;
            }

            if (existingExpense == null) {
                // Tambah baru
                String id = String.valueOf(System.currentTimeMillis());
                Expense newExpense = new Expense(id, name, amount, category, date);
                expenseList.add(newExpense);
            } else {
                // Update existing
                existingExpense.setName(name);
                existingExpense.setAmount(amount);
                existingExpense.setCategory(category);
                existingExpense.setDate(date);
            }

            // Simpan ke SharedPreferences dan re-apply filter
            storage.saveExpenses(expenseList);
            String currentFilter = spFilterCategory.getSelectedItem().toString();
            applyFilter(currentFilter);

        });

        builder.setNegativeButton("Batal", (dialog, which) -> dialog.dismiss());

        builder.create().show();
    }

    @Override
    public void onEdit(int position) {
        if (position >= 0 && position < filteredList.size()) {
            Expense expense = filteredList.get(position);
            showAddEditDialog(expense, position);
        }
    }

    @Override
    public void onDelete(int position) {
        if (position >= 0 && position < filteredList.size()) {
            new AlertDialog.Builder(this)
                    .setTitle("Hapus Transaksi")
                    .setMessage("Yakin ingin menghapus transaksi ini?")
                    .setPositiveButton("Ya", (dialog, which) -> {
                        Expense toRemove = filteredList.get(position);
                        // Hapus dari list asli dan list yang difilter
                        expenseList.remove(toRemove);
                        filteredList.remove(position);
                        adapter.notifyItemRemoved(position);
                        storage.saveExpenses(expenseList);
                        updateSummary();
                    })
                    .setNegativeButton("Batal", (dialog, which) -> dialog.dismiss())
                    .create()
                    .show();
        }
    }
}
