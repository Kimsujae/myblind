package com.example.myblind.data.source.local

import androidx.room.TypeConverter
import com.example.myblind.util.DateUtil
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Date

class DataConverter {

    @TypeConverter
    fun toDate(timestamp: String?): Date? {
        return timestamp?.let { DateUtil.dbDateFormat.parse(it) }
    }

    @TypeConverter
    fun toTimestamp(date: Date?): String? {
        return DateUtil.dbDateFormat.format(date)
    }
}