package com.practice.solid;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SolidPrinciplesTest {

    @Test
    void singleResponsibility_eachClassDoesOneJob() {
        var invoice = new SingleResponsibility.Invoice(List.of(100.0, 50.0, 25.0));
        assertEquals(175.0, invoice.total());
        assertEquals("Total: 175.0", new SingleResponsibility.InvoicePrinter().format(invoice));

        var repo = new SingleResponsibility.InMemoryInvoiceRepository();
        repo.save(invoice);
        assertEquals(List.of(invoice), repo.saved);
    }

    @Test
    void openClosed_newDiscountWithoutChangingCheckout() {
        var checkout = new OpenClosed.Checkout();
        assertEquals(180.0, checkout.total(200, new OpenClosed.PercentDiscount(10)), 1e-9);
        assertEquals(150.0, checkout.total(200, new OpenClosed.FlatDiscount(50)));
        assertEquals(0.0, checkout.total(30, new OpenClosed.FlatDiscount(50)));
        assertEquals(200.0, checkout.total(200, new OpenClosed.NoDiscount()));
    }

    @Test
    void liskov_badSubtypeBreaksCallerGoodDesignDoesNot() {
        assertThrows(UnsupportedOperationException.class,
                () -> LiskovSubstitution.badMigrate(List.of(new LiskovSubstitution.BadPenguin())));

        assertEquals("Sparrow is flying", new LiskovSubstitution.Sparrow().fly());
        assertEquals("Penguin", new LiskovSubstitution.Penguin().name());
    }

    @Test
    void interfaceSegregation_robotOnlyImplementsWhatItUses() {
        assertThrows(UnsupportedOperationException.class, () -> new InterfaceSegregation.BadRobot().eat());

        InterfaceSegregation.Workable robot = new InterfaceSegregation.Robot();
        assertEquals("Robot working", robot.work());
        assertEquals("Human eating", new InterfaceSegregation.Human().eat());
    }

    @Test
    void dependencyInversion_serviceWorksWithAnyRepository() {
        var repo = new DependencyInversion.InMemoryOrderRepository();
        new DependencyInversion.OrderService(repo).place("order-1");
        assertEquals(List.of("order-1"), repo.orders);
    }
}
