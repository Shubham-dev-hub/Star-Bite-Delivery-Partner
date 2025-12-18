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

public class CurrentOrders extends Fragment {

    private TextView tvNotFound;
    private RecyclerView rvCurrentOrders;
    private OrderAdapter orderAdapter; // Create this adapter separately
    private List<OrderModel> orderList = new ArrayList<>();
    String dpId;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_current_orders, container, false);

        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences("DeliveryPrefs", Context.MODE_PRIVATE);
        dpId = sharedPreferences.getString("dpId", null);

        //dpId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        tvNotFound = view.findViewById(R.id.tvOrderNotFound);
        rvCurrentOrders = view.findViewById(R.id.rvCurrentOrders);
        rvCurrentOrders.setLayoutManager(new LinearLayoutManager(getContext()));

        // ✅ Attach an empty adapter initially to avoid the error
        /*orderAdapter = new OrderAdapter(orderList);
        rvCurrentOrders.setAdapter(orderAdapter);*/

        // Fetch current orders from Firestore and set in RecyclerView
        fetchCurrentOrders();

        return view;
    }
    private void fetchCurrentOrders() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter date = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        String Date = now.format(date);

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("OrderDetails")
                .whereEqualTo("date",Date)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(getContext(), "Failed to load orders", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (value != null) {
                        orderList.clear();
                        for (DocumentSnapshot doc : value.getDocuments()) {
                            OrderModel order = doc.toObject(OrderModel.class);
                            assert order != null;
                            order.setOrderId(doc.getId()); // Store document ID for updates
                            orderList.add(order);
                        }

                        if (orderList.isEmpty()) {
                            tvNotFound.setVisibility(View.VISIBLE);
                            rvCurrentOrders.setVisibility(View.GONE);
                        } else {
                            tvNotFound.setVisibility(View.GONE);
                            rvCurrentOrders.setVisibility(View.VISIBLE);
                        }

                        if (orderAdapter == null) {
                            orderAdapter = new OrderAdapter(orderList, new OrderAdapter.OnOrderActionListener() {
                                @Override
                                public void onAccept(String orderId) {
                                    FirebaseFirestore db = FirebaseFirestore.getInstance();
                                    db.collection("OrderDetails").document(orderId)
                                            .update("deliveryPartnerId",dpId)
                                            .addOnSuccessListener(aVoid -> {
                                                Toast.makeText(getContext(), "Order Accepted", Toast.LENGTH_SHORT).show();
                                                fetchCurrentOrders(); // Reload orders after update
                                            })
                                            .addOnFailureListener(e -> Toast.makeText(getContext(), "Update failed!", Toast.LENGTH_SHORT).show());

                                    updateOrderStatus(orderId, "Accepted");
                                }

                                @Override
                                public void onReject(String orderId) {
                                    updateOrderStatus(orderId, "Rejected");
                                }

                                @Override
                                public void onPickedUp(String orderId) {
                                    updateOrderStatus(orderId, "PickedUp");
                                }

                                @Override
                                public void onDelivered(String orderId) {
                                    updateOrderStatus(orderId, "Delivered");
                                }
                            });
                            rvCurrentOrders.setAdapter(orderAdapter);
                        } else {
                            orderAdapter.notifyDataSetChanged();
                        }
                    }
                });
    }
    private void updateOrderStatus(String orderId, String newStatus) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("OrderDetails").document(orderId)
                .update("deliveryStatus", newStatus)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(getContext(), "Order " + newStatus, Toast.LENGTH_SHORT).show();
                    fetchCurrentOrders(); // Reload orders after update
                })
                .addOnFailureListener(e -> Toast.makeText(getContext(), "Update failed!", Toast.LENGTH_SHORT).show());
    }
}