package com.example.starbitedp;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Map;
import java.util.Objects;

public class ProfileFragment extends Fragment {

    private ImageView dpImage;
    private TextView dpName;
    private TextView editProfile, logout;

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private String dpId;

    public ProfileFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences("DeliveryPrefs", Context.MODE_PRIVATE);
        dpId = sharedPreferences.getString("dpId", null);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        // Initialize UI components
        dpImage = view.findViewById(R.id.dpImage);
        dpName = view.findViewById(R.id.dpName);
        editProfile = view.findViewById(R.id.editProfile);
        logout = view.findViewById(R.id.logOut);

        // Load restaurant details
        loadDeliveryPartnerDetails();

        // Edit Profile Click Listener
        editProfile.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), EditProfile.class);
            intent.putExtra("dpId",dpId);
            startActivity(intent);
        });

        // Logout Click Listener
        logout.setOnClickListener(v -> {
            auth.signOut();
            Toast.makeText(getActivity(), "Logged Out", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(getActivity(), MainActivity.class));
            requireActivity().finish();
        });

        return view;
    }
    private void loadDeliveryPartnerDetails() {
        DocumentReference docRef = db.collection("DeliveryPartnerDetails").document(dpId);
        docRef.get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                // Get basic details
                String name = documentSnapshot.getString("DeliveryPartnerName");

                // Get image from 'documents' map
                Map<String, Object> documentsMap = (Map<String, Object>) documentSnapshot.get("documents");
                String imageUrl = (documentsMap != null) ? (String) documentsMap.get("profile_image") : null;

                // Set values to UI
                dpName.setText(name);

                // Load image using Glide
                if (imageUrl != null) {
                    Glide.with(this).load(imageUrl).into(dpImage);
                }
            }
        }).addOnFailureListener(e ->
                Toast.makeText(getActivity(), "Failed to load data!", Toast.LENGTH_SHORT).show()
        );
    }
}