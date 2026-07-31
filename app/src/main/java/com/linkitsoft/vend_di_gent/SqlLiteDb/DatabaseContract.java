package com.linkitsoft.vend_di_gent.SqlLiteDb;

public class DatabaseContract {

    private DatabaseContract() {
    }

    public static final String DATABASE_NAME = "vendos_kiosk";
    public static final int DATABASE_VERSION = 10;

    // Common columns
    public static final String COL_ID = "id";
    public static final String COL_IS_ACTIVE = "is_active";
    public static final String COL_IS_DELETED = "is_deleted";
    public static final String COL_CREATED_AT = "created_at";
    public static final String COL_UPDATED_AT = "updated_at";

    public static final class Categories {

        private Categories() {
        }

        public static final String TABLE_NAME = "categories";

        public static final String COL_NAME = "name";
        public static final String COL_DESCRIPTION = "description";
        public static final String COL_IMAGE_URL = "image_url";

        public static final String CREATE_TABLE =
                "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " (" +
                        COL_ID + " TEXT PRIMARY KEY, " +
                        COL_NAME + " TEXT, " +
                        COL_DESCRIPTION + " TEXT, " +
                        COL_IMAGE_URL + " TEXT, " +
                        COL_IS_ACTIVE + " INTEGER, " +
                        COL_IS_DELETED + " INTEGER, " +
                        COL_CREATED_AT + " TEXT, " +
                        COL_UPDATED_AT + " TEXT" +
                        ")";

    }

    public static final class VendingMachineProducts {

        private VendingMachineProducts() {
        }

        public static final String TABLE_NAME = "vending_machine_products";

        public static final String COL_MACHINE_ID = "machine_id";
        public static final String COL_PRODUCT_ID = "product_id";
        public static final String COL_CATEGORY_ID = "category_id";
        public static final String COL_PLANOGRAM_ID = "planogram_id";
        public static final String COL_PLANOGRAM_TRAY_ID = "planogram_tray_id";

        public static final String COL_PRODUCT_NAME = "product_name";
        public static final String COL_PRODUCT_DESCRIPTION = "product_description";
        public static final String COL_PRODUCT_IMAGE_URL = "product_image_url";

        public static final String COL_PRICE_MINOR = "price_minor";

        public static final String COL_QUANTITY = "quantity";
        public static final String COL_TRAY_NUMBER = "tray_number";
        public static final String COL_LANE_START_NUMBER = "lane_start_number";
        public static final String COL_LANE_END_NUMBER = "lane_end_number";
        public static final String COL_EXPIRY_DATE = "expiry_date";
        public static final String COL_IS_OUT_OF_STOCK = "is_out_of_stock";
        public static final String COL_IS_FEATURE = "is_feature";
        public static final String COL_LANE_IDENTIFIER = "lane_identifier";

        public static final String CREATE_TABLE =
                "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " (" +
                        COL_ID + " TEXT PRIMARY KEY, " +
                        COL_MACHINE_ID + " TEXT, " +
                        COL_PRODUCT_ID + " TEXT, " +
                        COL_CATEGORY_ID + " TEXT, " +
                        COL_PLANOGRAM_ID + " TEXT, " +
                        COL_PLANOGRAM_TRAY_ID + " TEXT, " +
                        COL_PRODUCT_NAME + " TEXT, " +
                        COL_PRODUCT_DESCRIPTION + " TEXT, " +
                        COL_PRODUCT_IMAGE_URL + " TEXT, " +
                        COL_PRICE_MINOR + " DOUBLE, " +
                        COL_QUANTITY + " INTEGER, " +
                        COL_TRAY_NUMBER + " INTEGER, " +
                        COL_LANE_START_NUMBER + " INTEGER, " +
                        COL_LANE_END_NUMBER + " INTEGER, " +
                        COL_EXPIRY_DATE + " TEXT, " +
                        COL_IS_OUT_OF_STOCK + " INTEGER, " +
                        COL_IS_FEATURE + " INTEGER, " +
                        COL_LANE_IDENTIFIER + " TEXT, " +
                        COL_IS_ACTIVE + " INTEGER, " +
                        COL_IS_DELETED + " INTEGER, " +
                        COL_CREATED_AT + " TEXT, " +
                        COL_UPDATED_AT + " TEXT" +
                        ")";

    }

    public static final class OrderMasterTable {

        private OrderMasterTable() {
        }

        public static final String TABLE_NAME = "order_master";

