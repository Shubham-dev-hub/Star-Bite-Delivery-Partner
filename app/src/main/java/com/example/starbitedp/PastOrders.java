package com.example.starbitedp;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class PastOrders extends Fragment {

    private TextView tvNotFound;
    private RecyclerView rvPastOrders;
    private OrderAdapter orderAdapter;
    private List<OrderModel> orderList = new ArrayList<>();
    String dpId;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_past_orders, container, false);

        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences("DeliveryPrefs", Context.MODE_PRIVATE);
        dpId = sharedPreferences.getString("dpId", null);

        tvNotFound = view.findViewById(R.id.tvOrderNotFound);
        rvPastOrders = view.findViewById(R.id.rvPastOrders);
        rvPastOrders.setLayoutManager(new LinearLayoutManager(getContext()));

        // ✅ Attach an empty adapter initially to avoid the error
        orderAdapter = new OrderAdapter(orderList);
        rvPastOrders.setAdapter(orderAdapter);

        // Fetch past orders from Firestore
        fetchPastOrders();

        return view;
    }
    private void fetchPastOrders() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter date = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        String Date = now.format(date);

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("OrderDetails")
                .whereEqualTo("deliveryPartnerId",dpId)
                .whereNotEqualTo("date",Date)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(getContext(), "Failed to load orders", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (value != null) {
                        orderList.clear();
                        for (DocumentSnapshot doc : value.getDocuments()) {
                            orderList.add(doc.toObject(OrderModel.class));
                        }

                        if (orderList.isEmpty()) {
                            tvNotFound.setVisibility(View.VISIBLE);
                            rvPastOrders.setVisibility(View.GONE);
                        } else {
                            tvNotFound.setVisibility(View.GONE);
                            rvPastOrders.setVisibility(View.VISIBLE);
                        }

                        if (orderAdapter == null) {
                            orderAdapter = new OrderAdapter(orderList);
                            rvPastOrders.setAdapter(orderAdapter);
                        } else {
                            orderAdapter.notifyDataSetChanged();
                        }
                    }
                });
    }
}