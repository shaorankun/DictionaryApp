package com.example.dictionaryapp

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    // Khai báo các hằng số — đặt ở đây để dễ thay đổi sau này
    companion object {
        const val DATABASE_NAME    = "dictionary.db"  // tên file database
        const val DATABASE_VERSION = 1
        const val TABLE_NAME       = "words"
        const val COL_WORD         = "word"
        const val COL_DEFINITION   = "definition"
    }

    // Hàm này chỉ chạy MỘT LẦN DUY NHẤT — khi database chưa tồn tại
    // Nhiệm vụ: tạo bảng và nhồi sẵn dữ liệu mẫu
    override fun onCreate(db: SQLiteDatabase) {
        // Tạo bảng words với 2 cột: word và definition
        db.execSQL("""
            CREATE TABLE $TABLE_NAME (
                $COL_WORD       TEXT PRIMARY KEY,
                $COL_DEFINITION TEXT NOT NULL
            )
        """.trimIndent())

        // Nhồi sẵn một số từ mẫu vào database
        insertWord(db, "hello",        "A greeting used when meeting someone")
        insertWord(db, "android",      "A mobile operating system by Google")
        insertWord(db, "database",     "An organized collection of structured data")
        insertWord(db, "kotlin",       "A modern programming language for Android")
        insertWord(db, "application",  "A program designed to perform specific tasks")
        insertWord(db, "mobile",       "Relating to portable computing devices")
        insertWord(db, "storage",      "The process of saving data for future use")
    }

    // Hàm này chạy khi bạn tăng DATABASE_VERSION
    // Dùng để migrate database khi update app — hiện tại chỉ xóa và tạo lại
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    // Hàm nội bộ để insert từ — dùng khi seed data trong onCreate
    private fun insertWord(db: SQLiteDatabase, word: String, definition: String) {
        val values = ContentValues().apply {
            put(COL_WORD, word)
            put(COL_DEFINITION, definition)
        }
        db.insert(TABLE_NAME, null, values)
    }

    // -------------------------------------------------------
    // Hai hàm chính mà MainActivity sẽ gọi
    // -------------------------------------------------------

    // Tìm CHÍNH XÁC từ đó có trong database không
    fun searchExact(word: String): String? {
        val db     = readableDatabase
        val cursor = db.rawQuery(
            "SELECT $COL_DEFINITION FROM $TABLE_NAME WHERE $COL_WORD = ?",
            arrayOf(word.lowercase())
        )
        // cursor.moveToFirst() trả về false nếu không có kết quả
        val result = if (cursor.moveToFirst()) {
            cursor.getString(0)  // lấy cột đầu tiên (definition)
        } else {
            null
        }
        cursor.close()
        return result
    }

    // Tìm tất cả từ mà input là SUBSTRING của từ đó
    fun searchSimilar(word: String): List<String> {
        val db     = readableDatabase
        val cursor = db.rawQuery(
            "SELECT $COL_WORD FROM $TABLE_NAME WHERE $COL_WORD LIKE ?",
            arrayOf("%${word.lowercase()}%")
        )
        val results = mutableListOf<String>()
        while (cursor.moveToNext()) {
            results.add(cursor.getString(0))
        }
        cursor.close()
        return results
    }
}