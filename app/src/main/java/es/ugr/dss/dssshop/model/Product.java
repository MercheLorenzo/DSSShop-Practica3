package es.ugr.dss.dssshop.model;

public class Product {
    public Long id;
    public String name;
    public double price;
    public int stock = 20;

    public Product(Long id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }

    public Product(Long id, String name, double price, int stock) {
        this(id, name, price);
        this.stock = stock;
    }
}
