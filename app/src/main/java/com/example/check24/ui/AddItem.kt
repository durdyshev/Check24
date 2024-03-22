package com.example.check24.ui

import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.deltaa.deltax.database.SqlDatabase
import com.example.check24.R
import com.example.check24.databinding.FragmentAddItemBinding
import com.example.check24.model.SaleData
import java.io.ByteArrayOutputStream

class AddItem : Fragment() {
    private lateinit var binding: FragmentAddItemBinding
    private lateinit var sqlDatabase: SqlDatabase
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var editor: SharedPreferences.Editor
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    companion object {
        var image: Bitmap? = null

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        binding = FragmentAddItemBinding.inflate(layoutInflater, container, false)
        initLiveDataObjects()
        initClickListeners()
        return binding.root
    }

    private fun initLiveDataObjects() {
        sqlDatabase = SqlDatabase(requireContext())
        sharedPreferences = requireContext().getSharedPreferences("ReserveValues", AppCompatActivity.MODE_PRIVATE)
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
                    Toast.makeText(requireContext(), "Data Is Successfully Saved", Toast.LENGTH_LONG).show()
                    editor.putString("title", "")
                    editor.putString("desc", "")
                    editor.putString("price", "")
                    editor.commit()
                    MainActivity.navController.navigate(R.id.list)
                } else {
                    Toast.makeText(requireContext(), "Data Not Saved", Toast.LENGTH_LONG).show()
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
            MainActivity.navController.navigate(R.id.takePhoto)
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
}