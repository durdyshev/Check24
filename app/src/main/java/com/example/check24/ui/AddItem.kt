package com.example.check24.ui

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.deltaa.deltax.database.SqlDatabase
import com.example.check24.R
import com.example.check24.databinding.FragmentAddItemBinding
import com.example.check24.model.SaleData
import java.io.ByteArrayOutputStream

class AddItem : Fragment() {
    private lateinit var binding: FragmentAddItemBinding
    private lateinit var sqlDatabase: SqlDatabase
    private var id = 0

    companion object {
        var photoTaken: Int = 0
        var image: Bitmap? = null
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("title", binding.addItemTitle.text.toString())
        outState.putString("desc", binding.addItemDescription.text.toString())
        outState.putString("price", binding.addItemPrice.text.toString())
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        binding = FragmentAddItemBinding.inflate(layoutInflater, container, false)
        if (savedInstanceState != null) {
            binding.addItemTitle.setText(savedInstanceState.getString("title", ""))
            binding.addItemDescription.setText(savedInstanceState.getString("desc", ""))
            binding.addItemPrice.setText(savedInstanceState.getString("price", ""))
        }
        initThis()
        initAddOrUpdate()
        initClickListeners()
        return binding.root
    }

    @SuppressLint("SetTextI18n")
    private fun initAddOrUpdate() {

        if (id != 0) {
            val updateData = sqlDatabase.getItemById(id)
            binding.addItemTitle.setText(updateData?.title)
            binding.addItemDescription.setText(updateData?.desc)
            binding.addItemPrice.setText(updateData?.price.toString())
            if (photoTaken == 0) {
                image = byteArrayToBitmap(updateData?.image)
            }
            binding.addItemPrice.visibility = View.GONE
            binding.save.text = "UPDATE"
        } else {
            binding.addItemTitle.setText("")
            binding.addItemDescription.setText("")
            if (photoTaken == 0) {
                image = null
            }
            binding.addItemPrice.setText("")
            binding.addItemPrice.visibility = View.VISIBLE
            binding.save.text = "SAVE"
        }
        photoTaken=0
        updateImageData()
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    private fun updateImageData() {
        try {
            if (image != null) {
                binding.addItemPricePhoto.setImageBitmap(image)
            } else {
                binding.addItemPricePhoto.setImageDrawable(requireContext().getDrawable(R.drawable.camera))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun initThis() {
        id = requireArguments().get("id") as Int
        sqlDatabase = SqlDatabase(requireContext())
    }

    private fun initClickListeners() {
        binding.save.setOnClickListener {
            if (TextUtils.isEmpty(binding.addItemTitle.text) || TextUtils.isEmpty(binding.addItemPrice.text) ||
                TextUtils.isEmpty(binding.addItemDescription.text) || TextUtils.isEmpty(binding.addItemPrice.text)
            ) {
                Toast.makeText(
                    requireContext(),
                    "Fill in the blanks",
                    Toast.LENGTH_LONG
                ).show()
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
                if (id != 0) {
                    if (sqlDatabase.updateItem(id, saleData) > 0) {
                        Toast.makeText(
                            requireContext(),
                            "Data Is Successfully Updated",
                            Toast.LENGTH_LONG
                        ).show()
                        MainActivity.navController.navigate(R.id.list)
                    } else {
                        Toast.makeText(requireContext(), "Data Not Updated", Toast.LENGTH_LONG)
                            .show()
                    }
                } else {
                    if (sqlDatabase.addSaleItem(saleData) > 0) {
                        Toast.makeText(
                            requireContext(),
                            "Data Is Successfully Saved",
                            Toast.LENGTH_LONG
                        ).show()
                        MainActivity.navController.navigate(R.id.list)
                    } else {
                        Toast.makeText(requireContext(), "Data Not Saved", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
        binding.addItemPricePhoto.setOnClickListener {
            MainActivity.navController.navigate(R.id.takePhoto)
        }
    }

    private fun bitmapToByteArray(bitmap: Bitmap?): ByteArray? {
        return if (bitmap != null && !bitmap.isRecycled) {
            val stream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 10, stream)
            val byteArray: ByteArray = stream.toByteArray()
            //bitmap.recycle()
            byteArray
        } else {
            null
        }

    }

    private fun byteArrayToBitmap(imageData: ByteArray?): Bitmap {
        return BitmapFactory.decodeByteArray(imageData, 0, imageData!!.size)
    }

    override fun onResume() {
        super.onResume()
        updateImageData()
    }
}