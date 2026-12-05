package com.benefind.checkapp

import android.graphics.Color
import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch

class ResultActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)

        val backButton = findViewById<ImageButton>(R.id.backButton)
        val verdictCard = findViewById<CardView>(R.id.verdictCard)
        val verdictTitle = findViewById<TextView>(R.id.verdictTitle)
        val verdictSubtitle = findViewById<TextView>(R.id.verdictSubtitle)
        val recyclerView = findViewById<RecyclerView>(R.id.resultRecyclerView)

        recyclerView.layoutManager = LinearLayoutManager(this)

        // получение распознанного текста
        val rawText = intent.getStringExtra("recognizedText")?.uppercase() ?: ""
        val db = AppDatabase.getDatabase(this)

        lifecycleScope.launch {
            val allIngredients = db.additiveDao().getAll()

            val matchedItems = allIngredients.filter { ingredient ->
                val nameMatch = ingredient.name.isNotEmpty() &&
                        rawText.contains(ingredient.name.uppercase())

                // 2. Проверяем код (только если он не null и не пустой)
                val codeMatch = !ingredient.code.isNullOrBlank() &&
                        rawText.contains(ingredient.code.uppercase())

                nameMatch || codeMatch
            }

            if (matchedItems.isNotEmpty()) {

                val hasDanger = matchedItems.any { it.legality == "Запрещен" || it.legality == "Опасен" }
                val hasHarm = matchedItems.any { it.legality == "Вреден" }
                val isCosmetic = matchedItems.any { it.category == "COSMETIC" }

                when {
                    hasDanger -> {
                        val title = if (isCosmetic) "ЕСТЬ ОПАСНЫЕ КОМПОНЕНТЫ" else "ЕСТЬ ОПАСНЫЕ ДОБАВКИ"
                        setVerdict(verdictCard, verdictTitle, verdictSubtitle,
                            title, R.color.status_danger, R.color.verdict_danger_bg,
                            "В составе обнаружены опасные вещества")
                    }
                    hasHarm -> {
                        val title = if (isCosmetic) "ЕСТЬ ВРЕДНЫЕ КОМПОНЕНТЫ" else "ЕСТЬ ВРЕДНЫЕ ДОБАВКИ"
                        setVerdict(verdictCard, verdictTitle, verdictSubtitle,
                            title, R.color.status_warn, R.color.verdict_warn_bg,
                            "В составе обнаружены вредные вещества")
                    }
                    else -> {
                        setVerdict(verdictCard, verdictTitle, verdictSubtitle,
                            "БЕЗОПАСНЫЙ СОСТАВ", R.color.status_safe, R.color.verdict_safe_bg,
                            "Найдено ${matchedItems.size} известных компонентов")
                    }
                }


                recyclerView.adapter = ResultDetailAdapter(matchedItems.toMutableList())

            } else {
                setVerdict(verdictCard, verdictTitle, verdictSubtitle,
                    "НЕ РАСПОЗНАНО", R.color.text_secondary, R.color.verdict_unknown_bg,
                    "В базе пока нет данных об этих компонентах")
            }
        }

        backButton.setOnClickListener { finish() }
    }

    private fun setVerdict(card: CardView, title: TextView, subtitle: TextView,
                           text: String, @ColorRes textColor: Int, @ColorRes bgColor: Int, subText: String) {
        title.text = text
        title.setTextColor(ContextCompat.getColor(this, textColor))
        card.setCardBackgroundColor(ContextCompat.getColor(this, bgColor))
        subtitle.text = subText
    }
}