        public static final String COL_ID = "order_master_id";
        public static final String COL_DATE_TIME_ISO = "order_master_date_time_iso";
        public static final String COL_SUB_TOTAL_AMT = "order_master_sub_total_amt";
        public static final String COL_TAX_AMT = "order_master_tax_amt";
        public static final String COL_DISCOUNT_AMT = "order_master_disc_amt";
        public static final String COL_DISCOUNT_PERCENTAGE = "order_master_disc_perc";
        public static final String COL_TAX_PERC = "order_master_tax_perc";
        public static final String COL_TOTAL_AMT = "order_master_total_amt";
        public static final String COL_CREATION_DATE = "order_master_creation_date";
        public static final String COL_CREATION_TIME = "order_master_creation_time";
        public static final String COL_TOTAL_ITEMS = "order_master_total_items";
        public static final String COL_TRANS_ID = "order_master_trans_id";
        public static final String COL_INVOICE_NO = "order_master_invoice_no";
        public static final String COL_PAYMENT_ID = "order_master_payment_id";
        public static final String COL_PAYMENT_TYPE = "order_master_payment_type";
        public static final String COL_SYNC_STATUS = "order_master_sync_status";
        public static final String COL_CREATED_UPDATED_AT_ISO =
                "order_master_created_updated_at_iso";

        public static final String CREATE_TABLE =
                "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " (" +
                        COL_ID + " TEXT PRIMARY KEY, " +
                        COL_DATE_TIME_ISO + " TEXT, " +
                        COL_SUB_TOTAL_AMT + " REAL, " +
                        COL_TAX_AMT + " REAL, " +
                        COL_DISCOUNT_AMT + " REAL, " +
                        COL_DISCOUNT_PERCENTAGE + " REAL, " +
                        COL_TAX_PERC + " REAL, " +
                        COL_TOTAL_AMT + " REAL, " +
                        COL_CREATION_DATE + " TEXT, " +
                        COL_CREATION_TIME + " TEXT, " +
                        COL_TOTAL_ITEMS + " INTEGER, " +
                        COL_TRANS_ID + " TEXT, " +
                        COL_INVOICE_NO + " TEXT, " +
                        COL_PAYMENT_ID + " TEXT, " +
                        COL_PAYMENT_TYPE + " TEXT, " +
                        COL_SYNC_STATUS + " INTEGER DEFAULT 0, " +
                        COL_CREATED_UPDATED_AT_ISO + " TEXT" +
                        ")";
    }

    public static final class OrderChildTable {

        private OrderChildTable() {
        }

        public static final String TABLE_NAME = "order_child";

        public static final String COL_ID = "order_child_id";
        public static final String COL_ORDER_MASTER_ID = "order_child_order_master_id";
        public static final String COL_PRODUCT_ID = "order_child_product_id";
        public static final String COL_PRODUCT_NAME = "order_child_product_name";
        public static final String COL_PRODUCT_SUB_TITLE = "order_child_sub_title";
        public static final String COL_PRODUCT_DESC = "order_child_product_desc";
        public static final String COL_PRODUCT_IMAGE = "order_child_product_image";
        public static final String COL_PRODUCT_SELLING_PRICE = "order_child_product_selling_price";
        public static final String COL_PRODUCT_DISCOUNTED_PRICE = "order_child_product_discounted_price";
        public static final String COL_PRODUCT_BUYING_PRICE = "order_child_product_buying_price";
        public static final String COL_PRODUCT_LANE = "order_child_product_lane";
        public static final String COL_TOTAL_PRICE = "order_child_total_price";
        public static final String COL_TOTAL_TAX_APPLIED_AMT = "order_child_total_tax_applied_amt";
        public static final String COL_PRODUCT_TYPE = "order_child_product_type";
        public static final String COL_PRODUCT_QTY = "order_child_product_qty";
        public static final String COL_PRODUCT_SELECTED_QTY = "order_child_product_selected_qty";
        public static final String COL_PRODUCT_IS_FREE = "order_child_free_product";
        public static final String COL_PRODUCT_FREE_QTY = "order_child_free_product_qty";
        public static final String COL_TOTAL_SELECTION_QTY = "order_child_total_selection_qty";
        public static final String COL_TOTAL_SEL_ALLOWED = "order_child_total_sel_allowed";
        public static final String COL_DISPENSE_STATUS = "order_child_dispense_status";
        public static final String COL_IS_FEATURE = "order_child_is_feature";
        public static final String COL_LANE_IDENTIFIER = "order_child_lane_identifier";
        public static final String COL_TRAY_NUMBER = "order_child_tray_number";
        public static final String COL_LANE_START_NUMBER = "order_child_lane_start_number";
        public static final String COL_LANE_END_NUMBER = "order_child_lane_end_number";
        public static final String COL_TOTAL_QTY = "order_child_total_qty";

