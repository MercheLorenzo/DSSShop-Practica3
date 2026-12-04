package es.ugr.dss.dssshop.model;

import org.junit.Test;

import static org.junit.Assert.*;

import java.math.BigDecimal;

public class CartTest {
    @Test
    public void addsAndRemoves() {
        Cart c = new Cart();
        Product p = new Product(1L, "Monitor", 9.95);
        c.add(p);
        c.add(p);
        assertEquals(2, c.count());
        assertEquals(new BigDecimal("19.90"), c.total());
        c.remove(1L);
        assertEquals(1, c.count());
        c.remove(1L);
        assertEquals(0, c.count());
    }

    @Test
    public void capAndClear() {
        Cart c = new Cart();
        Product p = new Product(1L, "Monitor", 1, 100);
        for (int i = 0; i < 99; i++) assertTrue(c.add(p));
        assertFalse(c.add(p));
        c.clear();
        assertEquals(0, c.count());
    }

    @Test
    public void orderOnlyIdsAndQuantities() {
        Cart c = new Cart();
        c.add(new Product(3L, "Monitor", 10));
        OrderRequest r = new OrderRequest("demo", c.lines());
        assertEquals(Long.valueOf(3), r.items.get(0).productId);
        assertEquals(1, r.items.get(0).quantity);
    }
}
