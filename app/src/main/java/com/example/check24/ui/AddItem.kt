package com.example.check24.ui

import android.R
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.os.Bundle
import android.text.TextUtils
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.deltaa.deltax.database.SqlDatabase
import com.example.check24.databinding.ActivityAddItemBinding
import com.example.check24.model.SaleData
import java.io.ByteArrayOutputStream

class AddItem : AppCompatActivity() {
    private lateinit var binding: ActivityAddItemBinding
    private lateinit var sqlDatabase: SqlDatabase
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var editor: SharedPreferences.Editor

    companion object {
        var image: Bitmap? = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddItemBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initLiveDataObjects()
        initClickListeners()
        hideSystemUI()
    }

    private fun initLiveDataObjects() {
        sqlDatabase = SqlDatabase(this)
        sharedPreferences = getSharedPreferences("ReserveValues", MODE_PRIVATE)
        editor = sharedPreferences.edit()

        if (sharedPreferences.getString("title", "") != "") {
            binding.addItemTitle.setText(sharedPreferences.getString("title", ""))
        }
        if (sharedPreferences.getString("desc", "") != "") {
            binding.addItemDescription.setText(sharedPreferences.getString("desc", ""))
        }
        if (sharedPreferences.getString("price", "") != "") {
            binding.addItemPrice.setText(sharedPreferences.getString("price", ""))
        }

        try {
            if (image != null) {
                binding.addItemPricePhoto.setImageBitmap(image)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }

    private fun initClickListeners() {
        binding.save.setOnClickListener {
            if (TextUtils.isEmpty(binding.addItemTitle.text) || TextUtils.isEmpty(binding.addItemPrice.text) ||
                TextUtils.isEmpty(binding.addItemDescription.text) || TextUtils.isEmpty(binding.addItemPrice.text)
            ) {
                return@setOnClickListener
            } else {
                val title = binding.addItemTitle.text.toString()
                val desc = binding.addItemDescription.text.toString()
                val price = binding.addItemPrice.text.toString().toDouble()
                val image = if (image != null) {
                    bitmapToByteArray(image)
                } else {
                    null
                }
                val saleData = SaleData(title = title, desc = desc, price = price, image = image)
                if (sqlDatabase.addSaleItem(saleData) > 0) {
                    Toast.makeText(this, "Data Is Successfully Saved", Toast.LENGTH_LONG).show()
                    editor.putString("title", "")
                    editor.putString("desc", "")
                    editor.putString("price", "")
                    editor.commit()
                    startActivity(Intent(this, ListActivity::class.java))
                    finish()
                } else {
                    Toast.makeText(this, "Data Not Saved", Toast.LENGTH_LONG).show()
                }

            }
        }
        binding.addItemPricePhoto.setOnClickListener {
            val title = binding.addItemTitle.text.toString()
            val desc = binding.addItemDescription.text.toString()
            val price = binding.addItemPrice.text.toString()
            editor.putString("title", title)
            editor.putString("desc", desc)
            editor.putString("price", price)
            editor.commit()
            startActivity(Intent(this, TakePhoto::class.java))

        }
    }

    private fun bitmapToByteArray(bitmap: Bitmap?): ByteArray? {
        return if (bitmap != null && !bitmap.isRecycled) {
            val stream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 10, stream)
            val byteArray: ByteArray = stream.toByteArray()
            bitmap.recycle()
            byteArray
        } else {
            null
        }

    }
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemUI()
        }
    }
    private fun hideSystemUI() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(
            window,
            window.decorView.findViewById(R.id.content)
        ).let { controller ->
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }
}