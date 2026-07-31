package com.linkitsoft.vend_di_gent.Adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.linkitsoft.vend_di_gent.DbModels.OrderChild;
import com.linkitsoft.vend_di_gent.Helper.CommonUtils;
import com.linkitsoft.vend_di_gent.R;
import com.linkitsoft.vend_di_gent.databinding.ItemPaymentSuccessProductBinding;

public class PaymentReceiptAdapter  extends ListAdapter<
        OrderChild,
        PaymentReceiptAdapter.ReceiptViewHolder> {

    public PaymentReceiptAdapter() {
        super(DIFF_CALLBACK);
    }

    private static final DiffUtil.ItemCallback<OrderChild>
            DIFF_CALLBACK =
            new DiffUtil.ItemCallback<OrderChild>() {

                @Override
                public boolean areItemsTheSame(
                        @NonNull OrderChild oldItem,
                        @NonNull OrderChild newItem
                ) {
                    return oldItem.getId() == newItem.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull OrderChild oldItem, @NonNull OrderChild newItem) {
                    return oldItem.getProductName().equals(newItem.getProductName());
                }
            };

    @NonNull
    @Override
    public ReceiptViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPaymentSuccessProductBinding binding = ItemPaymentSuccessProductBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );

        return new ReceiptViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ReceiptViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static class ReceiptViewHolder extends RecyclerView.ViewHolder {

        private final ItemPaymentSuccessProductBinding binding;

        ReceiptViewHolder(ItemPaymentSuccessProductBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(OrderChild item) {
            binding.tvProductName.setText(item.getProductName());
            binding.tvProductSize.setText(String.valueOf(item.getSelectedQty()) + "X");
            binding.tvProductPrice.setText("$" + CommonUtils.formatTwoDecimal(Double.parseDouble(item.getTotalPrice())));

            Object imageSource = item.getProductImage() != null && !item.getProductImage().trim().isEmpty()
                            ? item.getProductImage()
                            : item.getProductImage();

            Glide.with(binding.ivProduct)
                    .load(imageSource)
                    .placeholder(R.drawable.ic_launcher_foreground)
                    .error(R.drawable.ic_launcher_foreground)
                    .into(binding.ivProduct);
        }
    }
}
