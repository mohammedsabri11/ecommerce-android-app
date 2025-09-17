package com.birinci.automasyon.database;

import android.provider.BaseColumns;

public final class  ProductTable  {

    // To prevent someone from accidentally instantiating the contract class,
    // make the constructor private.
    private ProductTable() {}
    /* Inner class that defines the table contents */

    public static class ProductEntry implements BaseColumns {

    public static final String TABLE_NAME = "products";
    
 
 
    public static final String COLUMN_NAME_NAME = "name";//dov notes tov 
    public static final String COLUMN_NAME_DESCRIPTION = "description";
    public static final String COLUMN_NAME_SERIAL = "serial";
    public static final String COLUMN_NAME_IMAGE = "image";
    
    public static final String SQL_CREATE_ENTRIES   = "create table " + TABLE_NAME +
                    "(" 
                    + ProductEntry._ID + " integer primary key autoincrement , "
               
                    + COLUMN_NAME_NAME + " text not null , "
            + COLUMN_NAME_SERIAL + " text not null , "
                    +COLUMN_NAME_DESCRIPTION+ " text not null , "
        
            + COLUMN_NAME_IMAGE + " text not null  "
                   
                    + ");";
    
    public static final String SQL_DELETE_ENTRIES  ="DROP TABLE IF EXISTS "+ TABLE_NAME;
    }
   
}


