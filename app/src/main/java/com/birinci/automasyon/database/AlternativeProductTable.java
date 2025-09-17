package com.birinci.automasyon.database;

import android.provider.BaseColumns;

public final class AlternativeProductTable  {



 
        // To prevent someone from accidentally instantiating the contract class,
        // make the constructor private.
        private AlternativeProductTable() {}
        /* Inner class that defines the table contents */

        public static class AlternativeEntry implements BaseColumns {

            public static final String TABLE_NAME = "products_alternative";



           
            public static final String COLUMN_NAME_PRODUCT_ID = "product_id";
            public static final String COLUMN_NAME_AL_PRODUCT_ID = "product_al_id";
      

            public static final String SQL_CREATE_ENTRIES   = "create table " + TABLE_NAME +
                    "("
                    + AlternativeEntry._ID + " integer primary key autoincrement , "
                    + " FOREIGN KEY(" + COLUMN_NAME_PRODUCT_ID + ") REFERENCES " + ProductTable.ProductEntry.TABLE_NAME + "(" + ProductTable.ProductEntry._ID  + ")"
                    + " FOREIGN KEY(" + COLUMN_NAME_AL_PRODUCT_ID + ") REFERENCES " + ProductTable.ProductEntry.TABLE_NAME  + "(" + ProductTable.ProductEntry._ID  + ")"

                   

                    + ");";

            public static final String SQL_DELETE_ENTRIES  ="DROP TABLE IF EXISTS "+ TABLE_NAME;
        }


    }
