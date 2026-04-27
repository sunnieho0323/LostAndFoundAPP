package com.example.lostandfoundapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ItemAdapter extends RecyclerView.Adapter<ItemAdapter.ItemViewHolder> {

    private List<LostFoundItem> itemList;
    private OnItemClickListener listener;

    // Interface to handle user interaction with list items
    public interface OnItemClickListener {
        void onItemClick(LostFoundItem item);
    }

    public ItemAdapter(List<LostFoundItem> itemList, OnItemClickListener listener) {
        this.itemList = itemList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the minimalist item layout
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_layout, parent, false);
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        LostFoundItem item = itemList.get(position);
        holder.tvType.setText(item.getType());
        holder.tvName.setText(item.getName());
        holder.tvDescription.setText(item.getDescription());

        // Handle clicks for detail navigation [cite: 14]
        holder.itemView.setOnClickListener(v -> listener.onItemClick(item));
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    // Viewholder to hold references to UI elements for performance
    public static class ItemViewHolder extends RecyclerView.ViewHolder {
        TextView tvType, tvName, tvDescription;

        public ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            tvType = itemView.findViewById(R.id.tvItemType);
            tvName = itemView.findViewById(R.id.tvItemName);
            tvDescription = itemView.findViewById(R.id.tvItemDescription);
        }
    }
}