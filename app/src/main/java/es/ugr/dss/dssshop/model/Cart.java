package es.ugr.dss.dssshop.model;

import java.util.*;
import java.math.*;

public class Cart {
    private final List<CartLine> lines = new ArrayList<>();

    public Cart() {
    }

    public Cart(List<CartLine> saved) {
        if (saved != null) lines.addAll(saved);
    }

    public List<CartLine> lines() {
        return new ArrayList<>(lines);
    }

    public boolean add(Product p) {
        if (p.stock < 1) return false;
        for (CartLine l : lines)
            if (l.product.id.equals(p.id)) {
                if (l.quantity >= 99 || l.quantity >= p.stock) return false;
                l.product = p;
                l.quantity++;
                return true;
            }
        if (lines.size() >= 100) return false;
        lines.add(new CartLine(p, 1));
        return true;
    }

    public void remove(Long id) {
        for (Iterator<CartLine> i = lines.iterator(); i.hasNext(); ) {
            CartLine l = i.next();
            if (l.product.id.equals(id)) {
                if (--l.quantity == 0) i.remove();
                return;
            }
        }
    }

    public void clear() {
        lines.clear();
    }

    public int count() {
        int n = 0;
        for (CartLine l : lines) n += l.quantity;
        return n;
    }

    public BigDecimal total() {
        BigDecimal t = BigDecimal.ZERO;
        for (CartLine l : lines)
            t = t.add(BigDecimal.valueOf(l.product.price).setScale(2, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(l.quantity)));
        return t;
    }
}
