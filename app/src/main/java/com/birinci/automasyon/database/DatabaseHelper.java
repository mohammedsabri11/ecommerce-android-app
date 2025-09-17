package com.birinci.automasyon.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.sqlite.SQLiteQueryBuilder;
import android.util.Log;

import com.birinci.automasyon.Product;

import java.util.ArrayList;
import java.util.List;


public   class DatabaseHelper extends SQLiteOpenHelper {
        String Encoding_setting = "PRAGMA encoding='windows-1256'";
        static final int DATABASE_VERSION = 1;
        static final String DATABASE_NAME = "Riayati_DataBase.db";
       
        private DatabaseHelper(Context context) {
            super(context, DATABASE_NAME, null, DATABASE_VERSION);
        }
        
        
      // called only once when database is created for the first time.
        @Override
        public void onCreate(SQLiteDatabase db) {
            // Creating all Tables 
            db.execSQL(ProductTable.ProductEntry.SQL_CREATE_ENTRIES);
            db.execSQL(AlternativeProductTable.AlternativeEntry.SQL_CREATE_ENTRIES);
        }

        
        @Override
        public void onOpen(SQLiteDatabase db) {
            db.execSQL(Encoding_setting);
        }
        
         // onUpgrade called when database needs to be upgraded.
        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            Log.w("Content provid database",
                    "Upgrading database from version " + oldVersion + "to " + newVersion +
                            ", which will destroy all old data");
            // Drop older table if existed 
            db.execSQL(ProductTable.ProductEntry.SQL_DELETE_ENTRIES);
            db.execSQL(AlternativeProductTable.AlternativeEntry.SQL_DELETE_ENTRIES);
            onCreate(db);
        }
      //inserts a record on the database. The table specifies the table name, nullColumnHack doesn't allow completely null values. If second argument is null, android will store null values if values are empty. The third argument specifies the values to be stored.
      public long insert(String DATABASE_TABLE, ContentValues values) {
          SQLiteDatabase db = this.getWritableDatabase();
          long id= db.insertWithOnConflict(DATABASE_TABLE, "", values,SQLiteDatabase.CONFLICT_REPLACE);
          db.close(); // Closing database connection
          //---if added successfully---
          return id;
      }

    // code to update the single contact  
    public int updateProduct(Product product) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put( ProductTable.ProductEntry.COLUMN_NAME_NAME, product.getName());
        values.put( ProductTable.ProductEntry.COLUMN_NAME_DESCRIPTION, product.getAbout());
        values.put( ProductTable.ProductEntry.COLUMN_NAME_SERIAL, product.getSerial());
        values.put( ProductTable.ProductEntry.COLUMN_NAME_IMAGE, product.getImageName());
        // updating row 
        int id=db.update(ProductTable.ProductEntry.TABLE_NAME, values, ProductTable.ProductEntry._ID + " = ?",
                new String[] { product.getId() });
        db.close();
        return id;
    }

    // code to get the single contact
        Product getProduct(int id) {
            SQLiteDatabase db = this.getReadableDatabase();
            Product product=null;
            Cursor cursor = db.query(ProductTable.ProductEntry.TABLE_NAME, new String[] { ProductTable.ProductEntry._ID,
                            ProductTable.ProductEntry.COLUMN_NAME_NAME,  ProductTable.ProductEntry.COLUMN_NAME_SERIAL,ProductTable.ProductEntry.COLUMN_NAME_DESCRIPTION , ProductTable.ProductEntry.COLUMN_NAME_IMAGE }, ProductTable.ProductEntry._ID + "=?",
                    new String[] { String.valueOf(id) }, null, null, null, null);
               if (cursor != null){
                cursor.moveToFirst();

           product = new Product(cursor.getString(0),
                    cursor.getString(1), cursor.getString(2),cursor.getString(3),cursor.getString(4));
            // return contact  
               }
            return product;
        }

    // code to get all contacts in a list view  
    public List<Product> getAllProducts() {
        List<Product> productList = new ArrayList<Product>();
        // Select All Query  
        String selectQuery = "SELECT  * FROM " + ProductTable.ProductEntry.TABLE_NAME;

        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        // looping through all rows and adding to list  
        if (cursor.moveToFirst()) {
            do {

                Product product = new Product(cursor.getString(0),
                        cursor.getString(1), cursor.getString(2),cursor.getString(3),cursor.getString(4));
                // Adding contact to list  
                productList.add(product);
            } while (cursor.moveToNext());
        }

        // return contact list  
        return productList;
    }
    // Deleting single contact  
    public void deleteProduct(Product product) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(ProductTable.ProductEntry.TABLE_NAME, ProductTable.ProductEntry._ID + " = ?",
                new String[] { product.getId()});
        db.close();
    }

}

    

