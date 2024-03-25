package com.deltaa.deltax.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.check24.db.DbConstants
import com.example.check24.model.SaleData

class SqlDatabase internal constructor(context: Context?) :
    SQLiteOpenHelper(
        context,
        DatabaseName,
        null,
        DatabaseVersion
    ) {
    override fun onCreate(db: SQLiteDatabase) {
        /**
         * ITEM TABLES
         */

        val createSaleItems = "CREATE TABLE IF NOT EXISTS " +
                "${DbConstants.TABLE_NAME_SALE_ITEMS}( " +
                "${DbConstants.SALE_COLUMN_ID} INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "${DbConstants.SALE_COLUMN_TITLE} VARCHAR(99), " +
                "${DbConstants.SALE_COLUMN_DESC} VARCHAR(99), " +
                "${DbConstants.SALE_COLUMN_IMAGES} VARCHAR(255), " +
                "${DbConstants.SALE_COLUMN_PRICE} DOUBLE(99)) "


        db.execSQL(createSaleItems)
    }


    override fun onUpgrade(db: SQLiteDatabase, p1: Int, p2: Int) {
    }


    fun getAllItems(): ArrayList<SaleData> {
        val sql =
            "SELECT * FROM ${DbConstants.TABLE_NAME_SALE_ITEMS}"
        val db = this.readableDatabase
        val storeUserData = ArrayList<SaleData>()
        val cursor = db.rawQuery(sql, null)
        if (cursor.moveToFirst()) {
            do {
                val id: Int = cursor.getInt(0)
                val title = cursor.getString(1)
                val desc = cursor.getString(2)
                val image = cursor.getBlob(3)
                val price = cursor.getDouble(4)

                storeUserData.add(
                    SaleData(
                        id,
                        title, desc, price, image
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return storeUserData
    }

    fun addSaleItem(saleItem: SaleData): Long {
        val values = ContentValues()
        values.put(DbConstants.SALE_COLUMN_TITLE, saleItem.title)
        values.put(DbConstants.SALE_COLUMN_DESC, saleItem.desc)
        values.put(DbConstants.SALE_COLUMN_PRICE, saleItem.price)
        values.put(DbConstants.SALE_COLUMN_IMAGES, saleItem.image)

        val db = this.writableDatabase
        val success = db.insert(DbConstants.TABLE_NAME_SALE_ITEMS, null, values)
        db.close()
        return success
    }

    fun getItemById(id: Int): SaleData? {
        val sql =
            "SELECT * FROM ${DbConstants.TABLE_NAME_SALE_ITEMS} WHERE ${DbConstants.SALE_COLUMN_ID}=?"
        val db = this.readableDatabase
        val cursor = db.rawQuery(sql, arrayOf(id.toString()))
        if (cursor.moveToFirst()) {
            val id: Int = cursor.getInt(0)
            val title = cursor.getString(1)
            val desc = cursor.getString(2)
            val image = cursor.getBlob(3)
            val price = cursor.getDouble(4)
            return SaleData(
                id,
                title, desc, price, image
            )

        }
        cursor.close()
        return null
    }

    fun updateItem(id: Int, saleItem: SaleData): Int {
        val values = ContentValues()
        values.put(DbConstants.SALE_COLUMN_TITLE, saleItem.title)
        values.put(DbConstants.SALE_COLUMN_DESC, saleItem.desc)
        values.put(DbConstants.SALE_COLUMN_PRICE, saleItem.price)
        values.put(DbConstants.SALE_COLUMN_IMAGES, saleItem.image)


        val db = this.writableDatabase
        val success = db.update(
            DbConstants.TABLE_NAME_SALE_ITEMS,
            values,
            "${DbConstants.SALE_COLUMN_ID}=?",
            arrayOf(id.toString())
        )
        db.close()
        return success
    }

    fun deleteItem(saleData: SaleData): Int {
        val db = this.writableDatabase
        return db.delete(
            DbConstants.TABLE_NAME_SALE_ITEMS,
            "${DbConstants.SALE_COLUMN_ID} = ?",
            arrayOf(saleData.id.toString())
        )
    }

    companion object {
        private const val DatabaseVersion = 1
        private const val DatabaseName = "Check24Database"
    }
}