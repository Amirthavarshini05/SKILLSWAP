package com.example.skillswap

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.textfield.TextInputEditText

class HomeActivity : AppCompatActivity() {

    private lateinit var adapter: SkillAdapter
    private lateinit var recAdapter: RecommendationAdapter
    private lateinit var catAdapter: CategoryAdapter
    private var filteredList = mutableListOf<Skill>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        val rvSkills = findViewById<RecyclerView>(R.id.rvSkills)
        val rvRecommendations = findViewById<RecyclerView>(R.id.rvRecommendations)
        val rvCategories = findViewById<RecyclerView>(R.id.rvCategories)
        val etSearch = findViewById<TextInputEditText>(R.id.etSearch)
        val btnAddSkill = findViewById<ExtendedFloatingActionButton>(R.id.btnAddSkill)
        val tvRecommendedTitle = findViewById<TextView>(R.id.tvRecommendedTitle) ?: null

        toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_requests -> {
                    startActivity(Intent(this, RequestsActivity::class.java))
                    true
                }
                R.id.action_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    true
                }
                else -> false
            }
        }

        // Setup Categories
        catAdapter = CategoryAdapter(DataManager.categories)
        rvCategories.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        rvCategories.adapter = catAdapter

        // ML: Smart AI Recommendations based on User Interests
        val smartRecs = MLCVUtils.getSmartRecommendations(
            DataManager.skillList,
            DataManager.userProfile.interests
        )
        recAdapter = RecommendationAdapter(smartRecs)
        rvRecommendations.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        rvRecommendations.adapter = recAdapter

        // Setup Skills List
        filteredList.addAll(DataManager.skillList)
        adapter = SkillAdapter(filteredList)
        rvSkills.layoutManager = LinearLayoutManager(this)
        rvSkills.adapter = adapter

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                filterSkills(s.toString())
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        btnAddSkill.setOnClickListener {
            startActivity(Intent(this, AddSkillActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        refreshRecommendations()
        filterSkills("") 
    }

    private fun refreshRecommendations() {
        val smartRecs = MLCVUtils.getSmartRecommendations(
            DataManager.skillList,
            DataManager.userProfile.interests
        )
        // Update adapter with new recommendations
        recAdapter = RecommendationAdapter(smartRecs)
        findViewById<RecyclerView>(R.id.rvRecommendations).adapter = recAdapter
    }

    private fun filterSkills(query: String) {
        filteredList.clear()
        if (query.isEmpty()) {
            filteredList.addAll(DataManager.skillList)
        } else {
            for (skill in DataManager.skillList) {
                if (skill.skillName.contains(query, ignoreCase = true) ||
                    skill.userName.contains(query, ignoreCase = true) ||
                    skill.category.contains(query, ignoreCase = true)
                ) {
                    filteredList.add(skill)
                }
            }
        }
        adapter.notifyDataSetChanged()
    }
}
