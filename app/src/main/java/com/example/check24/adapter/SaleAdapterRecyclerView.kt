package com.example.check24.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.check24.R
import com.example.check24.model.SaleData

class SaleAdapterRecyclerView(
    val context: Context,
    private var saleItemList: ArrayList<SaleData>,

    ) : RecyclerView.Adapter<SaleAdapterRecyclerView.ViewHolder>() {
    private var onClickSettings: ((SaleData) -> Unit)? = null

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.sale_layout_item, parent, false)
        return ViewHolder(v)

    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = saleItemList[position]
        holder.bindView(item)

        holder.itemView.setOnClickListener {
            onClickSettings!!.invoke(item)
        }
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val title: TextView = itemView.findViewById(R.id.sale_layout_item_title)
        private val desc: TextView = itemView.findViewById(R.id.sale_layout_item_desc)
        private val imageView: ImageView = itemView.findViewById(R.id.sale_layout_item_image)
        private val price: TextView = itemView.findViewById(R.id.sale_layout_item_price)


        fun bindView(item: SaleData) {
            title.text = item.title
            desc.text = item.desc
            price.text = item.price.toString() + " €"
            imageView.setImageBitmap(byteArrayToBitmap(item.image))

        }
    }

    override fun getItemCount(): Int {
        return saleItemList.size
    }

    fun setOnClickItem(callback: (SaleData) -> Unit) {
        this.onClickSettings = callback
    }

    fun deleteItem(table: SaleData) {
        val index = this.saleItemList.indexOf(table)
        this.saleItemList.removeAt(index)
        this.notifyItemRemoved(index)
    }

    @SuppressLint("NotifyDataSetChanged")
    fun updateItems(arrayList: ArrayList<SaleData>) {
        this.saleItemList = arrayList
        notifyDataSetChanged()
    }
    private fun byteArrayToBitmap(imageData: ByteArray?): Bitmap {
        return BitmapFactory.decodeByteArray(imageData, 0, imageData!!.size)
    }
}