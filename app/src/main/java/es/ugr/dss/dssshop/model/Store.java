package es.ugr.dss.dssshop.model;

public class Store {
    public long id;
    public String name;
    public double latitude, longitude;
    public String address;

    public String displayAddress() {
        return address == null || address.trim().isEmpty()
                ? "Dirección no disponible" : address;
    }
}
