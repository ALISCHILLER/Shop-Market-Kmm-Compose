package com.msa.eshop.presentation.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.msa.eshop.core.AppResult
import com.msa.eshop.domain.model.Banner
import com.msa.eshop.domain.model.Product
import com.msa.eshop.domain.model.ProductGroup
import com.msa.eshop.domain.repository.CartRepository
import com.msa.eshop.domain.repository.CatalogRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class CatalogUiState(
    val loading: Boolean = false,
    val refreshing: Boolean = false,
    val query: String = "",
    val selectedGroupCode: Int? = 99,
    val products: List<Product> = emptyList(),
    val groups: List<ProductGroup> = emptyList(),
    val banners: List<Banner> = emptyList(),
    val error: String? = null,
    val addedMessage: String? = null
)

private data class CatalogFlags(
    val loading: Boolean,
    val refreshing: Boolean,
    val error: String?,
    val addedMessage: String?
)

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class CatalogViewModel(
    private val catalogRepository: CatalogRepository,
    private val cartRepository: CartRepository
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val selectedGroup = MutableStateFlow<Int?>(99)
    private val loading = MutableStateFlow(false)
    private val refreshing = MutableStateFlow(false)
    private val error = MutableStateFlow<String?>(null)
    private val addedMessage = MutableStateFlow<String?>(null)

    private val flags = combine(loading, refreshing, error, addedMessage) { loading, refreshing, error, added ->
        CatalogFlags(loading, refreshing, error, added)
    }

    val state: StateFlow<CatalogUiState> =
        combine(
            query.debounce(200).distinctUntilChanged(),
            selectedGroup
        ) { q, group ->
            q to group
        }
            .flatMapLatest { (q, group) ->
                combine(
                    catalogRepository.observeProducts(group, q),
                    catalogRepository.observeGroups(),
                    catalogRepository.observeBanners(),
                    flags
                ) { products, groups, banners, flags ->
                    CatalogUiState(
                        loading = flags.loading,
                        refreshing = flags.refreshing,
                        query = q,
                        selectedGroupCode = group,
                        products = products,
                        groups = groups,
                        banners = banners,
                        error = flags.error,
                        addedMessage = flags.addedMessage
                    )
                }
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CatalogUiState())

    init { refresh() }

    fun onQueryChanged(value: String) { query.value = value }
    fun onGroupSelected(code: Int?) { selectedGroup.value = code }
    fun clearAddedMessage() { addedMessage.value = null }

    fun refresh() = viewModelScope.launch {
        refreshing.value = true
        if (state.value.products.isEmpty()) loading.value = true
        when (val result = catalogRepository.refreshCatalog()) {
            is AppResult.Success -> error.value = null
            is AppResult.Error -> error.value = result.message
        }
        loading.value = false
        refreshing.value = false
    }

    fun addToCart(product: Product) = viewModelScope.launch {
        cartRepository.add(product)
        addedMessage.value = "${product.productName ?: "کالا"} به سبد اضافه شد"
    }
}
