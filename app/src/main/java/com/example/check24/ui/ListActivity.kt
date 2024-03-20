package com.example.check24.ui

import android.R
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.deltaa.deltax.database.SqlDatabase
import com.example.check24.adapter.SaleAdapterRecyclerView
import com.example.check24.databinding.ActivityListBinding
import com.example.check24.model.SaleData

class ListActivity : AppCompatActivity() {
    private lateinit var binding: ActivityListBinding
    private lateinit var saleItemsArrayList: ArrayList<SaleData>
    private lateinit var saleAdapter: SaleAdapterRecyclerView
    private lateinit var sqlDatabase: SqlDatabase
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListBinding.inflate(layoutInflater)
        initThis()
        initClickListeners()
        initRecyclerView()
        hideSystemUI()
        setContentView(binding.root)
    }

    private fun initThis() {
        sqlDatabase = SqlDatabase(this)
        saleItemsArrayList = sqlDatabase.getAllItems()
    }

    private fun initRecyclerView() {
        saleAdapter = SaleAdapterRecyclerView(this, saleItemsArrayList)
        binding.activityListRecyclerview.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        binding.activityListRecyclerview.adapter = saleAdapter
    }

    private fun initClickListeners() {
        binding.floatingActionButton2.setOnClickListener {
            startActivity(Intent(this, AddItem::class.java))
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
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemUI()
        }
    }
}