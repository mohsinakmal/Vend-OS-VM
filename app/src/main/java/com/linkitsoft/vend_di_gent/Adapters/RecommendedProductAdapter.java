package com.linkitsoft.vend_di_gent.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.linkitsoft.vend_di_gent.DbModels.VendingMachineProductModel;
import com.linkitsoft.vend_di_gent.Helper.CommonUtils;
import com.linkitsoft.vend_di_gent.R;

import java.util.List;

public class RecommendedProductAdapter extends RecyclerView.Adapter<RecommendedProductAdapter.ProductViewHolder> {

    List<VendingMachineProductModel> products;
    OnRecommendedProductListener listener;

    private int selectedPosition = RecyclerView.NO_POSITION;

    public RecommendedProductAdapter(List<VendingMachineProductModel> products) {
        this.products = products;
    }

    public void setOnRecommendedProductListener(OnRecommendedProductListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.rv_recommended_product_item, parent, false);

        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        VendingMachineProductModel product = products.get(position);

        holder.tvProductName.setText(product.getName());
        holder.tvProductSize.setText(product.getDescription() + "");

        holder.tvProductPrice.setText("$ " + CommonUtils.formatTwoDecimal(product.getPrice()));

        holder.ivProductImage.setImageResource(product.getImage());

        boolean selected = position == selectedPosition;

        holder.cvRecommendedProduct.setStrokeColor(ContextCompat.getColor(holder.itemView.getContext(), selected
                ? R.color.app_logo : R.color.grey_ee));

        holder.cvRecommendedProduct.setStrokeWidth(selected ? 2 : 1);

        holder.btnAdd.setText(selected ? "Added" : "+ Add");

        holder.itemView.setOnClickListener(v ->
                selectProduct(holder)
        );

        holder.btnAdd.setOnClickListener(v -> {
            selectProduct(holder);

            int adapterPosition =
                    holder.getBindingAdapterPosition();

            if (adapterPosition == RecyclerView.NO_POSITION) {
                return;
            }

            if (listener != null) {
                listener.onAddProduct(products.get(adapterPosition), adapterPosition);
            }
        });
    }

    private void selectProduct(ProductViewHolder holder) {
        int newPosition = holder.getBindingAdapterPosition();

        if (newPosition == RecyclerView.NO_POSITION) {
            return;
        }

        int oldPosition = selectedPosition;
        selectedPosition = newPosition;

        if (oldPosition != RecyclerView.NO_POSITION) {
            notifyItemChanged(oldPosition);
        }

        notifyItemChanged(selectedPosition);
    }

    @Override
    public int getItemCount() {
        return products == null ? 0 : products.size();
    }

    public interface OnRecommendedProductListener {
        void onAddProduct(VendingMachineProductModel product, int position);
    }

    static class ProductViewHolder
            extends RecyclerView.ViewHolder {

        MaterialCardView cvRecommendedProduct;
        ImageView ivProductImage;
        TextView tvProductName;
        TextView tvProductSize;
        TextView tvProductPrice;
        MaterialButton btnAdd;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);

            cvRecommendedProduct = itemView.findViewById(R.id.cvRecommendedProduct);
            ivProductImage = itemView.findViewById(R.id.ivProductImage);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvProductSize = itemView.findViewById(R.id.tvProductSize);
            tvProductPrice = itemView.findViewById(R.id.tvProductPrice);
            btnAdd = itemView.findViewById(R.id.btnAdd);
        }
    }
}