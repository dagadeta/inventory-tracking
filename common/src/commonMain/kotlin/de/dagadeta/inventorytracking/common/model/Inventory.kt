package de.dagadeta.inventorytracking.common.model

import kotlinx.serialization.Serializable

interface InventoryItem {
  val name: String
  val totalAmount: Int
}

@Serializable
data class NewInventoryItemDto(
    override val name: String,
    override val totalAmount: Int,
) : InventoryItem {
  companion object {
    const val ENDPOINT = "/api/inventory/editable-items"
  }
}

@Serializable
data class EditableInventoryItemDto(
    val id: Long,
    override val name: String,
    override val totalAmount: Int,
) : InventoryItem {
  companion object {
    const val ENDPOINT = NewInventoryItemDto.ENDPOINT
  }
}

@Serializable
data class LentInventoryItemDto(
    val id: Long,
    override val name: String,
    override val totalAmount: Int,
    val lentAmount: Int,
    val remainingAmount: Int,
) : InventoryItem {
  companion object {
    const val ENDPOINT = "/api/inventory/lent-items"
  }
}
