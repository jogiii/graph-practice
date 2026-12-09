package com.practice.solid;

import java.util.ArrayList;
import java.util.List;

// D: Dependency Inversion Principle
// High-level code abstraction (interface) pe depend kare, concrete class pe nahi.
// Dependency andar `new` se banao mat, bahar se pass karo (dependency injection).
public class DependencyInversion {

    // ❌ Bad: OrderService MySQL se chipka hua hai. DB badal nahi sakte, bina DB ke test nahi kar sakte.
    static class BadOrderService {
        private final MySqlOrderRepository repo = new MySqlOrderRepository();

        void place(String order) { repo.save(order); }
    }

    // ✅ Good: OrderService sirf interface jaanta hai. Implementation caller choose karta hai.
    interface OrderRepository {
        void save(String order);
    }

    static class MySqlOrderRepository implements OrderRepository {
        public void save(String order) { System.out.println("MySQL: INSERT " + order); }
    }

    static class InMemoryOrderRepository implements OrderRepository {
        final List<String> orders = new ArrayList<>();

        public void save(String order) { orders.add(order); }
    }

    static class OrderService {
        private final OrderRepository repo;

        OrderService(OrderRepository repo) { this.repo = repo; }

        void place(String order) { repo.save(order); }
    }

    public static void main(String[] args) {
        new OrderService(new MySqlOrderRepository()).place("order-1");   // production

        InMemoryOrderRepository testRepo = new InMemoryOrderRepository();
        new OrderService(testRepo).place("order-2");                     // test
        System.out.println("In-memory orders: " + testRepo.orders);
    }
}
