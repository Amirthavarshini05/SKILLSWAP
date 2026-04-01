package com.example.skillswap

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar

class RequestsActivity : AppCompatActivity() {

    private lateinit var adapter: RequestAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_requests)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        val rvRequests = findViewById<RecyclerView>(R.id.rvRequests)

        adapter = RequestAdapter(DataManager.requestList) { position, status ->
            DataManager.updateRequestStatus(position, status)
            adapter.notifyItemChanged(position)
        }
        
        rvRequests.layoutManager = LinearLayoutManager(this)
        rvRequests.adapter = adapter
    }
}