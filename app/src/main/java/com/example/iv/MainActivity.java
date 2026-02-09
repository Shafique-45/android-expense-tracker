package com.example.iv;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    EditText etAmount, etDesc, etDate;
    Button btnSave, btnView;
    ListView listView;
    DBHelper db;
    ArrayList<String> list;
    ArrayAdapter<String> adapter;
    ArrayList<Integer> idList;   // to track IDs for update

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etAmount = findViewById(R.id.etAmount);
        etDesc = findViewById(R.id.etDesc);
        etDate = findViewById(R.id.etDate);
        btnSave = findViewById(R.id.btnSave);
        btnView = findViewById(R.id.btnView);
        listView = findViewById(R.id.listView);

        db = new DBHelper(this);
        list = new ArrayList<>();
        idList = new ArrayList<>();

        // SAVE BUTTON
        btnSave.setOnClickListener(v -> {
            String amount = etAmount.getText().toString();
            String desc = etDesc.getText().toString();
            String date = etDate.getText().toString();

            if (amount.isEmpty() || desc.isEmpty() || date.isEmpty()) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean inserted = db.insertExpense(amount, desc, date);
            if (inserted) {
                Toast.makeText(this, "Saved Successfully", Toast.LENGTH_SHORT).show();
                etAmount.setText("");
                etDesc.setText("");
                etDate.setText("");
            } else {
                Toast.makeText(this, "Error Saving", Toast.LENGTH_SHORT).show();
            }
        });

        // VIEW BUTTON
        btnView.setOnClickListener(v -> {
            list.clear();
            idList.clear();

            Cursor cursor = db.getAllExpenses();

            while (cursor.moveToNext()) {
                int id = cursor.getInt(0);
                String amount = cursor.getString(1);
                String desc = cursor.getString(2);
                String date = cursor.getString(3);

                idList.add(id);

                String data = "ID: " + id +
                        " | ₹" + amount +
                        " | " + desc +
                        " | " + date;
                list.add(data);
            }

            adapter = new ArrayAdapter<>(this,
                    android.R.layout.simple_list_item_1, list);
            listView.setAdapter(adapter);
        });

        // CLICK ITEM TO UPDATE
        listView.setOnItemClickListener((parent, view, position, id) -> {
            int selectedId = idList.get(position);

            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Update Expense");

            LinearLayout layout = new LinearLayout(this);
            layout.setOrientation(LinearLayout.VERTICAL);

            EditText newAmount = new EditText(this);
            newAmount.setHint("New Amount");

            EditText newDesc = new EditText(this);
            newDesc.setHint("New Description");

            EditText newDate = new EditText(this);
            newDate.setHint("New Date (YYYY-MM-DD)");

            layout.addView(newAmount);
            layout.addView(newDesc);
            layout.addView(newDate);

            builder.setView(layout);

            builder.setPositiveButton("Update", (dialog, which) -> {
                boolean updated = db.updateExpense(
                        selectedId,
                        newAmount.getText().toString(),
                        newDesc.getText().toString(),
                        newDate.getText().toString()
                );

                if (updated)
                    Toast.makeText(this, "Updated Successfully", Toast.LENGTH_SHORT).show();
                else
                    Toast.makeText(this, "Update Failed", Toast.LENGTH_SHORT).show();
            });

            builder.setNegativeButton("Cancel", null);
            builder.show();
        });
    }
}