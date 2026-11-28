package de.dagadeta.inventorytracking.backend.rest

import de.dagadeta.inventorytracking.backend.domain.InventoryService
import de.dagadeta.inventorytracking.backend.domain.model.EditableInventoryItem
import de.dagadeta.inventorytracking.backend.domain.model.InventoryItemAmounts
import de.dagadeta.inventorytracking.backend.domain.model.NewInventoryItem
import org.apache.commons.codec.CharEncoding.UTF_8
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.stub
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.data.domain.Page.empty
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.http.MediaType.APPLICATION_JSON
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.*

@WebMvcTest(InventoryController::class)
@AutoConfigureMockMvc(addFilters = false)
class InventoryControllerTest {

  @MockitoBean private lateinit var inventoryService: InventoryService

  @Autowired private lateinit var webMvc: MockMvc

  @Nested
  inner class ReadInventoryLentItems {
    private val lentItemsURL = "/api/inventory/lent-items"

    @Test
    fun `an empty inventory returns an empty page`() {
      inventoryService.stub { on { allInventoryItemAmounts(any<Pageable>()) } doReturn empty() }

      webMvc
          .get(lentItemsURL)
          .andExpect { status { isOk() } }
          .andExpect {
            content {
              json(
                  """{"content":[],"page":{"size":0,"number":0,"totalElements":0,"totalPages":1}}""",
              )
            }
          }
    }

    @Test
    fun `all inventory items are listed`() {
      inventoryService.stub {
        on { allInventoryItemAmounts(any<Pageable>()) } doReturn
            PageImpl(
                listOf(
                    InventoryItemAmounts(1L, "Hammer", 1),
                    InventoryItemAmounts(2L, "Nail", 10),
                ),
            )
      }

      webMvc
          .get(lentItemsURL)
          .andExpect { status { isOk() } }
          .andExpect {
            content {
              json(
                  """
                  |{
                  |   "content":[
                  |       {"id":1,"name":"Hammer","totalAmount":1,"lentAmount":0,"remainingAmount":1},
                  |       {"id":2,"name":"Nail","totalAmount":10,"lentAmount":0,"remainingAmount":10}
                  |   ],
                  |   "page":{"size":2,"number":0,"totalElements":2,"totalPages":1}
                  |}
                  """
                      .trimMargin(),
              )
            }
          }
    }

    @Test
    fun `inventory items get paged according to the request`() {
      inventoryService.stub {
        on { allInventoryItemAmounts(PageRequest.of(0, 2)) } doReturn
            PageImpl(
                listOf(
                    InventoryItemAmounts(1L, "1", 1),
                    InventoryItemAmounts(2L, "2", 2),
                ),
                PageRequest.of(0, 2),
                4,
            )
        on { allInventoryItemAmounts(PageRequest.of(1, 2)) } doReturn
            PageImpl(
                listOf(
                    InventoryItemAmounts(3L, "3", 3),
                    InventoryItemAmounts(4L, "4", 4),
                ),
                PageRequest.of(1, 2),
                4,
            )
      }

      webMvc
          .get("$lentItemsURL?page=0&size=2")
          .andExpect { status { isOk() } }
          .andExpect {
            content {
              json(
                  """
                  |{
                  |   "content":[
                  |       {"id":1,"name":"1","totalAmount":1,"lentAmount":0,"remainingAmount":1},
                  |       {"id":2,"name":"2","totalAmount":2,"lentAmount":0,"remainingAmount":2}
                  |   ],
                  |   "page":{"size":2,"number":0,"totalElements":4,"totalPages":2}
                  |}
                  """
                      .trimMargin(),
              )
            }
          }
      webMvc
          .get("$lentItemsURL?page=1&size=2")
          .andExpect { status { isOk() } }
          .andExpect {
            content {
              json(
                  """
                  |{
                  |   "content":[
                  |       {"id":3,"name":"3","totalAmount":3,"lentAmount":0,"remainingAmount":3},
                  |       {"id":4,"name":"4","totalAmount":4,"lentAmount":0,"remainingAmount":4}
                  |   ],
                  |   "page":{"size":2,"number":1,"totalElements":4,"totalPages":2}
                  |}
                  """
                      .trimMargin(),
              )
            }
          }
    }

    @Test
    fun `huge amount of data gets paged automatically using a default page size of 50`() {
      inventoryService.stub {
        on { allInventoryItemAmounts(PageRequest.of(0, 50)) } doReturn
            PageImpl(
                List(50) { InventoryItemAmounts(it.toLong(), "$it", it) },
                PageRequest.of(0, 50),
                150,
            )
      }

      webMvc
          .get(lentItemsURL)
          .andExpect { status { isOk() } }
          .andExpect {
            content {
              json(
                  """{
                        |   "content":[
                        |       ${fiftyInventoryItemsJson()}
                        |   ],
                        |   "page":{"size":50,"number":0,"totalElements":150,"totalPages":3}
                        |}"""
                      .trimMargin(),
              )
            }
          }
    }

    @Test
    fun `an invalid sort field produces a 400 and an appropriate error message`() {
      webMvc
          .get("$lentItemsURL?sort=doesNotExist")
          .andExpect { status { isBadRequest() } }
          .andExpect {
            content {
              json(
                  """
                  |{
                  |  "detail": "Invalid sort field: 'doesNotExist'. Allowed fields: [id, name, totalAmount]",
                  |  "status": 400,
                  |  "title": "Invalid Sort Parameter"
                  |}
                  """
                      .trimMargin(),
              )
            }
          }
    }

    private fun fiftyInventoryItemsJson() =
        List(50) {
              """{"id":$it,"name":"$it","totalAmount":$it,"lentAmount":0,"remainingAmount":$it}"""
            }
            .joinToString(",")
  }

