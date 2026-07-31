package com.linkitsoft.vend_di_gent.SqlLiteDb;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static volatile DatabaseHelper instance;

    private DatabaseHelper(Context context) {
        super(context.getApplicationContext(), DatabaseContract.DATABASE_NAME, null, DatabaseContract.DATABASE_VERSION);
    }

    public static DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            synchronized (DatabaseHelper.class) {
                if (instance == null) {
                    instance = new DatabaseHelper(context.getApplicationContext());
                }
            }
        }

        return instance;
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);

    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.beginTransaction();

        try {

            db.execSQL(DatabaseContract.Categories.CREATE_TABLE);
            db.execSQL(DatabaseContract.VendingMachineProducts.CREATE_TABLE);

            db.execSQL(DatabaseContract.OrderMasterTable.CREATE_TABLE);
            db.execSQL(DatabaseContract.OrderChildTable.CREATE_TABLE);
            db.execSQL(DatabaseContract.Banners.CREATE_TABLE);
            db.execSQL(DatabaseContract.Advertisement.CREATE_TABLE);
            db.execSQL(DatabaseContract.VideoIdentifiers.CREATE_TABLE);

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    private void createIndexes(SQLiteDatabase db) {


    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < newVersion) {
            db.execSQL("DROP TABLE IF EXISTS " + DatabaseContract.Categories.TABLE_NAME);
            db.execSQL("DROP TABLE IF EXISTS " + DatabaseContract.VendingMachineProducts.TABLE_NAME);
            db.execSQL("DROP TABLE IF EXISTS " + DatabaseContract.OrderMasterTable.TABLE_NAME);
            db.execSQL("DROP TABLE IF EXISTS " + DatabaseContract.OrderChildTable.TABLE_NAME);
            db.execSQL("DROP TABLE IF EXISTS " + DatabaseContract.Banners.TABLE_NAME);
            db.execSQL("DROP TABLE IF EXISTS " + DatabaseContract.Advertisement.TABLE_NAME);
            db.execSQL("DROP TABLE IF EXISTS " + DatabaseContract.VideoIdentifiers.TABLE_NAME);
            onCreate(db);
        }
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
    }
}
