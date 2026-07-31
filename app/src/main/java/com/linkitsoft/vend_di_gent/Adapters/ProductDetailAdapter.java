package com.linkitsoft.vend_di_gent.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.linkitsoft.vend_di_gent.DbModels.VendingMachineProductModel;
import com.linkitsoft.vend_di_gent.Helper.CommonUtils;
import com.linkitsoft.vend_di_gent.R;
import com.linkitsoft.vend_di_gent.Singleton.TemplateManager;
import com.bumptech.glide.Glide;

import static com.linkitsoft.vend_di_gent.Constants.WebServiceConstants.BASE_URL;

import java.util.ArrayList;
import java.util.List;
import android.widget.Toast;

public class ProductDetailAdapter extends RecyclerView.Adapter<ProductDetailAdapter.ProductViewHolder> {

    private final List<VendingMachineProductModel> productList = new ArrayList<>();
    private OnProductActionListener actionListener;
    private OnProductClickListener clickListener;

    public interface OnProductActionListener {
        void onAddToCart(VendingMachineProductModel product, ImageView sourceView);
        void onUpdateQty(VendingMachineProductModel product, int newQty);
        int getProductQty(String productId);
    }

    public interface OnProductClickListener {
        void onProductClick(VendingMachineProductModel product, int position);
    }

    public ProductDetailAdapter(List<VendingMachineProductModel> productList) {
        setProducts(productList);
    }

    public void setProducts(List<VendingMachineProductModel> products) {
        productList.clear();
        if (products != null) {
            productList.addAll(products);
        }
        notifyDataSetChanged();
    }

    public void setOnProductActionListener(OnProductActionListener listener) {
        this.actionListener = listener;
    }

    public void setOnProductClickListener(OnProductClickListener listener) {
        this.clickListener = listener;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layout = TemplateManager.getInstance().isOption2() ? R.layout.rv_product_item_v2 : 0; // V1 Work Commented Out (R.layout.rv_product_item)
        View view = LayoutInflater.from(parent.getContext()).inflate(layout, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        VendingMachineProductModel product = productList.get(position);
        holder.bind(product);
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    class ProductViewHolder extends RecyclerView.ViewHolder {

        ImageView imgProduct;
        TextView tvProductName, tvProductDesc, tvProductPrice, qtyTxt, btnAdd;
        View llQtyControls, decrementImg, incrementImg;
        MaterialCardView mainCv;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            imgProduct = itemView.findViewById(R.id.prodImg);
            tvProductName = itemView.findViewById(R.id.prodNameTxt);
            tvProductDesc = itemView.findViewById(R.id.prodDescTxt);
            tvProductPrice = itemView.findViewById(R.id.prodPriceTxt);
            mainCv = itemView.findViewById(R.id.mainCv);
            incrementImg = itemView.findViewById(R.id.incrementImg);
            decrementImg = itemView.findViewById(R.id.decrementImg);
            qtyTxt = itemView.findViewById(R.id.qtyTxt);
            btnAdd = itemView.findViewById(R.id.btnAdd);
            llQtyControls = itemView.findViewById(R.id.llQtyControls);
        }

        private void bind(VendingMachineProductModel product) {
            if (product == null) return;

            tvProductName.setText(product.getName() != null ? product.getName() : "");
            if (tvProductDesc != null) {
                tvProductDesc.setText(product.getDescription() != null ? product.getDescription() : "");
            }

            boolean isOption2 = TemplateManager.getInstance().isOption2();
            String currencyPrefix = isOption2 ? "$ " : "$ ";
            tvProductPrice.setText(currencyPrefix + CommonUtils.formatTwoDecimal(product.getPrice()));

            if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
                String fullUrl = product.getImageUrl().startsWith("http") ? product.getImageUrl() : BASE_URL + product.getImageUrl();
                Glide.with(itemView.getContext()).load(fullUrl).placeholder(R.drawable.yum_prod).into(imgProduct);
            } else {
                imgProduct.setImageResource(R.drawable.yum_prod);
            }

            int currentQty = actionListener != null ? actionListener.getProductQty(product.getProductId()) : 0;

            if (isOption2) {
                mainCv.setSelected(currentQty > 0);
                if (btnAdd != null) btnAdd.setVisibility(currentQty > 0 ? View.GONE : View.VISIBLE);
                if (llQtyControls != null) llQtyControls.setVisibility(currentQty > 0 ? View.VISIBLE : View.GONE);
                if (qtyTxt != null) qtyTxt.setText(String.valueOf(currentQty));
                
                if (btnAdd != null) {
                    btnAdd.setOnClickListener(v -> {
                        if (actionListener != null) actionListener.onAddToCart(product, imgProduct);
                        notifyItemChanged(getBindingAdapterPosition());
                    });
                }
                if (incrementImg != null) {
                    incrementImg.setOnClickListener(v -> {
                        if (currentQty >= product.getQuantity()) {
                            Toast.makeText(itemView.getContext(), "Stock limit reached", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        if (actionListener != null) actionListener.onUpdateQty(product, currentQty + 1);
                        notifyItemChanged(getBindingAdapterPosition());
                    });
                }
                if (decrementImg != null) {
                    decrementImg.setOnClickListener(v -> {
                        if (currentQty > 0 && actionListener != null) {
                            actionListener.onUpdateQty(product, currentQty - 1);
                            notifyItemChanged(getBindingAdapterPosition());
                        }
                    });
                }
            } else {
                // V1 Work Commented Out
                /*
                if (incrementImg instanceof ImageView) {
                    if (product.getQuantity() > 0) {
                        ((ImageView) incrementImg).setImageResource(R.drawable.product_selected_v2);
                    } else {
                        ((ImageView) incrementImg).setImageResource(R.drawable.ic_plus_product);
                    }
                }

                incrementImg.setOnClickListener(v -> {
                    if (actionListener != null) {
                        if (currentQty == 0) {
                            if (product.getQuantity() <= 0) {
                                Toast.makeText(itemView.getContext(), "Out of stock", Toast.LENGTH_SHORT).show();
                                return;
                            }
                            actionListener.onAddToCart(product, imgProduct);
                        } else {
                            if (currentQty >= product.getQuantity()) {
                                Toast.makeText(itemView.getContext(), "Stock limit reached", Toast.LENGTH_SHORT).show();
                                return;
                            }
                            actionListener.onUpdateQty(product, 0);
                        }
                        notifyItemChanged(getBindingAdapterPosition());
                    }
                });
                */
            }

            itemView.setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onProductClick(product, getBindingAdapterPosition());
                }
            });
        }
    }
}
