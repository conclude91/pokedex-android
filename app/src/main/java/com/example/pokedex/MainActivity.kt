package com.example.pokedex

import android.os.Bundle
import android.view.inputmethod.EditorInfo
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pokedex.databinding.ActivityMainBinding
import com.example.pokedex.ui.pokedex.PokedexEvent
import com.example.pokedex.ui.pokedex.PokedexViewModel
import com.example.pokedex.ui.pokedex.PokedexViewModelFactory
import com.example.pokedex.ui.pokedex.PokemonAdapter
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var pokemonAdapter: PokemonAdapter

    private val viewModel: PokedexViewModel by viewModels {
        PokedexViewModelFactory((application as PokedexApplication).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupSearch()
        observeState()
    }

    private fun setupRecyclerView() {
        pokemonAdapter = PokemonAdapter(viewModel::toggleBookmark)
        binding.pokemonRecyclerView.apply {
            adapter = pokemonAdapter
            layoutManager = LinearLayoutManager(this@MainActivity)
            setHasFixedSize(true)
        }
    }

    private fun setupSearch() {
        binding.searchEditText.doAfterTextChanged { editable ->
            viewModel.onQueryChanged(editable?.toString().orEmpty())
        }
        binding.searchEditText.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                viewModel.search()
                true
            } else {
                false
            }
        }
        binding.searchButton.setOnClickListener { viewModel.search() }
        binding.swipeRefreshLayout.setOnRefreshListener { viewModel.refresh() }
    }

    private fun observeState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect { state ->
                        binding.state = state
                        binding.swipeRefreshLayout.isRefreshing = state.isLoading
                        pokemonAdapter.submitPokemon(state.pokemon)
                        binding.executePendingBindings()
                    }
                }
                launch {
                    viewModel.events.collect { event ->
                        when (event) {
                            is PokedexEvent.ShowMessage -> Snackbar
                                .make(binding.root, event.message, Snackbar.LENGTH_SHORT)
                                .show()
                        }
                    }
                }
            }
        }
    }
}
