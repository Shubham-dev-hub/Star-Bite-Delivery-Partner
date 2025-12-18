package com.example.starbitedp;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class EditProfile extends AppCompatActivity {

    private ImageView dpImageView, add, back;
    private EditText dpName, dpPhone, dpEmail, dpAddress;
    private Button btnSaveProfile;
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private StorageReference storageReference;

    private Uri imageUri;
    private String dpId; // Unique ID for restaurant
    private static final int PICK_IMAGE_REQUEST = 1;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_profile);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        dpId = getIntent().getStringExtra("dpId");

        storageReference = FirebaseStorage.getInstance().getReference("DeliveryPartnerDetails/"+dpId+"/documents");

        // Find Views
        dpImageView = findViewById(R.id.dpImageView);
        dpName = findViewById(R.id.dpName);
        dpPhone = findViewById(R.id.dpPhone);
        dpEmail = findViewById(R.id.dpEmail);
        dpAddress = findViewById(R.id.dpAddress);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);
        add = findViewById(R.id.btnSelectImage);
        back = findViewById(R.id.backBtn);

        back.setOnClickListener(v -> {
            finish();
        });

        // Load restaurant details
        loadDeliveryPartnerDetails();

        // Image Click Listener (Open Gallery)
        add.setOnClickListener(v -> openGallery());

        // Save Button Click Listener
        btnSaveProfile.setOnClickListener(v -> updateDeliveryPartnerProfile());

    }

    // Method to fetch restaurant details from Firestore
    private void loadDeliveryPartnerDetails() {
        DocumentReference docRef = db.collection("DeliveryPartnerDetails").document(dpId);
        docRef.get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                // Retrieve data from Firestore
                String name = documentSnapshot.getString("DeliveryPartnerName");
                String phone = documentSnapshot.getString("PhoneNumber");
                String email = documentSnapshot.getString("EmailId");
                String address = documentSnapshot.getString("streetAddress") + ", " +
                        documentSnapshot.getString("area") + ", " +
                        documentSnapshot.getString("city") + ", " +
                        documentSnapshot.getString("state") + ".";

                // Retrieve image from the 'documents' map
                Map<String, Object> documentsMap = (Map<String, Object>) documentSnapshot.get("documents");
                String imageUrl = (documentsMap != null) ? (String) documentsMap.get("profile_image") : null;

                // Set data in views
                dpName.setText(name);
                dpPhone.setText(phone);
                dpEmail.setText(email);
                dpAddress.setText(address);

                // Load Image using Glide
                if (imageUrl != null) {
                    Glide.with(this).load(imageUrl).into(dpImageView);
                }
            }
        }).addOnFailureListener(e -> Toast.makeText(this, "Failed to load data!", Toast.LENGTH_SHORT).show());
    }
    // Method to open the gallery and select an image
    private void openGallery() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Select Picture"), 100);
    }
    // Handle Image Selection Result
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData();
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                dpImageView.setImageBitmap(bitmap);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    // Method to update restaurant profile
    private void updateDeliveryPartnerProfile() {
        String name = dpName.getText().toString().trim();

        String phone = dpPhone.getText().toString().trim();
        if (!isValidIndianPhoneNumber(phone)) {
            dpPhone.setError("Enter a valid mobile number");
            return;
        }

        String email = dpEmail.getText().toString().trim();
        if (!isValidEmail(email)) {
            dpEmail.setError("Enter a valid email address");
            return;
        }

        String address = dpAddress.getText().toString().trim();

        // Validation
        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(phone) || TextUtils.isEmpty(email) || TextUtils.isEmpty(address)) {
            Toast.makeText(this, "All fields are required!", Toast.LENGTH_SHORT).show();
            return;
        }

        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Updating profile...");
        progressDialog.show();

        // Create a data map
        Map<String, Object> restaurantData = new HashMap<>();
        restaurantData.put("DeliveryPartnerName", name);
        restaurantData.put("PhoneNumber", phone);
        restaurantData.put("EmailId", email);
        //restaurantData.put("updatedAddress", address);

        // Check if a new image is selected
        if (imageUri != null) {
            uploadImageToFirebase(progressDialog, restaurantData);
        } else {
            updateFirestore(progressDialog, restaurantData, null);
        }
    }
    // Method to upload image to Firebase Storage
    private void uploadImageToFirebase(ProgressDialog progressDialog, Map<String, Object> dpData) {
        StorageReference ref = storageReference.child("profile_image");
        ref.putFile(imageUri).addOnSuccessListener(taskSnapshot ->
                ref.getDownloadUrl().addOnSuccessListener(uri -> {
                    dpData.replace("profile_image",uri.toString());
                    updateFirestore(progressDialog, dpData, uri.toString());
                })
        ).addOnFailureListener(e -> {
            progressDialog.dismiss();
            Toast.makeText(EditProfile.this, "Image Upload Failed!", Toast.LENGTH_SHORT).show();
        });
    }

    // Method to update Firestore with new data
    private void updateFirestore(ProgressDialog progressDialog, Map<String, Object> dpData, String imageUrl) {
        db.collection("DeliveryPartnerDetails").document(dpId).update(dpData)
                .addOnCompleteListener(task -> {
                    progressDialog.dismiss();
                    if (task.isSuccessful()) {
                        Toast.makeText(EditProfile.this, "Profile Updated Successfully!", Toast.LENGTH_SHORT).show();
                        finish(); // Close activity after updating
                    } else {
                        Toast.makeText(EditProfile.this, "Failed to update profile!", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private boolean isValidIndianPhoneNumber(String phoneNumber) {
        phoneNumber = phoneNumber.replaceAll("[\\s\\-]", ""); // Remove spaces or hyphens

        // If number starts with +91 or 91, remove it
        if (phoneNumber.startsWith("+91")) {
            phoneNumber = phoneNumber.substring(3);
        } else if (phoneNumber.startsWith("91")) {
            phoneNumber = phoneNumber.substring(2);
        }

        // Now check if it's exactly 10 digits and starts with 6-9
        return phoneNumber.matches("^[6-9]\\d{9}$");
    }
    private boolean isValidEmail(String email) {
        return !TextUtils.isEmpty(email) && android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }
}