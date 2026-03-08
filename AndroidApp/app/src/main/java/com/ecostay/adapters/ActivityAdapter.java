package com.ecostay.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.ecostay.R;
import com.ecostay.models.Activity;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class ActivityAdapter extends RecyclerView.Adapter<ActivityAdapter.ActivityViewHolder> {

    public interface OnActivityClickListener {
        void onActivityClick(Activity activity);
    }

    private final List<Activity> list;
    private final OnActivityClickListener listener;

    public ActivityAdapter(List<Activity> list, OnActivityClickListener listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ActivityViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_activity, parent, false);
        return new ActivityViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ActivityViewHolder holder, int position) {
        Activity a = list.get(position);
        holder.tvName.setText(a.getName());
        holder.tvDate.setText("Available: " + a.getAvailableDate());
        if (a.isFullyReserved()) {
            holder.tvAvailability.setText("Fully reserved");
            holder.card.setCardBackgroundColor(ContextCompat.getColor(holder.card.getContext(), R.color.ecostay_card_full));
        } else {
            holder.tvAvailability.setText(a.getReservedCount() + " / " + a.getMaxParticipants() + " reserved");
            holder.card.setCardBackgroundColor(ContextCompat.getColor(holder.card.getContext(), R.color.ecostay_card_available));
        }

        NumberFormat nf = NumberFormat.getNumberInstance(new Locale("en", "LK"));
        nf.setMaximumFractionDigits(0);
        String priceText = "LKR " + nf.format(a.getPrice());
        holder.tvPrice.setText(priceText);
        holder.card.setOnClickListener(v -> {
            if (listener != null) listener.onActivityClick(a);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ActivityViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDate, tvPrice, tvAvailability;
        CardView card;

        ActivityViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvActivityName);
            tvDate = itemView.findViewById(R.id.tvActivityDate);
            tvPrice = itemView.findViewById(R.id.tvActivityPrice);
            tvAvailability = itemView.findViewById(R.id.tvActivityAvailability);
            card = itemView.findViewById(R.id.cardActivity);
        }
    }
}