  private val editableItemsURL = "/api/inventory/editable-items"

  @Nested
  inner class CreateInventoryItems {

    @Test
    fun `can create new inventory item`() {
      val item = NewInventoryItem("Flux Capacitor", 1)
      inventoryService.stub {
        on { createInventoryItem(item) } doReturn EditableInventoryItem(42, item.name, item.amount)
      }

      webMvc
          .post(editableItemsURL) {
            characterEncoding = UTF_8
            contentType = APPLICATION_JSON
            content = """{ "name": "Flux Capacitor", "totalAmount": 1 }"""
          }
          .andExpect {
            status { isCreated() }
            header { string("Location", "$editableItemsURL/42") }
            content { json("""{"id":42,"name":"Flux Capacitor","totalAmount":1}""") }
          }
    }

    @Test
    fun `missing body returns 400 BadRequest`() {
      webMvc.post(editableItemsURL).andExpect { status { isBadRequest() } }
    }
  }

  @Nested
  inner class ReadInventoryItems {
    @Test
    fun `can read inventory item`() {
      val item = EditableInventoryItem(42, "Flux Capacitor", 1)
      inventoryService.stub { on { readEditableItem(42) } doReturn item }

      webMvc.get("$editableItemsURL/42").andExpect {
        status { isOk() }
        content { json("""{"id":42,"name":"Flux Capacitor","totalAmount":1}""") }
      }
    }

    @Test
    fun `on non existing item returns 404 Not Found`() {
      inventoryService.stub { on { readEditableItem(42) } doReturn null }

      webMvc.get("$editableItemsURL/42").andExpect { status { isNotFound() } }
    }
  }

  @Nested
  inner class UpdateInventoryItems {
    @Test
    fun `can update inventory item`() {
      val item = EditableInventoryItem(42, "Flux Capacitor", 1)
      inventoryService.stub { on { updateEditableItem(item) } doReturn item }

      webMvc
          .put("$editableItemsURL/42") {
            characterEncoding = UTF_8
            contentType = APPLICATION_JSON
            content = """{ "id": 42, "name": "Flux Capacitor", "totalAmount": 1 }"""
          }
          .andExpect {
            status { isOk() }
            content { json("""{"id":42,"name":"Flux Capacitor","totalAmount":1}""") }
          }
    }

    @Test
    fun `inconsistent ids returns 400 Bad Request`() {
      webMvc
          .put("$editableItemsURL/42") {
            characterEncoding = UTF_8
            contentType = APPLICATION_JSON
            content = """{ "id": 4711, "name": "Bad ID", "totalAmount": 1 }"""
          }
          .andExpect {
            status { isBadRequest() }
            content {
              json(
                  """
                  |{
                  |  "detail": "id from request body (4711) does not equal id from path variable (42)",
                  |  "status": 400,
                  |  "title": "Inconsistent Request"
                  |}
                  """
                      .trimMargin(),
              )
            }
          }
    }

    @Test
    fun `trying to update a non existing item returns 404 Not Found`() {
      inventoryService.stub { on { itemWithIdNotExists(999) } doReturn true }

      webMvc
          .put("$editableItemsURL/999") {
            characterEncoding = UTF_8
            contentType = APPLICATION_JSON
            content = """{ "id": 999, "name": "Not existing", "totalAmount": 1 }"""
          }
          .andExpect { status { isNotFound() } }
    }
  }

  @Nested
  inner class DeleteInventoryItems {
    @Test
    fun `can delete an item`() {
      inventoryService.stub { on { deleteEditableItem(42) } doReturn Unit }

      webMvc.delete("$editableItemsURL/42").andExpect { status { isOk() } }
    }
  }
}
