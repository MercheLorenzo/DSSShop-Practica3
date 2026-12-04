package es.ugr.dss.dssshop.model;

import java.util.*;

public class OrderRequest {
    public String requestId;
    public List<Line> items = new ArrayList<>();

    public OrderRequest(String id, List<CartLine> cart) {
        requestId = id;
        for (CartLine l : cart) items.add(new Line(l.product.id, l.quantity));
    }

    public static class Line {
        public Long productId;
        public int quantity;

        Line(Long id, int q) {
            productId = id;
            quantity = q;
        }
    }
}
