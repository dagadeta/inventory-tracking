package de.dagadeta.inventorytracking.backend.domain

import de.dagadeta.inventorytracking.backend.domain.model.EditableInventoryItem
import de.dagadeta.inventorytracking.backend.domain.model.InventoryItemAmounts
import de.dagadeta.inventorytracking.backend.domain.model.NewInventoryItem
import de.dagadeta.inventorytracking.backend.persistance.InventoryItem
import de.dagadeta.inventorytracking.backend.persistance.InventoryLentRepository
import de.dagadeta.inventorytracking.backend.persistance.InventoryRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service

@Service
class InventoryService(
    private val inventoryRepository: InventoryRepository,
    private val inventoryLentRepository: InventoryLentRepository,
) {
  fun allInventoryItemAmounts(pageable: Pageable): Page<InventoryItemAmounts> =
      inventoryRepository.findAll(pageable).map { item ->
        InventoryItemAmounts(
            item.id,
            item.name,
            totalAmount = item.amount,
            lentAmount = inventoryLentRepository.countByItem(item),
        )
      }

  fun createInventoryItem(item: NewInventoryItem): EditableInventoryItem =
      inventoryRepository.save(item.toEntity()).toDomain()

  fun readEditableItem(id: Long) = inventoryRepository.findByIdOrNull(id)?.toDomain()

  fun itemWithIdNotExists(id: Long) = !inventoryRepository.existsById(id)

  fun updateEditableItem(item: EditableInventoryItem): EditableInventoryItem =
      inventoryRepository.save(item.toEntity()).toDomain()

  fun deleteEditableItem(id: Long) = inventoryRepository.deleteById(id)
}

private fun NewInventoryItem.toEntity() = InventoryItem(name = name, amount = amount)

private fun EditableInventoryItem.toEntity() = InventoryItem(id = id, name = name, amount = amount)

private fun InventoryItem.toDomain() = EditableInventoryItem(id = id, name = name, amount = amount)
