package com.dineeasy.adapters;

import android.os.CountDownTimer;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.dineeasy.R;
import com.dineeasy.models.Order;
import com.dineeasy.utils.Constants;
import com.dineeasy.utils.TimeUtils;
import java.util.Locale;
import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.Holder> {
    public interface OrderActionListener {
        void onAction(Order order);
    }

    private final List<Order> list;
    private final String buttonText;
    private final OrderActionListener listener;

    public OrderAdapter(List<Order> list, String buttonText, OrderActionListener listener) {
        this.list = list;
        this.buttonText = buttonText;
        this.listener = listener;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.row_order, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Order o = list.get(position);
        String shortId = o.getId() == null ? "--" : (o.getId().length() > 8 ? o.getId().substring(0, 8) : o.getId());
        String status = normalizeStatus(o.getStatus());
        int itemCount = o.getItems() == null ? 0 : o.getItems().size();

        h.tvTitle.setText("Order #" + shortId);
        h.tvStatus.setText(itemCount + " items • " + formatType(o.getType()));
        h.tvTotal.setText("Total: $" + String.format(Locale.US, "%.2f", o.getTotalPrice()));
        h.tvStatusChip.setText(capitalize(status));
        applyStatusStyle(h.tvStatusChip, status);

        h.btnAction.setText(buttonText);
        h.btnAction.setVisibility(listener == null ? View.GONE : View.VISIBLE);
        if (listener != null) h.btnAction.setOnClickListener(v -> listener.onAction(o));
        if (o.getEstimatedReadyAt() != null) {
            long millis = o.getEstimatedReadyAt().toDate().getTime() - System.currentTimeMillis();
            if (millis > 0) {
                new CountDownTimer(millis, 1000) {
                    @Override
                    public void onTick(long l) { h.tvTimer.setText("ETA: " + TimeUtils.formatMillis(l)); }
                    @Override
                    public void onFinish() { h.tvTimer.setText("ETA: 00:00"); }
                }.start();
            } else {
                h.tvTimer.setText("ETA: 00:00");
            }
        } else {
            h.tvTimer.setText("ETA: --");
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvStatus, tvTotal, tvTimer, tvStatusChip;
        Button btnAction;
        Holder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvOrderTitle);
            tvStatus = itemView.findViewById(R.id.tvOrderStatus);
            tvTotal = itemView.findViewById(R.id.tvOrderTotal);
            tvTimer = itemView.findViewById(R.id.tvOrderTimer);
            tvStatusChip = itemView.findViewById(R.id.tvOrderStatusChip);
            btnAction = itemView.findViewById(R.id.btnOrderAction);
        }
    }

    private String formatType(String type) {
        if (type == null || type.trim().isEmpty()) return "Unknown";
        if ("dine-in".equalsIgnoreCase(type)) return "Dine-in";
        if ("takeaway".equalsIgnoreCase(type)) return "Takeaway";
        return capitalize(type);
    }

    private String normalizeStatus(String raw) {
        if (raw == null || raw.trim().isEmpty()) return Constants.ORDER_RECEIVED;
        return raw.trim().toLowerCase(Locale.US);
    }

    private String capitalize(String text) {
        if (text == null || text.isEmpty()) return "";
        return text.substring(0, 1).toUpperCase(Locale.US) + text.substring(1);
    }

    private void applyStatusStyle(TextView target, String status) {
        int textColor;
        int bgColor;
        if (Constants.ORDER_PREPARING.equals(status)) {
            textColor = 0xFF1D4ED8;
            bgColor = 0xFFE0E7FF;
        } else if (Constants.ORDER_READY.equals(status)) {
            textColor = 0xFF047857;
            bgColor = 0xFFD1FAE5;
        } else if (Constants.ORDER_SERVED.equals(status) || Constants.ORDER_PICKED_UP.equals(status)) {
            textColor = 0xFF14532D;
            bgColor = 0xFFDCFCE7;
        } else {
            textColor = 0xFF92400E;
            bgColor = 0xFFFEF3C7;
        }

        GradientDrawable chip = new GradientDrawable();
        chip.setShape(GradientDrawable.RECTANGLE);
        chip.setCornerRadius(999f);
        chip.setColor(bgColor);
        target.setTextColor(textColor);
        target.setBackground(chip);
    }
}
