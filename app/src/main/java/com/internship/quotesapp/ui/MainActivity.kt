package com.internship.quotesapp.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.snackbar.Snackbar
import com.internship.quotesapp.R
import com.internship.quotesapp.data.FavoritesStorage
import com.internship.quotesapp.data.QuoteRepository
import com.internship.quotesapp.data.model.Quote
import com.internship.quotesapp.databinding.ActivityMainBinding
import com.internship.quotesapp.util.QuoteManager

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var quoteManager: QuoteManager
    private lateinit var favoritesStorage: FavoritesStorage
    private var currentCategory: String = "All"

    private val cardColors = listOf(
        R.color.quote_card_1,
        R.color.quote_card_2,
        R.color.quote_card_3,
        R.color.quote_card_4,
        R.color.quote_card_5,
        R.color.quote_card_6
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        quoteManager = QuoteManager(QuoteRepository.quotes)
        favoritesStorage = FavoritesStorage(this)

        setupCategoryChips()
        setupButtons()
        renderCurrentQuote(animate = false)
    }

    private fun setupCategoryChips() {
        binding.chipGroupCategories.setOnCheckedStateChangeListener { _, checkedIds ->
            currentCategory = when (checkedIds.firstOrNull()) {
                R.id.chipMotivation -> getString(R.string.category_motivation)
                R.id.chipMindset -> getString(R.string.category_mindset)
                R.id.chipSuccess -> getString(R.string.category_success)
                R.id.chipCreativity -> getString(R.string.category_creativity)
                R.id.chipWisdom -> getString(R.string.category_wisdom)
                R.id.chipFavorites -> getString(R.string.category_favorites)
                else -> getString(R.string.category_all)
            }
            quoteManager.setFilter(currentCategory, favoritesStorage.getFavoriteIds())
            renderCurrentQuote(animate = true)
        }
    }

    private fun setupButtons() {
        binding.btnNext.setOnClickListener {
            quoteManager.nextQuote()
            renderCurrentQuote(animate = true)
        }

        binding.btnPrevious.setOnClickListener {
            quoteManager.previousQuote()
            renderCurrentQuote(animate = true)
        }

        binding.btnRandom.setOnClickListener {
            quoteManager.randomQuote()
            renderCurrentQuote(animate = true)
        }

        binding.btnFavorite.setOnClickListener {
            val quote = quoteManager.currentQuote() ?: return@setOnClickListener
            val isNowFav = favoritesStorage.toggleFavorite(quote.id)
            updateFavoriteButton(isNowFav)

            val messageRes = if (isNowFav) R.string.added_to_favorites else R.string.removed_from_favorites
            Snackbar.make(binding.rootLayout, messageRes, Snackbar.LENGTH_SHORT).show()

            if (currentCategory == getString(R.string.category_favorites)) {
                quoteManager.setFilter(currentCategory, favoritesStorage.getFavoriteIds())
                renderCurrentQuote(animate = true)
            }
        }

        binding.btnCopy.setOnClickListener {
            val quote = quoteManager.currentQuote() ?: return@setOnClickListener
            copyQuoteToClipboard(quote)
        }

        binding.btnShare.setOnClickListener {
            val quote = quoteManager.currentQuote() ?: return@setOnClickListener
            shareQuote(quote)
        }

        binding.btnBrowseAll.setOnClickListener {
            binding.chipAll.isChecked = true
        }
    }

    private fun renderCurrentQuote(animate: Boolean) {
        val quote = quoteManager.currentQuote()
        if (quote == null) {
            binding.cardQuote.visibility = View.GONE
            binding.emptyFavoritesLayout.visibility = View.VISIBLE
            binding.bottomControlsLayout.visibility = View.GONE
            return
        }

        binding.cardQuote.visibility = View.VISIBLE
        binding.emptyFavoritesLayout.visibility = View.GONE
        binding.bottomControlsLayout.visibility = View.VISIBLE

        val updateViews = {
            binding.tvQuoteText.text = "\"${quote.text}\""
            binding.tvQuoteAuthor.text = "— ${quote.author}"
            binding.tvCategoryBadge.text = quote.category
            binding.tvQuoteIndex.text = quoteManager.currentPositionLabel()

            val colorRes = cardColors[(quote.id - 1) % cardColors.size]
            val cardColor = ContextCompat.getColor(this, colorRes)
            binding.cardQuote.setCardBackgroundColor(cardColor)
            binding.btnShare.setTextColor(cardColor)
            binding.btnShare.iconTint = android.content.res.ColorStateList.valueOf(cardColor)

            val isFav = favoritesStorage.getFavoriteIds().contains(quote.id)
            updateFavoriteButton(isFav)
        }

        if (animate) {
            binding.tvQuoteText.animate().alpha(0f).setDuration(120).withEndAction {
                updateViews()
                binding.tvQuoteText.animate().alpha(1f).setDuration(180).start()
            }.start()
        } else {
            updateViews()
        }
    }

    private fun updateFavoriteButton(isFavorite: Boolean) {
        binding.btnFavorite.setIconResource(
            if (isFavorite) R.drawable.ic_favorite_filled else R.drawable.ic_favorite_border
        )
        val tintColor = ContextCompat.getColor(
            this,
            if (isFavorite) R.color.favorite_active else R.color.quote_ink_white
        )
        binding.btnFavorite.iconTint = android.content.res.ColorStateList.valueOf(tintColor)
    }

    private fun copyQuoteToClipboard(quote: Quote) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(getString(R.string.app_name), QuoteManager.formatForSharing(quote))
        clipboard.setPrimaryClip(clip)
        Snackbar.make(binding.rootLayout, R.string.quote_copied, Snackbar.LENGTH_SHORT).show()
    }

    private fun shareQuote(quote: Quote) {
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_SUBJECT, getString(R.string.share_quote_subject))
            putExtra(Intent.EXTRA_TEXT, QuoteManager.formatForSharing(quote))
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, getString(R.string.share_quote_title))
        startActivity(shareIntent)
    }
}
