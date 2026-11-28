package de.dagadeta.inventorytracking.backend.rest

import de.dagadeta.inventorytracking.backend.domain.InventoryService
import de.dagadeta.inventorytracking.backend.domain.model.EditableInventoryItem
import de.dagadeta.inventorytracking.backend.domain.model.InventoryItemAmounts
import de.dagadeta.inventorytracking.backend.domain.model.NewInventoryItem
import de.dagadeta.inventorytracking.backend.rest.SortMapping.Mapping
import de.dagadeta.inventorytracking.common.model.EditableInventoryItemDto
import de.dagadeta.inventorytracking.common.model.LentInventoryItemDto
import de.dagadeta.inventorytracking.common.model.NewInventoryItemDto
import jakarta.validation.Valid
import java.net.URI
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.http.ResponseEntity
import org.springframework.http.ResponseEntity.notFound
import org.springframework.http.ResponseEntity.ok
import org.springframework.web.bind.annotation.*

@RestController
class InventoryController(
    private val inventoryService: InventoryService,
) {
  @GetMapping(LentInventoryItemDto.ENDPOINT)
  fun getInventoryItems(
      @ParameterObject
      @SortMapping(
          Mapping(dto = "id", entity = "id"),
          Mapping(dto = "name", entity = "name"),
          Mapping(dto = "totalAmount", entity = "amount"),
      )
      @PageableDefault(page = 0, size = 50)
      pageable: Pageable,
  ): Page<LentInventoryItemDto> {
    return inventoryService.allInventoryItemAmounts(pageable).map { it.toDto() }
  }

  @PostMapping(NewInventoryItemDto.ENDPOINT)
  fun createInventoryItem(
      @Valid @RequestBody item: NewInventoryItemDto,
  ): ResponseEntity<EditableInventoryItemDto> {
    val newItem = inventoryService.createInventoryItem(item.toDomain())
    return ResponseEntity.created(URI("${EditableInventoryItemDto.ENDPOINT}/${newItem.id}"))
        .body(newItem.toDto())
  }

  @GetMapping("${EditableInventoryItemDto.ENDPOINT}/{id}")
  fun readEditableItem(@PathVariable("id") id: Long): ResponseEntity<EditableInventoryItemDto> =
      inventoryService.readEditableItem(id)?.let { ok(it.toDto()) } ?: notFound().build()

  @PutMapping("${EditableInventoryItemDto.ENDPOINT}/{id}")
  fun updateEditableItem(
      @PathVariable("id") id: Long,
      @Valid @RequestBody item: EditableInventoryItemDto,
  ): ResponseEntity<EditableInventoryItemDto> {
    if (id != item.id) {
      throw InconsistentRequestException(
          "id from request body (${item.id}) does not equal id from path variable ($id)",
      )
    }
    if (inventoryService.itemWithIdNotExists(id)) {
      return notFound().build()
    }
    return ok(inventoryService.updateEditableItem(item.toDomain()).toDto())
  }

  @DeleteMapping("${EditableInventoryItemDto.ENDPOINT}/{id}")
  fun deleteInventoryItem(@PathVariable("id") id: Long) {
    inventoryService.deleteEditableItem(id)
  }
}

private fun InventoryItemAmounts.toDto() =
    LentInventoryItemDto(id, name, totalAmount, lentAmount, remainingAmount)

private fun NewInventoryItemDto.toDomain() = NewInventoryItem(name, totalAmount)

private fun EditableInventoryItemDto.toDomain() = EditableInventoryItem(id, name, totalAmount)

private fun EditableInventoryItem.toDto() = EditableInventoryItemDto(id, name, amount)
