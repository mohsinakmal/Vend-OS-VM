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

import java.util.List;

public class DispenseSummaryAdapter extends RecyclerView.Adapter<DispenseSummaryAdapter.ViewHolder> {

    private final List<OrderChild> items;

    public DispenseSummaryAdapter(List<OrderChild> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.rv_dispense_summary_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        OrderChild item = items.get(position);
        holder.tvName.setText(item.getProductName());
        holder.tvDesc.setText(item.getProductSubTitle());
        
        double price = 0;
        try {
            price = Double.parseDouble(item.getTotalPrice());
        } catch (Exception ignored) {}
        
        holder.tvPrice.setText("$ " + CommonUtils.formatTwoDecimal(price));

        if (item.getProductImage() != null && !item.getProductImage().isEmpty()) {
            String url = item.getProductImage().startsWith("http") ? item.getProductImage() : WebServiceConstants.BASE_URL + item.getProductImage();
            Glide.with(holder.itemView.getContext()).load(url).placeholder(R.drawable.yum_prod).into(holder.ivItem);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivItem;
        TextView tvName, tvDesc, tvPrice;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivItem = itemView.findViewById(R.id.ivItem);
            tvName = itemView.findViewById(R.id.tvItemName);
            tvDesc = itemView.findViewById(R.id.tvItemDesc);
            tvPrice = itemView.findViewById(R.id.tvItemPrice);
        }
    }
}
