package com.example.skillswap

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.tabs.TabLayout

class RequestsActivity : AppCompatActivity() {

    private lateinit var adapter: RequestAdapter
    private lateinit var rvRequests: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_requests)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        val tabLayout = findViewById<TabLayout>(R.id.tabLayout)
        rvRequests = findViewById(R.id.rvRequests)
        rvRequests.layoutManager = LinearLayoutManager(this)

        // Default: Show Received Requests
        tabLayout.addTab(tabLayout.newTab().setText("Received"))
        tabLayout.addTab(tabLayout.newTab().setText("Sent"))

        showReceivedRequests()

        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                if (tab?.position == 0) showReceivedRequests()
                else showSentRequests()
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun showReceivedRequests() {
        // isSentTab = false (default)
        adapter = RequestAdapter(DataManager.requestList) { position, status ->
            DataManager.updateRequestStatus(position, status)
            adapter.notifyItemChanged(position)
        }
        rvRequests.adapter = adapter
    }

    private fun showSentRequests() {
        // Explicitly pass isSentTab = true to hide Accept/Reject buttons
        adapter = RequestAdapter(
            requestList = DataManager.sentRequests,
            isSentTab = true,
            onStatusChanged = { _, _ -> }
        )
        rvRequests.adapter = adapter
    }
}
