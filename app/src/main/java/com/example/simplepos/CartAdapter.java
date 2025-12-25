package com.example.simplepos;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private Context context;
    private List<CartItem> cartItems;
    private Runnable onRemoveItem;

    public CartAdapter(Context context, List<CartItem> cartItems, Runnable onRemoveItem) {
        this.context = context;
        this.cartItems = cartItems;
        this.onRemoveItem = onRemoveItem;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Ensure R.layout.item_cart matches the XML file name exactly
        View view = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem item = cartItems.get(position);
        holder.tvName.setText(item.getProduct().getName());
        holder.tvPrice.setText(String.format("₱%.2f x %d", item.getProduct().getPrice(), item.getQuantity()));
        holder.tvTotal.setText(String.format("₱%.2f", item.getTotalAmount()));

        holder.btnRemove.setOnClickListener(v -> {
            cartItems.remove(position);
            notifyItemRemoved(position);
            // Notify range changed to update positions of subsequent items
            notifyItemRangeChanged(position, cartItems.size());
            if (onRemoveItem != null) {
                onRemoveItem.run();
            }
        });
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    public static class CartViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvPrice, tvTotal;
        ImageView btnRemove;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvCartProductName);
            tvPrice = itemView.findViewById(R.id.tvCartProductPrice);
            tvTotal = itemView.findViewById(R.id.tvCartTotal);
            btnRemove = itemView.findViewById(R.id.btnRemoveItem);
        }
    }
}