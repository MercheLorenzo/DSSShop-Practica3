package es.ugr.dss.dssshop.model;

public class CartLine {
    public Product product;
    public int quantity;

    public CartLine(Product p, int q) {
        product = p;
        quantity = q;
    }
}
