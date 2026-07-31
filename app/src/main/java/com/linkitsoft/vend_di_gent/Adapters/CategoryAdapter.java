package com.linkitsoft.vend_di_gent.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.linkitsoft.vend_di_gent.DbModels.CategoryDbModel;
import com.linkitsoft.vend_di_gent.R;
import com.linkitsoft.vend_di_gent.Singleton.TemplateManager;
import com.bumptech.glide.Glide;
import static com.linkitsoft.vend_di_gent.Constants.WebServiceConstants.BASE_URL;

import java.util.ArrayList;
import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ProductViewHolder> {

    private final List<CategoryDbModel> categoryList = new ArrayList<>();
    OnProductClickListener onProductClickListener;

    public CategoryAdapter(List<CategoryDbModel> productList) {
        setProducts(productList);
    }

    public void setProducts(List<CategoryDbModel> products) {
        categoryList.clear();
        if (products != null) {
            categoryList.addAll(products);
        }
        notifyDataSetChanged();
    }

    public void setOnProductClickListener(OnProductClickListener listener) {
        this.onProductClickListener = listener;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.rv_category, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        CategoryDbModel product = categoryList.get(position);
        holder.bind(product, onProductClickListener);
    }

    @Override
    public int getItemCount() {
        return categoryList.size();
    }

    public interface OnProductClickListener {
        void onCategoryClick(CategoryDbModel product, int position);
    }

    class ProductViewHolder extends RecyclerView.ViewHolder {

        TextView tvCategoryName;
        ImageView ivCatIcon;
        ConstraintLayout container;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategoryName = itemView.findViewById(R.id.prodNameTxt);
            ivCatIcon = itemView.findViewById(R.id.ivCatIcon);
            container = itemView.findViewById(R.id.container);
        }

        private void bind(CategoryDbModel product, OnProductClickListener listener) {
            if (product == null) return;

            tvCategoryName.setText(product.getName() != null ? product.getName() : "");
            
            // Set icons based on category name or URL
            if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
                String fullUrl = product.getImageUrl().startsWith("http") ? product.getImageUrl() : BASE_URL + product.getImageUrl();
                Glide.with(itemView.getContext())
                        .load(fullUrl)
                        .placeholder(R.drawable.cat_img_1)
                        .into(ivCatIcon);
            } else {
                if (product.getName().equalsIgnoreCase("Snacks")) ivCatIcon.setImageResource(R.drawable.cat_img_1);
                else if (product.getName().equalsIgnoreCase("Drinks")) ivCatIcon.setImageResource(R.drawable.cat_img_2);
                else if (product.getName().equalsIgnoreCase("Sandwiches")) ivCatIcon.setImageResource(R.drawable.cat_img_3);
                else ivCatIcon.setImageResource(R.drawable.cat_img_4);
            }

            container.setSelected(product.isSelected());

            TemplateManager tm = TemplateManager.getInstance();
            if (product.isSelected()) {
                if (tm.isOption2()) {
                    container.setBackgroundResource(R.drawable.bg_category_v2);
                    container.setSelected(true);
                    tvCategoryName.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.white));
                } else {
                    // V1 Work Commented Out
                    /*
                    container.setBackgroundResource(R.drawable.bg_tap_button_opt3);
                    tvCategoryName.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.white));
                    */
                }

            } else {
                if (tm.isOption2()) {
                    container.setBackgroundResource(R.drawable.bg_category_v2);
                    container.setSelected(false);
                    tvCategoryName.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.app_logo));
                } else {
                    // V1 Work Commented Out
                    /*
                    container.setBackgroundResource(R.drawable.tray_count_button_style);
                    tvCategoryName.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.cart_tax_total_color));
                    */
                }
            }

            container.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (listener != null && position != RecyclerView.NO_POSITION) {
                    for (CategoryDbModel cat : categoryList) {
                        cat.setSelected(false);
                    }
                    product.setSelected(true);
                    listener.onCategoryClick(product, position);
                    notifyDataSetChanged();
                }
            });
        }
    }
}
