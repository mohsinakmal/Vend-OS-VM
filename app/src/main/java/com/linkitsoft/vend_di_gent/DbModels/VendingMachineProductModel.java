package com.linkitsoft.vend_di_gent.DbModels;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class VendingMachineProductModel {

    String id;
    String machineId;
    String productId;
    String categoryId;

    String planogramId;
    String planogramTrayId;

    String name;
    String description;
    String imageUrl;
    int image;

    /*
     * Store monetary value in the smallest currency unit.
     *
     * Example:
     * $10.99 = 1099
     */
    Double price;

    int quantity;
    int trayNumber;
    int laneStartNumber;
    int laneEndNumber;

    /*
     * Unix timestamp in milliseconds or ISO 8601 date string.
     * Nullable when the product has no expiry date.
     */
    String expiryDate;

    boolean outOfStock;
    boolean active;
    boolean deleted;
    boolean isFeatured;
    String laneIdentifier;

    String createdAt;
    String updatedAt;

    public VendingMachineProductModel() {
    }

    public VendingMachineProductModel(String id, String machineId, String productId, String categoryId, String planogramId, String planogramTrayId, String productName, String productDescription,
            String productImageUrl, Double priceMinor, int quantity, int trayNumber, int laneStartNumber, int laneEndNumber, String expiryDate, boolean outOfStock, boolean active, boolean deleted,
            boolean isFeature, String laneIdentifier, String createdAt, String updatedAt) {
        this.id = id;
        this.machineId = machineId;
        this.productId = productId;
        this.categoryId = categoryId;
        this.planogramId = planogramId;
        this.planogramTrayId = planogramTrayId;
        this.name = productName;
        this.description = productDescription;
        this.imageUrl = productImageUrl;
        this.price = priceMinor;
        this.quantity = quantity;
        this.trayNumber = trayNumber;
        this.laneStartNumber = laneStartNumber;
        this.laneEndNumber = laneEndNumber;
        this.expiryDate = expiryDate;
        this.outOfStock = outOfStock;
        this.active = active;
        this.deleted = deleted;
        this.isFeatured = isFeature;
        this.laneIdentifier = laneIdentifier;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public VendingMachineProductModel(String name, String desc, Double price, int image) {
        this.name = name;
        this.description = desc;
        this.price = price;
        this.image = image;
    }

    public int getImage() {
        return image;
    }

    public void setImage(int image) {
        this.image = image;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public boolean isFeatured() {
        return isFeatured;
    }

    public void setFeatured(boolean featured) {
        isFeatured = featured;
    }

    public String getLaneIdentifier() {
        return laneIdentifier;
    }

    public void setLaneIdentifier(String laneIdentifier) {
        this.laneIdentifier = laneIdentifier;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getMachineId() {
        return machineId;
    }

    public void setMachineId(String machineId) {
        this.machineId = machineId;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }

    public String getPlanogramId() {
        return planogramId;
    }

    public void setPlanogramId(String planogramId) {
        this.planogramId = planogramId;
    }

    public String getPlanogramTrayId() {
        return planogramTrayId;
    }

    public void setPlanogramTrayId(String planogramTrayId) {
        this.planogramTrayId = planogramTrayId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }


    public void setPriceMinor(Double price) {
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getTrayNumber() {
        return trayNumber;
    }

    public void setTrayNumber(int trayNumber) {
        this.trayNumber = trayNumber;
    }

    public int getLaneStartNumber() {
        return laneStartNumber;
    }

    public void setLaneStartNumber(int laneStartNumber) {
        this.laneStartNumber = laneStartNumber;
    }

    public int getLaneEndNumber() {
        return laneEndNumber;
    }

    public void setLaneEndNumber(int laneEndNumber) {
        this.laneEndNumber = laneEndNumber;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(String expiryDate) {
        this.expiryDate = expiryDate;
    }

    public boolean isOutOfStock() {
        return outOfStock;
    }

    public void setOutOfStock(boolean outOfStock) {
        this.outOfStock = outOfStock;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public boolean hasStock() {
        return quantity > 0 && !outOfStock;
    }

    public boolean isExpired() {
        if (expiryDate == null || expiryDate.isEmpty()) {
            return false;
        }
        try {
            // Try parsing as numeric timestamp first
            long timestamp = Long.parseLong(expiryDate);
            return timestamp > 0 && timestamp < System.currentTimeMillis();
        } catch (NumberFormatException e) {
            // Try parsing as ISO date string
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US);
                Date date = sdf.parse(expiryDate);
                return date != null && date.getTime() < System.currentTimeMillis();
            } catch (Exception ex) {
                return false;
            }
        }
    }

    public boolean isAvailable() {
        return active &&
                !deleted &&
                hasStock() &&
                !isExpired();
    }

    @Override
    public String toString() {
        return "VendingMachineProductModel{" +
                "id='" + id + '\'' +
                ", machineId='" + machineId + '\'' +
                ", productId='" + productId + '\'' +
                ", categoryId='" + categoryId + '\'' +
                ", planogramId='" + planogramId + '\'' +
                ", planogramTrayId='" + planogramTrayId + '\'' +
                ", productName='" + name + '\'' +
                ", productDescription='" + description + '\'' +
                ", productImageUrl='" + imageUrl + '\'' +
                ", priceMinor=" + price +
                ", quantity=" + quantity +
                ", trayNumber=" + trayNumber +
                ", laneStartNumber=" + laneStartNumber +
                ", laneEndNumber=" + laneEndNumber +
                ", expiryDate=" + expiryDate +
                ", outOfStock=" + outOfStock +
                ", active=" + active +
                ", deleted=" + deleted +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
