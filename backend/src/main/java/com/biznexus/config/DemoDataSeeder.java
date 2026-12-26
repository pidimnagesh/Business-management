package com.biznexus.config;

import com.biznexus.model.AppUser;
import com.biznexus.model.Customer;
import com.biznexus.model.Product;
import com.biznexus.model.Supplier;
import com.biznexus.repository.AppUserRepository;
import com.biznexus.repository.CustomerRepository;
import com.biznexus.repository.ProductRepository;
import com.biznexus.repository.SupplierRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.math.BigDecimal;

@Configuration
public class DemoDataSeeder {
    @Bean
    CommandLineRunner seedDemoData(ProductRepository products, AppUserRepository users,
                                   CustomerRepository customers, SupplierRepository suppliers) {
        return args -> {
            if (products.count() == 0) {
                products.save(product("Wireless Mouse", "ACC-1001", "Accessories", "799.00", 42, 10));
                products.save(product("Mechanical Keyboard", "ACC-1002", "Accessories", "2499.00", 8, 10));
                products.save(product("27-inch Monitor", "DSP-2001", "Displays", "15999.00", 16, 5));
                products.save(product("USB-C Hub", "ACC-1003", "Accessories", "1899.00", 4, 8));
                products.save(product("Business Laptop", "CMP-3001", "Computers", "64999.00", 12, 4));
            }
            if (users.count() == 0) {
                AppUser admin = new AppUser(); admin.setFullName("Business Admin"); admin.setEmail("admin@biznexus.local"); admin.setRole("ADMIN"); admin.setPhone("9000000001"); admin.setStatus("ACTIVE"); users.save(admin);
                AppUser manager = new AppUser(); manager.setFullName("Operations Manager"); manager.setEmail("manager@biznexus.local"); manager.setRole("MANAGER"); manager.setPhone("9000000002"); manager.setStatus("ACTIVE"); users.save(manager);
            }
            if (customers.count() == 0) {
                Customer c = new Customer(); c.setName("Aarav Enterprises"); c.setEmail("contact@aarav.example"); c.setPhone("9000000011"); c.setAddress("Hyderabad, Telangana"); customers.save(c);
                Customer c2 = new Customer(); c2.setName("Northstar Solutions"); c2.setEmail("hello@northstar.example"); c2.setPhone("9000000012"); c2.setAddress("Bengaluru, Karnataka"); customers.save(c2);
            }
            if (suppliers.count() == 0) {
                Supplier s = new Supplier(); s.setName("PrimeTech Distribution"); s.setContactPerson("Ravi Kumar"); s.setEmail("sales@primetech.example"); s.setPhone("9000000021"); s.setAddress("Hyderabad, Telangana"); suppliers.save(s);
                Supplier s2 = new Supplier(); s2.setName("Vertex Components"); s2.setContactPerson("Meera Shah"); s2.setEmail("orders@vertex.example"); s2.setPhone("9000000022"); s2.setAddress("Pune, Maharashtra"); suppliers.save(s2);
            }
        };
    }

    private Product product(String name, String sku, String category, String price, int quantity, int reorderLevel) {
        Product p = new Product(); p.setName(name); p.setSku(sku); p.setCategory(category);
        p.setPrice(new BigDecimal(price)); p.setQuantity(quantity); p.setReorderLevel(reorderLevel); return p;
    }
}
