package com.linkitsoft.vend_di_gent.DbModels;

import java.util.ArrayList;
import java.util.List;

public class OrderMaster {

    String id, dateTimeIso, creationDate, creationTime, transactionId, paymentId, paymentType, createdUpdatedAtISO;
    double subTotalAmount = 0.0, taxAmount = 0.0, taxPerc = 0.0, totalAmount = 0.0;
    int totalQty = 0;
    String invoiceNo;
    List<OrderChild> orderChildList = new ArrayList<>();
    double discountAmount = 0.0;
    double discountPercentage = 0.0;
    int syncStatus = 0; // 0 = Synced, 1 = Pending

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDateTimeIso() {
        return dateTimeIso;
    }

    public void setDateTimeIso(String dateTimeIso) {
        this.dateTimeIso = dateTimeIso;
    }

    public String getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(String creationDate) {
        this.creationDate = creationDate;
    }

    public String getCreationTime() {
        return creationTime;
    }

    public void setCreationTime(String creationTime) {
        this.creationTime = creationTime;
    }

    public double getSubTotalAmount() {
        return subTotalAmount;
    }

    public void setSubTotalAmount(double subTotalAmount) {
        this.subTotalAmount = subTotalAmount;
    }

    public double getTaxAmount() {
        return taxAmount;
    }

    public void setTaxAmount(double taxAmount) {
        this.taxAmount = taxAmount;
    }

    public double getTaxPerc() {
        return taxPerc;
    }

    public void setTaxPerc(double taxPerc) {
        this.taxPerc = taxPerc;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public List<OrderChild> getOrderChildList() {
        return orderChildList;
    }

    public void setOrderChildList(List<OrderChild> orderChildList) {
        this.orderChildList = orderChildList;
    }

    public int getTotalQty() {
        return totalQty;
    }

    public void setTotalQty(int totalQty) {
        this.totalQty = totalQty;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public String getPaymentType() {
        return paymentType;
    }

    public void setPaymentType(String paymentType) {
        this.paymentType = paymentType;
    }

    public String getCreatedUpdatedAtISO() {
        return createdUpdatedAtISO;
    }

    public void setCreatedUpdatedAtISO(String createdUpdatedAtISO) {
        this.createdUpdatedAtISO = createdUpdatedAtISO;
    }

    public String getInvoiceNo() {
        return invoiceNo;
    }

    public void setInvoiceNo(String invoiceNo) {
        this.invoiceNo = invoiceNo;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(double discountAmount) {
        this.discountAmount = discountAmount;
    }

    public double getDiscountPercentage() {
        return discountPercentage;
    }

    public void setDiscountPercentage(double discountPercentage) {
        this.discountPercentage = discountPercentage;
    }

    public int getSyncStatus() {
        return syncStatus;
    }

    public void setSyncStatus(int syncStatus) {
        this.syncStatus = syncStatus;
    }

    public void calculateValues() {
        double subTotal = 0.0, totalAmount = 0.0, totalTaxAppliedAmt = 0.0;
        int totalQty = 0;
        double totalDiscount = 0.00;

        for (OrderChild orderChild : orderChildList) {
            try {
                double childTotal = Double.parseDouble(orderChild.getTotalPrice());
                double childSellingPrice = Double.parseDouble(orderChild.getProductSellingPrice());
                
                totalQty += orderChild.getSelectedQty();
                subTotal += (orderChild.getSelectedQty() * childSellingPrice);
                totalAmount += childTotal;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // Apply discount if any (currently 0 based on user request to just manage prices)
        if (discountPercentage > 0) {
            totalDiscount = (subTotal * discountPercentage) / 100;
        } else {
            totalDiscount = discountAmount;
        }
        
        totalAmount = totalAmount - totalDiscount;

        setTotalQty(totalQty);
        setSubTotalAmount(subTotal);
        setTaxAmount(totalTaxAppliedAmt);
        setTotalAmount(totalAmount);
        setDiscountAmount(totalDiscount);

        OrderMasterStaticVariables.setSubTotalAmt(subTotal);
        OrderMasterStaticVariables.setTotalItems(totalQty);
        OrderMasterStaticVariables.setTotalAmount(totalAmount);
    }

}
