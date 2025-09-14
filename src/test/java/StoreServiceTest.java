import org.example.*;
import org.example.Store;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class StoreServiceTest {

    private StoreService storeService;
    private List<Store> stores;
    private List<Product> products;
    private List<Warehouse> warehouses;
    private List<Sale> sales;

    @BeforeEach
    void setUp() {
        stores = Arrays.asList(
                new Store(1, "Пятерочка", "ул. Бассейная, 10", true),
                new Store(2, "Магнит", "ул. Ленина, 5", true),
                new Store(3, "Перекресток", "ул. Бассейная, 15", false),
                new Store(4, "Дикси", "ул. Гагарина, 20", true)
        );

        products = Arrays.asList(
                new Product(1, "Помидоры", "Овощи", 120.0),
                new Product(2, "Огурцы", "Овощи", 90.0),
                new Product(3, "Яблоки", "Фрукты", 80.0),
                new Product(4, "Молоко", "Молочные продукты", 70.0)
        );

        warehouses = Arrays.asList(
                new Warehouse(1, 1, 50),
                new Warehouse(1, 2, 30),
                new Warehouse(2, 1, 20),
                new Warehouse(3, 3, 100),
                new Warehouse(4, 4, 40)
        );

        sales = Arrays.asList(
                new Sale(1, 1, 1, 5, "2024-05-01"),
                new Sale(2, 1, 2, 3, "2024-05-01"),
                new Sale(3, 2, 1, 2, "2024-05-02"),
                new Sale(4, 3, 3, 10, "2024-05-03")
        );

        storeService = new StoreService(stores, products, warehouses, sales);
    }

    @Test
    void testFindOpenStoresOnBasseynaya() {
        List<Store> result = storeService.findOpenStoresOnBasseynaya();
        assertEquals(1, result.size());
        assertEquals("Пятерочка", result.get(0).getName());
        assertTrue(result.get(0).isOpen());
        assertTrue(result.get(0).getAddress().contains("Бассейная"));
    }

    @Test
    void testCalculateTotalTomatoStock() {
        int totalStock = storeService.calculateTotalTomatoStock();
        assertEquals(70, totalStock); // 50 (Пятерочка) + 20 (Магнит)
    }

    @Test
    void testFindProductsLowStock() {
        List<String> result = storeService.findProductsLowStock(50);
        assertEquals(3, result.size()); // Огурцы (30), Молоко (40), Помидоры в Магните (20) - но метод должен возвращать список строк
        assertTrue(result.get(0).contains("Огурцы") || result.get(0).contains("Молоко") || result.get(0).contains("20"));
    }

    @Test
    void testFindTopSellingProducts() {
        List<Product> topProducts = storeService.findTopSellingProducts(3);

        assertEquals(3, topProducts.size());
        // Правильный порядок: 1. Яблоки, 2. Помидоры, 3. Огурцы
        assertEquals("Яблоки", topProducts.get(0).getName());    // 10 продаж
        assertEquals("Помидоры", topProducts.get(1).getName());  // 7 продаж
        assertEquals("Огурцы", topProducts.get(2).getName());    // 3 продажи
    }

    @Test
    void testFindStoresWithoutFruits() {
        List<Store> result = storeService.findStoresWithoutFruits();
        assertEquals(3, result.size()); // Исправлено с 2 на 3
        assertTrue(result.stream().anyMatch(store -> store.getId() == 1)); // Пятерочка
        assertTrue(result.stream().anyMatch(store -> store.getId() == 2)); // Магнит
        assertTrue(result.stream().anyMatch(store -> store.getId() == 4)); // Дикси
        // Магазин 3 (Перекресток) не должен быть в результате
        assertFalse(result.stream().anyMatch(store -> store.getId() == 3));
    }

    @Test
    void testCalculateRevenuePerStoreMay2024() {
        Map<String, Double> revenueMap = storeService.calculateRevenuePerStoreMay2024();
        assertEquals(5 * 120.0 + 3 * 90.0, revenueMap.get("Пятерочка"), 0.01); // (5*120 + 3*90) = 600 + 270 = 870
        assertEquals(2 * 120.0, revenueMap.get("Магнит"), 0.01); // 2*120 = 240
        assertEquals(10 * 80.0, revenueMap.get("Перекресток"), 0.01); // 10*80 = 800
        assertNull(revenueMap.get("Дикси")); // No sales
    }

    @Test
    void testFindStoreWithWidestAssortment() {
        Store storeWithWidestAssortment = storeService.findStoreWithWidestAssortment();
        assertNotNull(storeWithWidestAssortment);
        assertEquals(1, storeWithWidestAssortment.getId()); // У Пятерочки 2 разных товара (помидоры и огурцы)
    }

    @Test
    void testFindProductsInStockButNotSold() {
        List<Product> unsoldProducts = storeService.findProductsInStockButNotSold();
        assertEquals(1, unsoldProducts.size());
        assertEquals("Молоко", unsoldProducts.get(0).getName()); // Молоко есть на складе (Дикси), но нет в продажах
    }

    @Test
    void testCalculateAveragePriceByCategory() {
        Map<String, Double> avgPriceByCategory = storeService.calculateAveragePriceByCategory();
        assertEquals((120.0 + 90.0) / 2, avgPriceByCategory.get("Овощи"), 0.01); // (120+90)/2 = 105
        assertEquals(80.0, avgPriceByCategory.get("Фрукты"), 0.01);
        assertEquals(70.0, avgPriceByCategory.get("Молочные продукты"), 0.01);
    }

    @Test
    void testFindStoresWithNoSalesLast2Days() {
        List<Store> result = storeService.findStoresWithNoSalesLast2Days("2024-05-04");

        System.out.println("Stores with no sales in last 2 days (from 2024-05-04):");
        result.forEach(store -> System.out.println(store.getId() + " - " + store.getName()));

        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(store -> store.getId() == 1)); // Пятерочка (последняя продажа 2024-05-01)
        assertTrue(result.stream().anyMatch(store -> store.getId() == 4)); // Дикси (нет продаж вообще)
        // Магазины с продажами 2024-05-02 и 2024-05-03 не должны попасть в результат
        assertFalse(result.stream().anyMatch(store -> store.getId() == 2)); // Магнит (2024-05-02)
        assertFalse(result.stream().anyMatch(store -> store.getId() == 3)); // Перекресток (2024-05-03)
    }

}