        public static final String CREATE_TABLE =
                "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " (" +
                        COL_ID + " TEXT PRIMARY KEY, " +
                        COL_ORDER_MASTER_ID + " TEXT, " +
                        COL_PRODUCT_ID + " TEXT, " +
                        COL_PRODUCT_NAME + " TEXT, " +
                        COL_PRODUCT_SUB_TITLE + " TEXT, " +
                        COL_PRODUCT_DESC + " TEXT, " +
                        COL_PRODUCT_IMAGE + " TEXT, " +
                        COL_PRODUCT_SELLING_PRICE + " TEXT, " +
                        COL_PRODUCT_DISCOUNTED_PRICE + " TEXT, " +
                        COL_PRODUCT_BUYING_PRICE + " TEXT, " +
                        COL_PRODUCT_LANE + " INTEGER, " +
                        COL_TOTAL_PRICE + " TEXT, " +
                        COL_TOTAL_TAX_APPLIED_AMT + " TEXT, " +
                        COL_PRODUCT_TYPE + " TEXT, " +
                        COL_PRODUCT_QTY + " INTEGER, " +
                        COL_PRODUCT_SELECTED_QTY + " INTEGER, " +
                        COL_PRODUCT_IS_FREE + " INTEGER, " +
                        COL_PRODUCT_FREE_QTY + " INTEGER, " +
                        COL_TOTAL_SELECTION_QTY + " INTEGER, " +
                        COL_TOTAL_SEL_ALLOWED + " INTEGER, " +
                        COL_DISPENSE_STATUS + " INTEGER, " +
                        COL_IS_FEATURE + " INTEGER, " +
                        COL_LANE_IDENTIFIER + " TEXT, " +
                        COL_TRAY_NUMBER + " INTEGER, " +
                        COL_LANE_START_NUMBER + " INTEGER, " +
                        COL_LANE_END_NUMBER + " INTEGER, " +
                        COL_TOTAL_QTY + " INTEGER" +
                        ")";
    }

    public static final class Banners {

        private Banners() {
        }

        public static final String TABLE_NAME = "banners";
        public static final String COL_IMAGE_URL = "image_url";

        public static final String CREATE_TABLE =
                "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " (" +
                        COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COL_IMAGE_URL + " TEXT" +
                        ")";
    }


    public static final class Advertisement {

        private Advertisement() {
        }

        public static final String TABLE_NAME = "advertisement";
        public static final String COL_AUTO_ID = "advertisement_auto_id";
        public static final String COL_ADVERTISEMENT_ID = "advertisement_id";
        public static final String COL_ADVERTISEMENT_IMAGE_URL = "advertisement_file_url";
        public static final String COL_ADVERTISEMENT_FILE_TYPE = "advertisement_file_type";
        public static final String COL_ADVERTISEMENT_TIME_FROM = "advertisement_time_from";
        public static final String COL_ADVERTISEMENT_TIME_TO = "advertisement_time_to";
        public static final String COL_ADVERTISEMENT_DATE_FROM = "advertisement_date_from";
        public static final String COL_ADVERTISEMENT_DATE_TO = "advertisement_date_to";

        public static final String CREATE_TABLE =
                "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " (" +
                        COL_AUTO_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COL_ADVERTISEMENT_ID + " TEXT, " +
                        COL_ADVERTISEMENT_IMAGE_URL + " TEXT, " +
                        COL_ADVERTISEMENT_FILE_TYPE + " TEXT, " +
                        COL_ADVERTISEMENT_TIME_FROM + " TEXT, " +
                        COL_ADVERTISEMENT_TIME_TO + " TEXT, " +
                        COL_ADVERTISEMENT_DATE_FROM + " TEXT, " +
                        COL_ADVERTISEMENT_DATE_TO + " TEXT" +
                        ")";
    }


    public static final class VideoIdentifiers {

        private VideoIdentifiers() {
        }

        public static final String TABLE_NAME = "video_identifiers";
        public static final String COL_KEY = "video_key";
        public static final String COL_IS_DOWNLOADED = "is_downloaded";

        public static final String CREATE_TABLE =
                "CREATE TABLE IF NOT EXISTS " +
                        TABLE_NAME + " (" +
                        COL_KEY + " TEXT PRIMARY KEY NOT NULL, " +
                        COL_IS_DOWNLOADED +
                        " INTEGER NOT NULL DEFAULT 0 CHECK (" +
                        COL_IS_DOWNLOADED + " IN (0, 1))" +
                        ")";
    }

}
