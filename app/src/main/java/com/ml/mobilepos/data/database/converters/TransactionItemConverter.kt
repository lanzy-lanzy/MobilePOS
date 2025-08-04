package com.ml.mobilepos.data.database.converters

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.ml.mobilepos.data.database.entities.TransactionItem

class TransactionItemConverter {
    
    @TypeConverter
    fun fromTransactionItemList(items: List<TransactionItem>): String {
        return Gson().toJson(items)
    }
    
    @TypeConverter
    fun toTransactionItemList(itemsString: String): List<TransactionItem> {
        val listType = object : TypeToken<List<TransactionItem>>() {}.type
        return Gson().fromJson(itemsString, listType)
    }
}