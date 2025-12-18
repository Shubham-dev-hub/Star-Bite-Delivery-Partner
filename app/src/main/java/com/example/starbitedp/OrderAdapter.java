package com.example.starbitedp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Objects;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder>{

    private List<OrderModel> orderList;
    private OnOrderActionListener listener;

    public OrderAdapter(List<OrderModel> orderList) {
        this.orderList = orderList;
    }

    public OrderAdapter(List<OrderModel> orderList, OnOrderActionListener listener) {
        this.orderList = orderList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.order_item, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        OrderModel order = orderList.get(position);

        holder.tvCustomerName.setText(order.getReceiverName());
        holder.tvCustomerPhone.setText(order.getPhoneNumber());
        holder.tvAdd.setText(order.getAddress());
        holder.tvRName.setText(order.getRestaurantName());
        holder.tvRPhone.setText(order.getRestaurantPhone());
        holder.tvRAdd.setText(order.getRestaurantAddress());
        holder.paymentMode.setText(order.getPaymentMethod());

        // Display ordered food items
        StringBuilder itemsText = new StringBuilder();
        for (OrderItem item : order.getOrderItems()) {
            itemsText.append(item.getFoodName()).append(" (Quantity:- ").append(item.getQuantity()).append(")\n");
        }
        holder.tvOrderItems.setText(itemsText.toString());

        // Initially, Accept and Reject buttons are enabled, Prepared is disabled
        if(Objects.equals(order.getDeliveryStatus(), "Pending")) {
            holder.btnAccept.setVisibility(View.VISIBLE);
            holder.btnReject.setVisibility(View.VISIBLE);
            holder.btnPickedUp.setVisibility(View.GONE);
            holder.btnDelivered.setVisibility(View.GONE);
        }else{
            if(Objects.equals(order.getDeliveryStatus(),"Accepted"))
            {
                holder.btnAccept.setVisibility(View.GONE);
                holder.btnReject.setVisibility(View.GONE);
                holder.btnPickedUp.setVisibility(View.VISIBLE);
            }
            else{
                if(Objects.equals(order.getDeliveryStatus(),"PickedUp"))
                {
                    holder.btnAccept.setVisibility(View.GONE);
                    holder.btnReject.setVisibility(View.GONE);
                    holder.btnPickedUp.setVisibility(View.GONE);
                    holder.btnDelivered.setVisibility(View.VISIBLE);
                }
                else{
                        holder.btnAccept.setVisibility(View.GONE);
                        holder.btnReject.setVisibility(View.GONE);
                        holder.btnPickedUp.setVisibility(View.GONE);
                        holder.btnDelivered.setVisibility(View.GONE);
                }
            }
        }

        // Set button actions
        holder.btnAccept.setOnClickListener(v -> {
            // Disable Reject button and enable Prepared button
            holder.btnAccept.setVisibility(View.GONE);
            holder.btnReject.setVisibility(View.GONE);
            holder.btnPickedUp.setVisibility(View.VISIBLE);
            listener.onAccept(order.getOrderId()); });

        holder.btnReject.setOnClickListener(v -> {
            // Disable Accept button
            holder.btnReject.setVisibility(View.GONE);
            listener.onReject(order.getOrderId());});

        holder.btnPickedUp.setOnClickListener(v -> {
            // Disable Accept button
            holder.btnPickedUp.setVisibility(View.GONE);
            holder.btnDelivered.setVisibility(View.VISIBLE);
            listener.onPickedUp(order.getOrderId());});

        holder.btnDelivered.setOnClickListener(v -> {
            // Disable Accept button
            holder.btnDelivered.setVisibility(View.GONE);
            listener.onDelivered(order.getOrderId());});
    }
    @Override
    public int getItemCount() {
        return orderList != null ? orderList.size() : 0; // ✅ Safe null check
    }

    public static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvCustomerName, tvCustomerPhone, tvAdd, tvOrderItems;
        TextView tvRName, tvRPhone, tvRAdd, paymentMode;
        Button btnAccept, btnReject, btnPickedUp, btnDelivered;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRName = itemView.findViewById(R.id.tvRestaurantName);
            tvRPhone = itemView.findViewById(R.id.tvRestaurantPhone);
            tvRAdd = itemView.findViewById(R.id.tvRestaurantAddress);
            tvCustomerName = itemView.findViewById(R.id.tvCustomerName);
            tvCustomerPhone = itemView.findViewById(R.id.tvCustomerPhone);
            tvAdd = itemView.findViewById(R.id.tvCustomerAddress);
            tvOrderItems = itemView.findViewById(R.id.tvOrderItems);
            paymentMode = itemView.findViewById(R.id.tvPaymentMode);
            btnAccept = itemView.findViewById(R.id.btnAccept);
            btnReject = itemView.findViewById(R.id.btnReject);
            btnPickedUp = itemView.findViewById(R.id.btnPickedUp);
            btnDelivered = itemView.findViewById(R.id.btnDelivered);
        }
    }

    // Interface for button actions
    public interface OnOrderActionListener {
        void onAccept(String orderId);
        void onReject(String orderId);
        void onPickedUp(String orderId);
        void onDelivered(String orderId);
    }
}
