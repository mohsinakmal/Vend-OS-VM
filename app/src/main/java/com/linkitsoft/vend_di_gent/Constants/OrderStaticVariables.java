package com.linkitsoft.vend_di_gent.Constants;

public class OrderStaticVariables {
    public static String orderMasterId = null;
    public static String orderChildId = null;
    public static Double totalPrice = 0.00;
    public static int totalQty = 0;
    public static int childCount = 0;
    public static int isRegUser = 0;
    public static int userType = 0;
    public static int orderType = 0;
    public static String customerId = "";
    public static String customerName = "";
    public static boolean splitPayment = false;
    public static int tableNo = 0;


    public static String getOrderMasterId() {
        return orderMasterId;
    }

    public static void setOrderMasterId(String orderMasterId) {
        OrderStaticVariables.orderMasterId = orderMasterId;
    }

    public static String getOrderChildId() {
        return orderChildId;
    }

    public static void setOrderChildId(String orderChildId) {
        OrderStaticVariables.orderChildId = orderChildId;
    }

    public static Double getTotalPrice() {
        return totalPrice;
    }

    public static void setTotalPrice(Double totalPrice) {
        OrderStaticVariables.totalPrice = totalPrice;
    }

    public static int getTotalQty() {
        return totalQty;
    }

    public static void setTotalQty(int totalQty) {
        OrderStaticVariables.totalQty = totalQty;
    }

    public static int getChildCount() {
        return childCount;
    }

    public static void setChildCount(int childCount) {
        OrderStaticVariables.childCount = childCount;
    }

    public static int getIsRegUser() {
        return isRegUser;
    }

    public static void setIsRegUser(int isRegUser) {
        OrderStaticVariables.isRegUser = isRegUser;
    }

    public static int getUserType() {
        return userType;
    }

    public static void setUserType(int userType) {
        OrderStaticVariables.userType = userType;
    }

    public static int getOrderType() {
        return orderType;
    }

    public static void setOrderType(int orderType) {
        OrderStaticVariables.orderType = orderType;
    }

    public static String getCustomerId() {
        return customerId;
    }

    public static void setCustomerId(String customerId) {
        OrderStaticVariables.customerId = customerId;
    }

    public static String getCustomerName() {
        return customerName;
    }

    public static void setCustomerName(String customerName) {
        OrderStaticVariables.customerName = customerName;
    }

    public static int getTableNo() {
        return tableNo;
    }

    public static void setTableNo(int tableNo) {
        OrderStaticVariables.tableNo = tableNo;
    }

    public static boolean isSplitPayment() {
        return splitPayment;
    }

    public static void setSplitPayment(boolean splitPayment) {
        OrderStaticVariables.splitPayment = splitPayment;
    }

    public static void resetValues(){
        orderMasterId = null;
        orderChildId = null;
        totalQty = 0;
        totalPrice = 0.00;
        isRegUser = 0;
        userType = 0;
        tableNo = 0;
        splitPayment = false;
    }
}
