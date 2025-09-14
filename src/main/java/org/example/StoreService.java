package org.example;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class StoreService {

    private List<org.example.Store> stores;
    private List<Product> products;
    private List<Warehouse> warehouses;
    private List<Sale> sales;

    public StoreService(List<org.example.Store> stores, List<Product> products, List<Warehouse> warehouses, List<Sale> sales) {
        this.stores = stores;
        this.products = products;
        this.warehouses = warehouses;
        this.sales = sales;
    }

    public List<org.example.Store> findOpenStoresOnBasseynaya() {
        return stores.stream()
                .filter(org.example.Store::isOpen)
                .filter(store -> store.getAddress().contains("Бассейная"))
                .collect(Collectors.toList());
    }

    public int calculateTotalTomatoStock() {
        return warehouses.stream()
                .filter(warehouse -> warehouse.getProductId() == 1) // ID помидоров = 1
                .mapToInt(Warehouse::getQuantity)
                .sum();
    }

    public List<String> findProductsLowStock(int threshold) {
        return warehouses.stream()
                .filter(warehouse -> warehouse.getQuantity() < threshold)
                .map(warehouse -> {
                    Product product = findProductById(warehouse.getProductId());
                    return product.getName() + " (Остаток: " + warehouse.getQuantity() + ") в магазине ID: " + warehouse.getStoreId();
                })
                .collect(Collectors.toList());
    }

    private Product findProductById(int id) {
        return products.stream().filter(p -> p.getId() == id).findFirst().orElse(null);
    }

    public List<Product> findTopSellingProducts(int limit) {
        Map<Integer, Integer> productSales = sales.stream()
                .collect(Collectors.groupingBy(Sale::getProductId,
                        Collectors.summingInt(Sale::getQuantity)));

        return productSales.entrySet().stream()
                .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue())) // Сортировка по убыванию quantity
                .limit(limit)
                .map(entry -> findProductById(entry.getKey()))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    public List<org.example.Store> findStoresWithoutFruits() {

        Set<Integer> fruitProductIds = products.stream()
                .filter(product -> "Фрукты".equals(product.getCategory()))
                .map(Product::getId)
                .collect(Collectors.toSet());

        Set<Integer> storesWithFruits = warehouses.stream()
                .filter(warehouse -> fruitProductIds.contains(warehouse.getProductId()))
                .map(Warehouse::getStoreId)
                .collect(Collectors.toSet());

        return stores.stream()
                .filter(store -> !storesWithFruits.contains(store.getId()))
                .collect(Collectors.toList());
    }

    public Map<String, Double> calculateRevenuePerStoreMay2024() {
        Map<Integer, Product> productMap = products.stream()
                .collect(Collectors.toMap(Product::getId, product -> product));

        return sales.stream()
                .filter(sale -> sale.getDate().getMonthValue() == 5 && sale.getDate().getYear() == 2024)
                .collect(Collectors.groupingBy(sale -> {
                    org.example.Store store = findStoreById(sale.getStoreId());
                    return store != null ? store.getName() : "Unknown";
                }, Collectors.summingDouble(sale -> {
                    Product product = productMap.get(sale.getProductId());
                    return product != null ? sale.getQuantity() * product.getPrice() : 0;
                })));
    }

    private org.example.Store findStoreById(int id) {
        return stores.stream().filter(s -> s.getId() == id).findFirst().orElse(null);
    }

    public org.example.Store findStoreWithWidestAssortment() {
        Map<Integer, Long> storeProductCount = warehouses.stream()
                .collect(Collectors.groupingBy(Warehouse::getStoreId,
                        Collectors.counting()));

        Optional<Map.Entry<Integer, Long>> maxEntry = storeProductCount.entrySet().stream()
                .max(Map.Entry.comparingByValue());

        if (maxEntry.isPresent()) {
            int storeId = maxEntry.get().getKey();
            return findStoreById(storeId);
        }
        return null;
    }

    public List<Product> findProductsInStockButNotSold() {
        Set<Integer> soldProductIds = sales.stream()
                .map(Sale::getProductId)
                .collect(Collectors.toSet());

        Set<Integer> productsInStock = warehouses.stream()
                .map(Warehouse::getProductId)
                .collect(Collectors.toSet());

        return productsInStock.stream()
                .filter(productId -> !soldProductIds.contains(productId))
                .map(this::findProductById)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    public Map<String, Double> calculateAveragePriceByCategory() {
        return products.stream()
                .collect(Collectors.groupingBy(Product::getCategory,
                        Collectors.averagingDouble(Product::getPrice)));
    }

    public List<org.example.Store> findStoresWithNoSalesLast2Days(String currentDateStr) {
        LocalDate currentDate = LocalDate.parse(currentDateStr);
        LocalDate twoDaysAgo = currentDate.minusDays(2);

        Set<Integer> storesWithRecentSales = sales.stream()
                .filter(sale -> !sale.getDate().isBefore(twoDaysAgo)) // Дата >= twoDaysAgo
                .map(Sale::getStoreId)
                .collect(Collectors.toSet());

        return stores.stream()
                .filter(store -> !storesWithRecentSales.contains(store.getId()))
                .collect(Collectors.toList());
    }

}