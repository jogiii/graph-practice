package com.practice.solid;

import java.util.ArrayList;
import java.util.List;

// S: Single Responsibility Principle
// Ek class ka change hone ka sirf EK reason hona chahiye.
public class SingleResponsibility {

    // ❌ Bad: maths, printing aur saving teeno ek hi class mein.
    // DB, print format ya maths, kuch bhi badle, yahi class edit hogi.
    static class BadInvoice {
        final List<Double> lines;

        BadInvoice(List<Double> lines) { this.lines = lines; }

        double total() {
            double sum = 0;
            for (double l : lines) sum += l;
            return sum;
        }

        void print() { System.out.println("Total: " + total()); }

        void saveToDb() { System.out.println("INSERT INTO invoice ..."); }
    }

    // ✅ Good: har class ka ek hi kaam.
    record Invoice(List<Double> lines) {
        double total() { return lines.stream().mapToDouble(Double::doubleValue).sum(); }
    }

    static class InvoicePrinter {
        String format(Invoice invoice) { return "Total: " + invoice.total(); }

        void print(Invoice invoice) { System.out.println(format(invoice)); }
    }

    interface InvoiceRepository {
        void save(Invoice invoice);
    }

    static class InMemoryInvoiceRepository implements InvoiceRepository {
        final List<Invoice> saved = new ArrayList<>();

        public void save(Invoice invoice) { saved.add(invoice); }
    }

    public static void main(String[] args) {
        Invoice invoice = new Invoice(List.of(100.0, 50.0, 25.0));
        new InvoicePrinter().print(invoice);          // Total: 175.0
        new InMemoryInvoiceRepository().save(invoice);
    }
}
