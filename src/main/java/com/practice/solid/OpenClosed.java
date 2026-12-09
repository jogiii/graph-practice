package com.practice.solid;

// O: Open/Closed Principle
// Extension ke liye open, modification ke liye closed.
// Naya behaviour = naya code add karo, chalta hua code edit mat karo.
public class OpenClosed {

    // ❌ Bad: har naye discount type ke liye ye method edit karna padega.
    static class BadCheckout {
        double apply(String type, double amount) {
            if (type.equals("PERCENT")) return amount * 0.9;
            else if (type.equals("FLAT")) return amount - 50;
            return amount;
        }
    }

    // ✅ Good: Checkout kabhi nahi badalta. Naya discount = nayi class.
    interface Discount {
        double apply(double amount);
    }

    record PercentDiscount(double pct) implements Discount {
        public double apply(double amount) { return amount * (1 - pct / 100); }
    }

    record FlatDiscount(double off) implements Discount {
        public double apply(double amount) { return Math.max(0, amount - off); }
    }

    record NoDiscount() implements Discount {
        public double apply(double amount) { return amount; }
    }

    static class Checkout {
        double total(double amount, Discount discount) { return discount.apply(amount); }
    }

    public static void main(String[] args) {
        Checkout checkout = new Checkout();
        System.out.println(checkout.total(200, new PercentDiscount(10))); // 180.0
        System.out.println(checkout.total(200, new FlatDiscount(50)));    // 150.0
        System.out.println(checkout.total(200, new NoDiscount()));        // 200.0
    }
}
