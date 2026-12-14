package com.example.founditapp.adapters;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.founditapp.R;
import com.example.founditapp.activities.DetailsActivity;
import com.example.founditapp.models.Item;
import com.bumptech.glide.Glide;
import java.io.File;

import java.util.List;

public class ItemAdapter extends RecyclerView.Adapter<ItemAdapter.ItemViewHolder> {

    List<Item> items;
    public ItemAdapter(List<Item> items){
        this.items=items;
    }


    @Override
    public ItemViewHolder onCreateViewHolder( ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_row, parent, false);
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ItemViewHolder holder, int position) {
        Item item = items.get(position);

        holder.tvName.setText(item.getName());
        holder.tvCategory.setText(item.getCategory());
        holder.tvLocation.setText(item.getLocation());
        holder.tvDate.setText(item.getDate());

        if (item.getType().equals("lost")) {
            holder.tvType.setText("LOST");
            holder.tvType.setTextColor(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.lost));
        } else {
            holder.tvType.setText("FOUND");
            holder.tvType.setTextColor(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.found));
        }
        if (item.getPhoto() != null && !item.getPhoto().isEmpty()
                && new File(item.getPhoto()).exists()) {
            Glide.with(holder.itemView)
                    .load(new File(item.getPhoto()))
                    .centerCrop()
                    .placeholder(R.drawable.ic_image_placeholder)
                    .into(holder.ivPhoto);
        } else {
            Glide.with(holder.itemView).clear(holder.ivPhoto);
            holder.ivPhoto.setImageResource(R.drawable.ic_image_placeholder);
        }
        holder.itemView.setOnClickListener(v->{
            Intent intent = new Intent(v.getContext(), DetailsActivity.class);
            intent.putExtra("item",item);
            v.getContext().startActivity(intent);

        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public void setItems(List<Item> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }

    public static class ItemViewHolder extends RecyclerView.ViewHolder{

        ImageView ivPhoto;
        TextView tvName;
        TextView tvCategory;
        TextView tvLocation;
        TextView tvDate;
        TextView tvType;

        public ItemViewHolder(View itemView){
            super(itemView);
            ivPhoto = itemView.findViewById(R.id.ivPhoto);
            tvName = itemView.findViewById(R.id.tvName);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvType = itemView.findViewById(R.id.tvType);

        }

    }
}
