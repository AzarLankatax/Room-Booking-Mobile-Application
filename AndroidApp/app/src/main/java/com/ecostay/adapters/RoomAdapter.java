package com.ecostay.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.ecostay.R;
import com.ecostay.models.Room;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.RoomViewHolder> {

    public interface OnRoomClickListener {
        void onRoomClick(Room room);
    }

    private final List<Room> roomList;
    private final OnRoomClickListener listener;

    public RoomAdapter(List<Room> roomList, OnRoomClickListener listener) {
        this.roomList = roomList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public RoomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_room, parent, false);
        return new RoomViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull RoomViewHolder holder, int position) {
        Room room = roomList.get(position);
        holder.tvName.setText(room.getName());
        holder.tvType.setText(room.getType());

        NumberFormat nf = NumberFormat.getNumberInstance(new Locale("en", "LK"));
        nf.setMaximumFractionDigits(0);
        String priceText = "LKR " + nf.format(room.getPricePerNight()) + " per night";
        holder.tvPrice.setText(priceText);
        if (room.getDescription() != null && !room.getDescription().isEmpty()) {
            holder.tvDescription.setVisibility(View.VISIBLE);
            holder.tvDescription.setText(room.getDescription());
        } else {
            holder.tvDescription.setVisibility(View.GONE);
        }

        String imageUrl = room.getImageUrl();
        if (imageUrl != null && !imageUrl.trim().isEmpty()) {
            holder.ivImage.setVisibility(View.VISIBLE);
            Glide.with(holder.ivImage.getContext())
                    .load(imageUrl.trim())
                    .placeholder(android.R.drawable.ic_menu_report_image)
                    .error(android.R.drawable.ic_menu_report_image)
                    .centerCrop()
                    .into(holder.ivImage);
        } else {
            holder.ivImage.setVisibility(View.VISIBLE);
            holder.ivImage.setImageResource(android.R.drawable.ic_menu_report_image);
        }

        holder.card.setOnClickListener(v -> {
            if (listener != null) listener.onRoomClick(room);
        });
    }

    @Override
    public int getItemCount() {
        return roomList.size();
    }

    static class RoomViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvType, tvPrice, tvDescription;
        ImageView ivImage;
        CardView card;

        RoomViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvRoomName);
            tvType = itemView.findViewById(R.id.tvRoomType);
            tvPrice = itemView.findViewById(R.id.tvRoomPrice);
            tvDescription = itemView.findViewById(R.id.tvRoomDescription);
            ivImage = itemView.findViewById(R.id.ivRoomImage);
            card = itemView.findViewById(R.id.cardRoom);
        }
    }
}

