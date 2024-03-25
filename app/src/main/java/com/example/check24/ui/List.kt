package com.example.check24.ui

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.deltaa.deltax.database.SqlDatabase
import com.example.check24.R
import com.example.check24.adapter.SaleAdapterRecyclerView
import com.example.check24.databinding.FragmentListBinding
import com.example.check24.model.SaleData

class List : Fragment() {
    private lateinit var binding: FragmentListBinding
    private lateinit var saleItemsArrayList: ArrayList<SaleData>
    private lateinit var saleAdapter: SaleAdapterRecyclerView
    private lateinit var sqlDatabase: SqlDatabase

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        binding = FragmentListBinding.inflate(layoutInflater, container, false)
        initThis()
        initClickListeners()
        initRecyclerView()
        return binding.root
    }

    private fun initThis() {
        sqlDatabase = SqlDatabase(requireContext())
        saleItemsArrayList = sqlDatabase.getAllItems()
    }

    private fun initRecyclerView() {
        saleAdapter = SaleAdapterRecyclerView(requireContext(), saleItemsArrayList)
        binding.activityListRecyclerview.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        binding.activityListRecyclerview.adapter = saleAdapter
        saleAdapter.setOnClickItem {
            showAuthDialog(it, "Edit", "Delete")
        }
    }

    private fun initClickListeners() {
        binding.floatingActionButton2.setOnClickListener {
            MainActivity.navController.navigate(R.id.addItem)
        }
    }

    private fun showAuthDialog(saleData: SaleData, s1: String, s2: String) {
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.bottom_sheet_edit)

        val edit = dialog.findViewById<Button>(R.id.bottom_sheet_edit)
        val delete = dialog.findViewById<Button>(R.id.bottom_sheet_delete)
        edit.text = s1
        delete.text = s2

        edit.setOnClickListener {
            when (s1) {
                "Edit" -> {
                    dialog.dismiss()
                    val bundle = Bundle()
                    bundle.putInt("id", saleData.id ?: 0)
                    MainActivity.navController.navigate(R.id.addItem, bundle)
                }

                "Yes" -> {
                    dialog.dismiss()
                    sqlDatabase.deleteItem(saleData)
                    saleAdapter.deleteItem(saleData)
                }
            }
        }
        delete.setOnClickListener {
            when (s2) {
                "Delete" -> {
                    dialog.dismiss()
                    showAuthDialog(saleData, "Yes", "No")
                }

                "No" -> {
                    dialog.dismiss()
                }
            }
        }
        dialog.show()
        dialog.window!!.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window!!.attributes.windowAnimations = R.style.DialogAnimation
        dialog.window!!.setGravity(Gravity.BOTTOM)
    }

}