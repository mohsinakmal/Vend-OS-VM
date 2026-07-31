package com.linkitsoft.vend_di_gent.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.linkitsoft.vend_di_gent.Constants.WebServiceConstants;
import com.linkitsoft.vend_di_gent.DbModels.OrderChild;
import com.linkitsoft.vend_di_gent.Helper.CommonUtils;
import com.linkitsoft.vend_di_gent.R;
import com.linkitsoft.vend_di_gent.Singleton.TemplateManager;

import java.util.ArrayList;
import java.util.List;
import android.widget.Toast;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.ViewHolder> {

    List<OrderChild> cartItems = new ArrayList<>();
    private OnCartUpdatedListener listener;

    public CartAdapter(List<OrderChild> cartItems) {
        this.cartItems = cartItems;
    }

    public void setOnCartUpdatedListener(OnCartUpdatedListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public CartAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layout = TemplateManager.getInstance().isOption2() ? R.layout.rv_cart_v2 : 0; // V1 Work Commented Out (R.layout.rv_cart)
        View view = LayoutInflater.from(parent.getContext()).inflate(layout, parent, false);
        return new CartAdapter.ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartAdapter.ViewHolder holder, int position) {
        OrderChild orderChild = cartItems.get(position);
        holder.bind(orderChild);
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        ImageView ivItem, decrementImg, incrementImg, ivCross;
        TextView tvItem, tvPrice, qtyTxt;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivItem = itemView.findViewById(R.id.ivItem);
            tvItem = itemView.findViewById(R.id.tvItem);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            decrementImg = itemView.findViewById(R.id.decrementImg);
            incrementImg = itemView.findViewById(R.id.incrementImg);
            qtyTxt = itemView.findViewById(R.id.qtyTxt);
            ivCross = itemView.findViewById(R.id.ivCross);
        }

        private void bind(OrderChild orderChild) {
            if (orderChild == null) return;

            if (orderChild.getProductImage() != null && !orderChild.getProductImage().isEmpty()) {
                String fullUrl = orderChild.getProductImage().startsWith("http") ? orderChild.getProductImage() : WebServiceConstants.BASE_URL + orderChild.getProductImage();
                Glide.with(itemView.getContext()).load(fullUrl).placeholder(R.drawable.yum_prod).into(ivItem);
            } else {
                ivItem.setImageResource(R.drawable.yum_prod);
            }

            tvItem.setText(orderChild.getProductName() != null ? orderChild.getProductName() : "");
            
            double totalPrice = 0;
            try {
                totalPrice = Double.parseDouble(orderChild.getTotalPrice());
            } catch (Exception ignored) {}
            
            if (TemplateManager.getInstance().isOption2()) {
                tvPrice.setText("$ " + CommonUtils.formatTwoDecimal(totalPrice));
            } else {
                // V1 Work Commented Out
                // tvPrice.setText("$ " + CommonUtils.formatTwoDecimal(totalPrice));
            }
            
            qtyTxt.setText(String.valueOf(orderChild.getSelectedQty()));

            incrementImg.setOnClickListener(v -> {
                int position = getBindingAdapterPosition();
                if (position == RecyclerView.NO_POSITION) return;

                if (orderChild.getSelectedQty() >= orderChild.getTotalQty()) {
                    Toast.makeText(itemView.getContext(), "Stock limit reached", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (listener != null) {
                    listener.onIncrement(orderChild, position);
                }
            });

            decrementImg.setOnClickListener(v -> {
                int position = getBindingAdapterPosition();
                if (position == RecyclerView.NO_POSITION) return;

                if (listener != null) {
                    listener.onDecrement(orderChild, position);
                }
            });

            ivCross.setOnClickListener(v -> {
                int position = getBindingAdapterPosition();
                if (position == RecyclerView.NO_POSITION) return;

                if (listener != null) {
                    listener.onRemove(orderChild, position);
                }
            });
        }
    }

    public interface OnCartUpdatedListener {
        void onIncrement(OrderChild orderChild, int position);
        void onDecrement(OrderChild orderChild, int position);
        void onRemove(OrderChild orderChild, int position);
    }
}
