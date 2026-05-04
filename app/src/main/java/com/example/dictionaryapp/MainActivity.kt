package com.example.dictionaryapp

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    // Khai báo các view và database helper
    // Dùng lateinit vì chưa khởi tạo ngay, sẽ gán trong onCreate
    private lateinit var editTextWord: EditText
    private lateinit var btnLookup: Button
    private lateinit var tvResult: TextView
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)  // gắn file XML vào Activity này

        // "Tìm" các view trong XML bằng id đã đặt ở Bước 2
        editTextWord = findViewById(R.id.editTextWord)
        btnLookup    = findViewById(R.id.btnLookup)
        tvResult     = findViewById(R.id.tvResult)

        // Khởi tạo DatabaseHelper — lúc này Android sẽ tạo file database
        // nếu chưa tồn tại, và gọi onCreate() của DatabaseHelper
        dbHelper = DatabaseHelper(this)

        // Gắn sự kiện click cho nút LOOKUP
        btnLookup.setOnClickListener {
            handleLookup()
        }
    }

    private fun handleLookup() {
        val input = editTextWord.text.toString().trim()

        // Validate — không cho tra từ rỗng
        if (input.isEmpty()) {
            tvResult.text = "Please enter a word."
            return
        }

        // Bước 1: Tìm chính xác trước
        val exactDefinition = dbHelper.searchExact(input)

        if (exactDefinition != null) {
            // Tìm thấy chính xác → hiển thị định nghĩa
            tvResult.text = "Definition:\n\n$exactDefinition"
        } else {
            // Không tìm thấy chính xác → tìm các từ tương tự
            val similarWords = dbHelper.searchSimilar(input)

            if (similarWords.isEmpty()) {
                // Không có gì cả
                tvResult.text = "No results found for \"$input\""
            } else {
                // Có từ tương tự → liệt kê ra
                val wordList = similarWords.joinToString(separator = "\n• ", prefix = "• ")
                tvResult.text = "\"$input\" not found. Did you mean:\n\n$wordList"
            }
        }
    }

    // Đóng database khi Activity bị destroy — giải phóng tài nguyên
    override fun onDestroy() {
        super.onDestroy()
        dbHelper.close()
    }
}