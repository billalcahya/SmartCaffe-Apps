package com.smartcaffe.smartcaffe.feature.inventory.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.inventory.domain.model.Inventory
import com.smartcaffe.smartcaffe.feature.inventory.domain.model.RawMaterial
import com.smartcaffe.smartcaffe.feature.inventory.domain.repository.InventoryRepository
import com.smartcaffe.smartcaffe.feature.inventory.domain.usecase.AdjustStockUseCase
import com.smartcaffe.smartcaffe.feature.inventory.domain.usecase.GetInventoriesUseCase
import com.smartcaffe.smartcaffe.feature.inventory.domain.usecase.UpdateStockUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InventoryViewModel @Inject constructor(
    private val getInventoriesUseCase: GetInventoriesUseCase,
    private val updateStockUseCase: UpdateStockUseCase,
    private val adjustStockUseCase: AdjustStockUseCase,
    private val inventoryRepository: InventoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(InventoryUiState())
    val uiState: StateFlow<InventoryUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun onTabSelected(tab: InventoryTab) {
        _uiState.update { it.copy(selectedTab = tab) }
        loadData(refresh = true)
    }

    fun loadData(refresh: Boolean = false) {
        if (_uiState.value.selectedTab == InventoryTab.PRODUCT_STOCK) {
            loadInventories(refresh)
        } else {
            loadRawMaterials(refresh)
        }
    }

    fun loadInventories(refresh: Boolean = false) {
        viewModelScope.launch {
            if (refresh) {
                _uiState.update { it.copy(currentPage = 1, isRefreshing = true, errorMessage = null) }
            } else {
                _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            }

            val result = getInventoriesUseCase(
                search = _uiState.value.searchQuery,
                status = _uiState.value.filterStatus,
                page = _uiState.value.currentPage
            )

            _uiState.update { state ->
                when (result) {
                    is ApiResult.Success -> {
                        state.copy(
                            isLoading = false,
                            isRefreshing = false,
                            inventories = result.data.inventories,
                            totalPages = result.data.meta.totalPages
                        )
                    }
                    is ApiResult.Error -> state.copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = result.message
                    )
                    is ApiResult.Loading -> state
                }
            }
        }
    }

    fun loadRawMaterials(refresh: Boolean = false) {
        viewModelScope.launch {
            if (refresh) {
                _uiState.update { it.copy(isRefreshing = true, errorMessage = null) }
            } else {
                _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            }

            val result = inventoryRepository.getRawMaterials(_uiState.value.searchQuery.ifBlank { null })

            _uiState.update { state ->
                when (result) {
                    is ApiResult.Success -> state.copy(
                        isLoading = false,
                        isRefreshing = false,
                        rawMaterials = result.data
                    )
                    is ApiResult.Error -> state.copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = result.message
                    )
                    is ApiResult.Loading -> state
                }
            }
        }
    }

    fun onSearchChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadData(refresh = true)
    }

    fun onFilterStatusChanged(status: String?) {
        _uiState.update { it.copy(filterStatus = status) }
        loadData(refresh = true)
    }

    // Product stock adjust dialog
    fun showAdjustDialog(inventory: Inventory) {
        _uiState.update { it.copy(
            showAdjustDialog = true,
            selectedInventory = inventory,
            adjustmentValue = "",
            adjustmentReason = "Stok opname",
            adjustmentNote = ""
        ) }
    }

    fun hideAdjustDialog() {
        _uiState.update { it.copy(
            showAdjustDialog = false,
            selectedInventory = null,
            adjustmentValue = "",
            adjustmentReason = "Stok opname",
            adjustmentNote = ""
        ) }
    }

    fun onAdjustmentValueChanged(value: String) {
        _uiState.update { it.copy(adjustmentValue = value) }
    }

    fun onAdjustmentReasonChanged(reason: String) {
        _uiState.update { it.copy(adjustmentReason = reason) }
    }

    fun onAdjustmentNoteChanged(note: String) {
        _uiState.update { it.copy(adjustmentNote = note) }
    }

    fun saveAdjustment() {
        viewModelScope.launch {
            val state = _uiState.value

            val adjustmentInt = state.adjustmentValue.toIntOrNull()
            if (adjustmentInt == null || adjustmentInt == 0) {
                _uiState.update { it.copy(errorMessage = "Jumlah adjustment harus angka non-nol") }
                return@launch
            }

            if (state.adjustmentReason.isBlank()) {
                _uiState.update { it.copy(errorMessage = "Alasan adjustment harus diisi") }
                return@launch
            }

            _uiState.update { it.copy(isSavingAdjustment = true, errorMessage = null) }

            val selected = state.selectedInventory ?: return@launch
            val result = adjustStockUseCase(
                id = selected.id,
                adjustment = adjustmentInt,
                reason = state.adjustmentReason,
                note = state.adjustmentNote.ifBlank { null }
            )

            when (result) {
                is ApiResult.Success -> {
                    _uiState.update { currentState ->
                        currentState.copy(
                            isSavingAdjustment = false,
                            showAdjustDialog = false
                        )
                    }
                    loadInventories(refresh = true)
                }
                is ApiResult.Error -> {
                    _uiState.update { currentState ->
                        currentState.copy(
                            isSavingAdjustment = false,
                            errorMessage = result.message
                        )
                    }
                }
                is ApiResult.Loading -> {}
            }
        }
    }

    // Raw Materials CRUD Dialog Actions
    fun showCreateRawMaterialDialog() {
        _uiState.update { it.copy(
            showRawMaterialDialog = true,
            isEditRawMaterial = false,
            selectedRawMaterial = null,
            rawMaterialName = "",
            rawMaterialUnit = "gram",
            rawMaterialQuantity = "",
            rawMaterialMinStock = ""
        ) }
    }

    fun showEditRawMaterialDialog(rawMaterial: RawMaterial) {
        _uiState.update { it.copy(
            showRawMaterialDialog = true,
            isEditRawMaterial = true,
            selectedRawMaterial = rawMaterial,
            rawMaterialName = rawMaterial.name,
            rawMaterialUnit = rawMaterial.unit,
            rawMaterialQuantity = rawMaterial.quantity.toString(),
            rawMaterialMinStock = rawMaterial.minStock.toString()
        ) }
    }

    fun hideRawMaterialDialog() {
        _uiState.update { it.copy(showRawMaterialDialog = false) }
    }

    fun onRawMaterialNameChanged(name: String) {
        _uiState.update { it.copy(rawMaterialName = name) }
    }

    fun onRawMaterialUnitChanged(unit: String) {
        _uiState.update { it.copy(rawMaterialUnit = unit) }
    }

    fun onRawMaterialQuantityChanged(qty: String) {
        _uiState.update { it.copy(rawMaterialQuantity = qty) }
    }

    fun onRawMaterialMinStockChanged(min: String) {
        _uiState.update { it.copy(rawMaterialMinStock = min) }
    }

    fun saveRawMaterial() {
        viewModelScope.launch {
            val state = _uiState.value
            if (state.rawMaterialName.isBlank()) {
                _uiState.update { it.copy(errorMessage = "Nama bahan baku tidak boleh kosong") }
                return@launch
            }
            if (state.rawMaterialUnit.isBlank()) {
                _uiState.update { it.copy(errorMessage = "Satuan bahan baku tidak boleh kosong") }
                return@launch
            }

            val qty = state.rawMaterialQuantity.toDoubleOrNull() ?: 0.0
            val min = state.rawMaterialMinStock.toDoubleOrNull() ?: 0.0

            _uiState.update { it.copy(isSavingRawMaterial = true, errorMessage = null) }

            val result = if (state.isEditRawMaterial && state.selectedRawMaterial != null) {
                inventoryRepository.updateRawMaterial(
                    id = state.selectedRawMaterial.id,
                    name = state.rawMaterialName,
                    unit = state.rawMaterialUnit,
                    quantity = qty,
                    minStock = min
                )
            } else {
                inventoryRepository.createRawMaterial(
                    name = state.rawMaterialName,
                    unit = state.rawMaterialUnit,
                    quantity = qty,
                    minStock = min
                )
            }

            when (result) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isSavingRawMaterial = false, showRawMaterialDialog = false) }
                    loadRawMaterials(refresh = true)
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isSavingRawMaterial = false, errorMessage = result.message) }
                }
                is ApiResult.Loading -> {}
            }
        }
    }

    fun deleteRawMaterial(rawMaterial: RawMaterial) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = inventoryRepository.deleteRawMaterial(rawMaterial.id)
            when (result) {
                is ApiResult.Success -> loadRawMaterials(refresh = true)
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                is ApiResult.Loading -> {}
            }
        }
    }

    fun refreshInventories() {
        loadData(refresh = true)
    }
}