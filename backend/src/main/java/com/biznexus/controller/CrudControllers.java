package com.biznexus.controller;

import com.biznexus.model.*;
import com.biznexus.repository.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class CrudControllers {
    private final ProductRepository products;
    private final AppUserRepository users;
    private final CustomerRepository customers;
    private final SupplierRepository suppliers;
    private final SalesOrderRepository orders;

    public CrudControllers(ProductRepository products, AppUserRepository users,
            CustomerRepository customers, SupplierRepository suppliers, SalesOrderRepository orders) {
        this.products = products; this.users = users; this.customers = customers;
        this.suppliers = suppliers; this.orders = orders;
    }

    @GetMapping("/health") public Map<String, String> health() {
        return Map.of("status", "UP", "application", "BizNexus API");
    }

    @GetMapping("/products") public Object allProducts() { return products.findAll(); }
    @PostMapping("/products") @ResponseStatus(HttpStatus.CREATED)
    public Product addProduct(@Valid @RequestBody Product p) { return products.save(p); }
    @PutMapping("/products/{id}") public Product updateProduct(@PathVariable Long id, @Valid @RequestBody Product p) {
        Product old = products.findById(id).orElseThrow(() -> notFound("Product"));
        p.setId(old.getId()); return products.save(p);
    }
    @DeleteMapping("/products/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable Long id) { products.deleteById(id); }
    @GetMapping("/products/low-stock") public Object lowStock() {
        return products.findAll().stream().filter(p -> p.getQuantity() != null &&
            p.getReorderLevel() != null && p.getQuantity() <= p.getReorderLevel()).toList();
    }

    @GetMapping("/users") public Object allUsers() { return users.findAll(); }
    @PostMapping("/users") @ResponseStatus(HttpStatus.CREATED)
    public AppUser addUser(@Valid @RequestBody AppUser u) { return users.save(u); }
    @PutMapping("/users/{id}") public AppUser updateUser(@PathVariable Long id, @Valid @RequestBody AppUser u) {
        AppUser old = users.findById(id).orElseThrow(() -> notFound("User"));
        u.setId(old.getId()); return users.save(u);
    }
    @DeleteMapping("/users/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteUser(@PathVariable Long id) { users.deleteById(id); }

    @GetMapping("/customers") public Object allCustomers() { return customers.findAll(); }
    @PostMapping("/customers") @ResponseStatus(HttpStatus.CREATED)
    public Customer addCustomer(@Valid @RequestBody Customer c) { return customers.save(c); }
    @PutMapping("/customers/{id}") public Customer updateCustomer(@PathVariable Long id, @Valid @RequestBody Customer c) {
        Customer old = customers.findById(id).orElseThrow(() -> notFound("Customer"));
        c.setId(old.getId()); return customers.save(c);
    }
    @DeleteMapping("/customers/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteCustomer(@PathVariable Long id) { customers.deleteById(id); }

    @GetMapping("/suppliers") public Object allSuppliers() { return suppliers.findAll(); }
    @PostMapping("/suppliers") @ResponseStatus(HttpStatus.CREATED)
    public Supplier addSupplier(@Valid @RequestBody Supplier s) { return suppliers.save(s); }
    @PutMapping("/suppliers/{id}") public Supplier updateSupplier(@PathVariable Long id, @Valid @RequestBody Supplier s) {
        Supplier old = suppliers.findById(id).orElseThrow(() -> notFound("Supplier"));
        s.setId(old.getId()); return suppliers.save(s);
    }
    @DeleteMapping("/suppliers/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteSupplier(@PathVariable Long id) { suppliers.deleteById(id); }

    @GetMapping("/orders") public Object allOrders() { return orders.findAll(); }
    @PostMapping("/orders") @ResponseStatus(HttpStatus.CREATED)
    public SalesOrder addOrder(@Valid @RequestBody SalesOrder o) {
        Product product = products.findAll().stream()
            .filter(p -> p.getName().equalsIgnoreCase(o.getProductName())).findFirst()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product not found"));
        if (product.getQuantity() == null || product.getQuantity() < o.getQuantity())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insufficient stock");
        product.setQuantity(product.getQuantity() - o.getQuantity());
        if (o.getTotalAmount() == null) o.setTotalAmount(
            (product.getPrice() == null ? BigDecimal.ZERO : product.getPrice()).multiply(BigDecimal.valueOf(o.getQuantity())));
        products.save(product);
        return orders.save(o);
    }
    @PutMapping("/orders/{id}/status") public SalesOrder updateOrderStatus(@PathVariable Long id, @RequestBody Map<String,String> body) {
        SalesOrder o = orders.findById(id).orElseThrow(() -> notFound("Order"));
        o.setStatus(body.getOrDefault("status", o.getStatus())); return orders.save(o);
    }

    @GetMapping("/dashboard") public Map<String, Object> dashboard() {
        var productList = products.findAll();
        var orderList = orders.findAll();
        BigDecimal revenue = orderList.stream().filter(o -> !"CANCELLED".equalsIgnoreCase(o.getStatus()))
            .map(o -> o.getTotalAmount() == null ? BigDecimal.ZERO : o.getTotalAmount())
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        long stockUnits = productList.stream().mapToLong(p -> p.getQuantity() == null ? 0 : p.getQuantity()).sum();
        long lowStockCount = productList.stream().filter(p -> p.getQuantity() != null && p.getReorderLevel() != null && p.getQuantity() <= p.getReorderLevel()).count();
        return Map.of("products", productList.size(), "users", users.count(), "customers", customers.count(),
            "suppliers", suppliers.count(), "orders", orderList.size(), "stockUnits", stockUnits,
            "lowStock", lowStockCount, "revenue", revenue);
    }

    private ResponseStatusException notFound(String type) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, type + " not found");
    }
}
