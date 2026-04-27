package com.example.lostandfoundapp;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class ShowItemsActivity extends AppCompatActivity {

    DatabaseHelper db;
    RecyclerView recyclerView;
    ItemAdapter adapter;
    List<LostFoundItem> itemList;
    EditText editSearch;
    ImageView ivBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_show_items);

        db = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.recyclerView);
        editSearch = findViewById(R.id.editSearch);
        ivBack = findViewById(R.id.ivBack); // Important: Initialize custom back arrow
        itemList = new ArrayList<>();

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Back button navigation
        if (ivBack != null) {
            ivBack.setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        }

        loadDataFromDatabase("");

        editSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadDataFromDatabase(s.toString());
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (editSearch != null) {
            loadDataFromDatabase(editSearch.getText().toString());
        }
    }

    private void loadDataFromDatabase(String filter) {
        itemList.clear();
        Cursor cursor = db.getAllData();

        if (cursor != null && cursor.getCount() > 0) {
            while (cursor.moveToNext()) {
                // Correct indices according to DatabaseHelper
                String category = cursor.getString(7);
                String imageUri = cursor.getString(8);

                if (filter.isEmpty() || category.toLowerCase().contains(filter.toLowerCase())) {
                    itemList.add(new LostFoundItem(
                            cursor.getInt(0), cursor.getString(1), cursor.getString(2),
                            cursor.getString(3), cursor.getString(4), cursor.getString(5),
                            cursor.getString(6), category, imageUri
                    ));
                }
            }
        }

        // Navigation to details with full data
        adapter = new ItemAdapter(itemList, item -> {
            Intent intent = new Intent(ShowItemsActivity.this, ItemDetailActivity.class);
            intent.putExtra("ITEM_ID", item.getId());
            intent.putExtra("ITEM_TYPE", item.getType());
            intent.putExtra("ITEM_NAME", item.getName());
            intent.putExtra("ITEM_DATE", item.getDate());
            intent.putExtra("ITEM_LOCATION", item.getLocation());
            intent.putExtra("ITEM_IMAGE", item.getImageUri());
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);
    }
}