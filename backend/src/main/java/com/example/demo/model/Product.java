package com.example.demo.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
// import lombok.Getter;
// import lombok.NoArgsConstructor;
// import lombok.Setter;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

// modelo de producto 

@Entity
// @Getter
// @Setter
// @NoArgsConstructor -> no me funcionaban entonces los hice yo
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @jakarta.validation.constraints.Size(max=255)
    private String name;

    @NotNull(message = "El precio es obligatorio")
    @Positive(message = "El precio debe ser mayor que 0")
    @jakarta.validation.constraints.DecimalMax("1000000.00")
    private double price;
    @jakarta.validation.constraints.Min(0)
    @jakarta.validation.constraints.Max(100000)
    @jakarta.persistence.Column(nullable=false, columnDefinition="integer default 20")
    private int stock=20;
    public int getStock(){return stock;}
    public void setStock(int stock){this.stock=stock;}

    public Product() {
    }

    public Product(Long id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }
}
