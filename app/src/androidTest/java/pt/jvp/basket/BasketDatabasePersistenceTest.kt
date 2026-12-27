package pt.jvp.basket

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import pt.jvp.basket.data.RoomShoppingItemRepository
import pt.jvp.basket.data.RoomStoreRepository
import pt.jvp.basket.data.local.BasketDatabase
import pt.jvp.basket.domain.ShoppingList
import pt.jvp.basket.domain.model.StoreListFilter

@RunWith(AndroidJUnit4::class)
class BasketDatabasePersistenceTest {
    private lateinit var context: Context
    private var database: BasketDatabase? = null

    @Before
    fun setUp() {
        context = InstrumentationRegistry.getInstrumentation().targetContext
        context.deleteDatabase(TEST_DB_NAME)
    }

    @After
    fun tearDown() {
        database?.close()
        database = null
        context.deleteDatabase(TEST_DB_NAME)
    }

    @Test
    fun reopen_restoresItemsStoresAndOrder() {
        val shoppingList = openShoppingList()
        val continente = shoppingList.addStore("Continente")!!
        val pingodoce = shoppingList.addStore("Pingo Doce")!!
        shoppingList.addItem("Leite", "2", continente.id)
        shoppingList.addItem("Pão")
        val bananas = shoppingList.addItem("Bananas", storeId = pingodoce.id)!!
        shoppingList.setPurchased(bananas.id, true)
        shoppingList.moveItem(fromIndex = 0, toIndex = 2)

        val expectedItems = shoppingList.items
        val expectedStores = shoppingList.stores
        reopenDatabase()

        val restored = openShoppingList()
        assertEquals(expectedStores, restored.stores)
        assertEquals(listOf("Continente", "Pingo Doce"), restored.stores.map { it.name })
        assertEquals(expectedItems, restored.items)
        assertEquals(listOf("Pão", "Bananas", "Leite"), restored.items.map { it.name })
        assertEquals("2", restored.items.first { it.name == "Leite" }.quantity)
        assertTrue(restored.items.first { it.name == "Bananas" }.isPurchased)
        assertEquals(continente.id, restored.items.first { it.name == "Leite" }.storeId)
        assertNull(restored.items.first { it.name == "Pão" }.storeId)
        assertEquals(listOf(0, 1, 2), restored.items.map { it.order })
    }

    @Test
    fun reopen_allowsEditingDeletingReorderingAndPurchasing() {
        val shoppingList = openShoppingList()
        shoppingList.addItem("Leite")
        shoppingList.addItem("Pão")
        shoppingList.addItem("Bananas")
        reopenDatabase()

        val restored = openShoppingList()
        val leite = restored.items.first { it.name == "Leite" }
        restored.updateItem(leite.id, "Leite magro", "1")
        restored.togglePurchased(leite.id)
        restored.moveItem(fromIndex = 2, toIndex = 0)
        val pao = restored.items.first { it.name == "Pão" }
        restored.removeItem(pao.id)

        assertEquals(listOf("Bananas", "Leite magro"), restored.items.map { it.name })
        assertEquals("1", restored.items.first { it.name == "Leite magro" }.quantity)
        assertTrue(restored.items.first { it.name == "Leite magro" }.isPurchased)
        assertFalse(restored.items.first { it.name == "Bananas" }.isPurchased)

        reopenDatabase()
        val afterSecondReopen = openShoppingList()
        assertEquals(listOf("Bananas", "Leite magro"), afterSecondReopen.items.map { it.name })
        assertEquals("1", afterSecondReopen.items.first { it.name == "Leite magro" }.quantity)
        assertTrue(afterSecondReopen.items.first { it.name == "Leite magro" }.isPurchased)
    }

    @Test
    fun reopen_keepsClearedStoreIdAfterStoreDeletion() {
        val shoppingList = openShoppingList()
        val store = shoppingList.addStore("Continente")!!
        shoppingList.addItem("Leite", storeId = store.id)
        shoppingList.addItem("Pão")
        shoppingList.removeStore(store.id)
        reopenDatabase()

        val restored = openShoppingList()
        assertTrue(restored.stores.isEmpty())
        assertEquals(listOf("Leite", "Pão"), restored.items.map { it.name })
        assertNull(restored.items.first { it.name == "Leite" }.storeId)
        assertEquals(
            listOf("Leite", "Pão"),
            restored.itemsMatching(StoreListFilter.WithoutStore).map { it.name },
        )
    }

    private fun openShoppingList(): ShoppingList {
        val db = database ?: openDatabase().also { database = it }
        return ShoppingList(
            itemRepository = RoomShoppingItemRepository(db.shoppingItemDao()),
            storeRepository = RoomStoreRepository(db.storeDao()),
        )
    }

    private fun reopenDatabase() {
        database?.close()
        database = openDatabase()
    }

    private fun openDatabase(): BasketDatabase {
        return Room.databaseBuilder(
            context,
            BasketDatabase::class.java,
            TEST_DB_NAME,
        ).build()
    }

    private companion object {
        const val TEST_DB_NAME = "basket-persistence-test.db"
    }
}
