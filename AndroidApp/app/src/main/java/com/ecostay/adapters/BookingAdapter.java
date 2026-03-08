package com.ecostay.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.ecostay.R;
import com.ecostay.models.Booking;

import java.util.ArrayList;
import java.util.List;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.BookingViewHolder> {

    public interface OnBookingActionListener {
        void onCancelBooking(Booking booking);
    }

    public interface OnEditBookingListener {
        void onEditBooking(Booking booking);
    }

    private final List<Booking> list;
    private final OnBookingActionListener cancelListener;
    private final OnEditBookingListener editListener;
    private final boolean showEditButton;

    public BookingAdapter(List<Booking> list, OnBookingActionListener cancelListener) {
        this(list, cancelListener, null, false);
    }

    public BookingAdapter(List<Booking> list, OnBookingActionListener cancelListener,
                          OnEditBookingListener editListener, boolean showEditButton) {
        this.list = list;
        this.cancelListener = cancelListener;
        this.editListener = editListener;
        this.showEditButton = showEditButton;
    }

    public void updateList(List<Booking> newList) {
        list.clear();
        list.addAll(newList);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_booking, parent, false);
        return new BookingViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        Booking b = list.get(position);
        holder.tvTitle.setText(b.getTitle());
        holder.tvDate.setText(b.getDateInfo());
        holder.tvStatus.setText(b.getStatus());

        boolean cancelled = "Cancelled".equalsIgnoreCase(b.getStatus());
        int bgColor = cancelled
                ? R.color.ecostay_booking_cancelled_bg
                : R.color.ecostay_card_surface;
        int titleColor = cancelled
                ? R.color.ecostay_booking_cancelled_text
                : R.color.ecostay_text_primary;
        int dateColor = cancelled
                ? R.color.ecostay_booking_cancelled_text
                : R.color.ecostay_text_secondary;
        int statusColor = cancelled
                ? R.color.ecostay_booking_cancelled_status
                : R.color.ecostay_primary;

        holder.card.setCardBackgroundColor(ContextCompat.getColor(holder.card.getContext(), bgColor));
        holder.tvTitle.setTextColor(ContextCompat.getColor(holder.tvTitle.getContext(), titleColor));
        holder.tvDate.setTextColor(ContextCompat.getColor(holder.tvDate.getContext(), dateColor));
        holder.tvStatus.setTextColor(ContextCompat.getColor(holder.tvStatus.getContext(), statusColor));
        holder.rowActions.setAlpha(cancelled ? 0.6f : 1f);

        holder.btnEdit.setVisibility(showEditButton && !cancelled ? View.VISIBLE : View.GONE);
        if (showEditButton && !cancelled && editListener != null) {
            holder.btnEdit.setOnClickListener(v -> editListener.onEditBooking(b));
        }
        holder.btnEdit.setEnabled(!cancelled);

        holder.btnCancel.setEnabled(!cancelled);
        holder.btnCancel.setOnClickListener(v -> {
            if (!cancelled && cancelListener != null) {
                cancelListener.onCancelBooking(b);
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class BookingViewHolder extends RecyclerView.ViewHolder {
        CardView card;
        TextView tvTitle, tvDate, tvStatus;
        View rowActions;
        Button btnEdit, btnCancel;

        BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            card = itemView.findViewById(R.id.cardBooking);
            tvTitle = itemView.findViewById(R.id.tvBookingTitle);
            tvDate = itemView.findViewById(R.id.tvBookingDate);
            tvStatus = itemView.findViewById(R.id.tvBookingStatus);
            rowActions = itemView.findViewById(R.id.rowBookingActions);
            btnEdit = itemView.findViewById(R.id.btnEditBooking);
            btnCancel = itemView.findViewById(R.id.btnCancelBooking);
        }
    }
}

