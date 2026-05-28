package com.example.pokedex.ui.pokedex

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.pokedex.databinding.ItemPokemonBinding
import com.example.pokedex.domain.model.PokemonUiModel

class PokemonAdapter(
    private val onBookmarkClick: (PokemonUiModel) -> Unit
) : ListAdapter<PokemonUiModel, PokemonAdapter.PokemonViewHolder>(PokemonDiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PokemonViewHolder {
        val binding = ItemPokemonBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PokemonViewHolder(binding, onBookmarkClick)
    }

    override fun onBindViewHolder(holder: PokemonViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    fun submitPokemon(items: List<PokemonUiModel>) = submitList(items)

    class PokemonViewHolder(
        private val binding: ItemPokemonBinding,
        private val onBookmarkClick: (PokemonUiModel) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: PokemonUiModel) {
            binding.pokemon = item
            binding.bookmarkButton.setOnClickListener { onBookmarkClick(item) }
            binding.executePendingBindings()
        }
    }

    private object PokemonDiffCallback : DiffUtil.ItemCallback<PokemonUiModel>() {
        override fun areItemsTheSame(oldItem: PokemonUiModel, newItem: PokemonUiModel): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: PokemonUiModel, newItem: PokemonUiModel): Boolean =
            oldItem == newItem
    }
}
