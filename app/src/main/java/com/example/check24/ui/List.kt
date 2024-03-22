package com.example.check24.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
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
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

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
    }

    private fun initClickListeners() {
        binding.floatingActionButton2.setOnClickListener {
            MainActivity.navController.navigate(R.id.addItem)
        }
    }

}