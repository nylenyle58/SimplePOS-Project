package com.example.simplepos;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class SaleAdapter extends RecyclerView.Adapter<SaleAdapter.SaleViewHolder> {

    private Context context;
    private List<Sale> saleList;

    public SaleAdapter(Context context, List<Sale> saleList) {
        this.context = context;
        this.saleList = saleList;
    }

    @NonNull
    @Override
    public SaleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_sale, parent, false);
        return new SaleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SaleViewHolder holder, int position) {
        Sale sale = saleList.get(position);
        holder.tvProductName.setText(sale.getProductName());
        holder.tvQuantity.setText("Qty: " + sale.getQuantity());
        holder.tvTotal.setText(String.format("₱%.2f", sale.getTotalAmount()));
        holder.tvDate.setText(sale.getTimestamp());
    }

    @Override
    public int getItemCount() {
        return saleList.size();
    }

    public static class SaleViewHolder extends RecyclerView.ViewHolder {
        TextView tvProductName, tvQuantity, tvTotal, tvDate;

        public SaleViewHolder(@NonNull View itemView) {
            super(itemView);
            tvProductName = itemView.findViewById(R.id.tvSaleProductName);
            tvQuantity = itemView.findViewById(R.id.tvSaleQuantity);
            tvTotal = itemView.findViewById(R.id.tvSaleTotal);
            tvDate = itemView.findViewById(R.id.tvSaleDate);
        }
    }
}