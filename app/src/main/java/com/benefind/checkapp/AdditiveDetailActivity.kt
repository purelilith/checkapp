package com.benefind.checkapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.benefind.checkapp.databinding.ActivityAdditiveDetailBinding
import android.graphics.Color
import android.view.View
import androidx.core.content.ContextCompat

class AdditiveDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdditiveDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdditiveDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val additive = intent.getSerializableExtra("EXTRA_ADDITIVE") as? Additive

        additive?.let {
            binding.detailCode.text = it.name

            if (it.code.isNullOrEmpty()) {
                binding.detailName.visibility = View.GONE
            } else {
                binding.detailName.visibility = View.VISIBLE
                binding.detailName.text = it.code
            }

            binding.detailStatus.text = "Статус: ${it.legality}"

            val statusColor = when (it.legality) {
                "Разрешен", "Безопасен" -> R.color.status_safe
                "Вреден" -> R.color.status_warn
                else -> R.color.status_danger
            }
            binding.detailStatus.setTextColor(ContextCompat.getColor(this, statusColor))

            binding.detailDescription.text = it.description
        }

        binding.backButton.setOnClickListener {
            finish()
        }
    }
}
