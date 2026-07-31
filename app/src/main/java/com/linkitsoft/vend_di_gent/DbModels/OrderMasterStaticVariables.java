package com.linkitsoft.vend_di_gent.DbModels;

public class OrderMasterStaticVariables {

    static double subTotalAmt = 0.0;
    static double totalTaxAmt = 0.0;
    static double taxAppliedAmt = 0.0;
    static Double tipAmount = 0.00;
    static String orderID;
    static String orderMasterId = "";
    static String orderChildId = "";
    static String checkoutTime = "";
    static String checkoutDate = "";
    static boolean isSurvey = false;
    static boolean directBuy = false;

    //**********1= all dispense, 2 all failed, 3 partial dispense**********
    static int dispenseStatus = 0;

    public static boolean isDirectBuy() {
        return directBuy;
    }

    public static void setDirectBuy(boolean directBuy) {
        OrderMasterStaticVariables.directBuy = directBuy;
    }

    public static String getCheckoutTime() {
        return checkoutTime;
    }

    public static void setCheckoutTime(String checkoutTime) {
        OrderMasterStaticVariables.checkoutTime = checkoutTime;
    }

    public static String getCheckoutDate() {
        return checkoutDate;
    }

    public static void setCheckoutDate(String checkoutDate) {
        OrderMasterStaticVariables.checkoutDate = checkoutDate;
    }

    public static double getTaxAppliedAmt() {
        return taxAppliedAmt;
    }

    public static void setTaxAppliedAmt(double taxAppliedAmt) {
        OrderMasterStaticVariables.taxAppliedAmt = taxAppliedAmt;
    }

    public static Double getTipAmount() {
        return tipAmount;
    }

    public static void setTipAmount(Double tipAmount) {
        OrderMasterStaticVariables.tipAmount = tipAmount;
    }

    public static double getSubTotalAmt() {
        return subTotalAmt;
    }

    public static void setSubTotalAmt(double subTotalAmt) {
        OrderMasterStaticVariables.subTotalAmt = subTotalAmt;
    }

    public static double getTotalTaxAmt() {
        return totalTaxAmt;
    }

    public static void setTotalTaxAmt(double totalTaxAmt) {
        OrderMasterStaticVariables.totalTaxAmt = totalTaxAmt;
    }


    static int totalItems = 0;
    static double totalAmount = 0.0;

    public static int getTotalItems() {
        return totalItems;
    }

    public static void setTotalItems(int totalItems) {
        OrderMasterStaticVariables.totalItems = totalItems;
    }

    public static double getTotalAmount() {
        return totalAmount;
    }

    public static void setTotalAmount(double totalAmount) {
        OrderMasterStaticVariables.totalAmount = totalAmount;
    }

    public static String getOrderID() {
        return orderID;
    }

    public static void setOrderID(String orderID) {
        OrderMasterStaticVariables.orderID = orderID;
    }

    public static String getOrderMasterId() {
        return orderMasterId;
    }

    public static void setOrderMasterId(String orderMasterId) {
        OrderMasterStaticVariables.orderMasterId = orderMasterId;
    }

    public static String getOrderChildId() {
        return orderChildId;
    }

    public static void setOrderChildId(String orderChildId) {
        OrderMasterStaticVariables.orderChildId = orderChildId;
    }

    public static boolean getIsSurvey() {
        return isSurvey;
    }

    public static void setIsSurvey(boolean isSurvey) {
        OrderMasterStaticVariables.isSurvey = isSurvey;
    }

    public static int getDispenseStatus() {
        return dispenseStatus;
    }

    public static void setDispenseStatus(int dispenseStatus) {
        OrderMasterStaticVariables.dispenseStatus = dispenseStatus;
    }

    public static void resetOrderMaster() {
        subTotalAmt = 0.0;
        totalTaxAmt = 0.0;
        taxAppliedAmt = 0.0;
        orderMasterId = "";
        isSurvey = false;
        directBuy = false;
        dispenseStatus = 0;
    }

}
