package com.example.lostandfoundapp;

import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ItemDetailActivity extends AppCompatActivity {

    DatabaseHelper db;
    TextView tvType, tvDate, tvLocation;
    ImageView ivDetailImage, ivBack;
    Button btnRemove;
    String itemId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_detail);

        db = new DatabaseHelper(this);

        tvType = findViewById(R.id.tvDetailType);
        tvDate = findViewById(R.id.tvDetailDate);
        tvLocation = findViewById(R.id.tvDetailLocation);
        btnRemove = findViewById(R.id.btnRemove);
        ivDetailImage = findViewById(R.id.ivDetailImage);
        ivBack = findViewById(R.id.ivBack);

        // Custom back button
        ivBack.setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        itemId = String.valueOf(getIntent().getIntExtra("ITEM_ID", -1));
        String type = getIntent().getStringExtra("ITEM_TYPE");
        String name = getIntent().getStringExtra("ITEM_NAME");
        String date = getIntent().getStringExtra("ITEM_DATE");
        String location = getIntent().getStringExtra("ITEM_LOCATION");
        String imagePath = getIntent().getStringExtra("ITEM_IMAGE");

        tvType.setText(type + " " + name);
        tvDate.setText(date);
        tvLocation.setText(location);

        // Safe Image Loading: try-catch prevents app crash from SecurityException
        try {
            if (imagePath != null && !imagePath.isEmpty()) {
                ivDetailImage.setImageURI(Uri.parse(imagePath));
            } else {
                ivDetailImage.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        } catch (Exception e) {
            // Fallback if image URI is invalid or permission is denied
            ivDetailImage.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        btnRemove.setOnClickListener(v -> {
            Integer deletedRows = db.deleteItem(itemId);

            if (deletedRows != null && deletedRows > 0) {

                Toast.makeText(ItemDetailActivity.this, "Item Removed Successfully", Toast.LENGTH_SHORT).show();
                finish();
            } else {

                Toast.makeText(ItemDetailActivity.this, "Error: Item might already be deleted", Toast.LENGTH_SHORT).show();
            }
        });
    }
}