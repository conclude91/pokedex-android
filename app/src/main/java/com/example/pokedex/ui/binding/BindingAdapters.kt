package com.example.pokedex.ui.binding

import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.view.View
import androidx.core.content.ContextCompat
import androidx.databinding.BindingAdapter
import com.bumptech.glide.Glide
import com.example.pokedex.R

@BindingAdapter("pokemonImage", requireAll = false)
fun ImageView.loadPokemonImage(imageUrl: String?) {
    Glide.with(this)
        .load(imageUrl)
        .placeholder(R.drawable.bg_pokemon_image)
        .error(R.drawable.bg_pokemon_image)
        .into(this)
}

@BindingAdapter("pokemonNumber", requireAll = false)
fun TextView.setPokemonNumber(id: Int) {
    text = context.getString(R.string.pokemon_number_format, id)
}

@BindingAdapter("visibleIf", requireAll = false)
fun View.visibleIf(visible: Boolean) {
    visibility = if (visible) View.VISIBLE else View.GONE
}

@BindingAdapter("bookmarkSelected", requireAll = false)
fun ImageButton.setBookmarkSelected(isBookmarked: Boolean) {
    isSelected = isBookmarked
    setImageResource(if (isBookmarked) R.drawable.ic_bookmark_filled else R.drawable.ic_bookmark_outline)
    contentDescription = context.getString(
        if (isBookmarked) R.string.remove_bookmark else R.string.add_bookmark
    )
    val color = ContextCompat.getColor(
        context,
        if (isBookmarked) R.color.pokedex_yellow else R.color.text_secondary
    )
    setColorFilter(color)
}