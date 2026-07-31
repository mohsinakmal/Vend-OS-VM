package com.linkitsoft.vend_di_gent.DbModels;

public class OrderChild {
    String id;
    String orderMasterId;
    String productId;
    String productName;
    String productImage;
    String productSellingPrice;
    String productDiscountedPrice;
    String productBuyingPrice;
    String productDescription;
    int productQty;
    boolean isFreeProduct;
    int freeProductQuantity;
    int totalSelectionQty;
    int selectedQty;
    String totalPrice = "";
    String totalTaxAppliedAmt = "";
    int lane;
    int totalSelectionAllowed = 0;
    int DispenseStatus = 0;
    String productSubTitle = "";
    boolean isFeature;
    String laneIdentifier = "";
    int trayNumber;
    int laneStartNumber;
    int laneEndNumber;
    int totalQty;

    public OrderChild() {
    }

    public int getTotalQty() {
        return totalQty;
    }

    public void setTotalQty(int totalQty) {
        this.totalQty = totalQty;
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

    public boolean isFeature() {
        return isFeature;
    }

    public void setFeature(boolean feature) {
        isFeature = feature;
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

    public String getOrderMasterId() {
        return orderMasterId;
    }

    public void setOrderMasterId(String orderMasterId) {
        this.orderMasterId = orderMasterId;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getProductImage() {
        return productImage;
    }

    public void setProductImage(String productImage) {
        this.productImage = productImage;
    }

    public String getProductSellingPrice() {
        return productSellingPrice;
    }

    public void setProductSellingPrice(String productSellingPrice) {
        this.productSellingPrice = productSellingPrice;
    }

    public String getProductDescription() {
        return productDescription;
    }

    public void setProductDescription(String productDescription) {
        this.productDescription = productDescription;
    }

    public boolean isFreeProduct() {
        return isFreeProduct;
    }

    public void setFreeProduct(boolean freeProduct) {
        isFreeProduct = freeProduct;
    }

    public int getFreeProductQuantity() {
        return freeProductQuantity;
    }

    public void setFreeProductQuantity(int freeProductQuantity) {
        this.freeProductQuantity = freeProductQuantity;
    }

    public int getTotalSelectionQty() {
        return totalSelectionQty;
    }

    public void setTotalSelectionQty(int totalSelectionQty) {
        this.totalSelectionQty = totalSelectionQty;
    }

    public int getSelectedQty() {
        return selectedQty;
    }

    public void setSelectedQty(int selectedQty) {
        this.selectedQty = selectedQty;
    }

    public String getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(String totalPrice) {
        this.totalPrice = totalPrice;
    }

    public String getTotalTaxAppliedAmt() {
        return totalTaxAppliedAmt;
    }

    public void setTotalTaxAppliedAmt(String totalTaxAppliedAmt) {
        this.totalTaxAppliedAmt = totalTaxAppliedAmt;
    }

    public int getProductQty() {
        return productQty;
    }

    public void setProductQty(int productQty) {
        this.productQty = productQty;
    }

    public int getLane() {
        return lane;
    }

    public void setLane(int lane) {
        this.lane = lane;
    }

    public int getDispenseStatus() {
        return DispenseStatus;
    }

    public void setDispenseStatus(int dispenseStatus) {
        DispenseStatus = dispenseStatus;
    }

    public String getProductBuyingPrice() {
        return productBuyingPrice;
    }

    public void setProductBuyingPrice(String productBuyingPrice) {
        this.productBuyingPrice = productBuyingPrice;
    }

    public String getProductDiscountedPrice() {
        return productDiscountedPrice;
    }

    public void setProductDiscountedPrice(String productDiscountedPrice) {
        this.productDiscountedPrice = productDiscountedPrice;
    }

    public int getTotalSelectionAllowed() {
        return totalSelectionAllowed;
    }

    public void setTotalSelectionAllowed(int totalSelectionAllowed) {
        this.totalSelectionAllowed = totalSelectionAllowed;
    }

    public String getProductSubTitle() {
        return productSubTitle;
    }

    public void setProductSubTitle(String productSubTitle) {
        this.productSubTitle = productSubTitle;
    }


    public void calculateValues(){
        try {
            double sellingPrice = Double.parseDouble(productSellingPrice);
            double totalPriceVal = sellingPrice * selectedQty;
            this.totalPrice = String.valueOf(totalPriceVal);
            this.setTotalTaxAppliedAmt("0");
        } catch (Exception e) {
            this.totalPrice = "0.0";
            this.setTotalTaxAppliedAmt("0");
        }
    }

}
