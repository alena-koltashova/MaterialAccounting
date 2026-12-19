package ru.course.materialaccounting;

public class Material {
    public long id;
    public String name, category, unit;
    public double quantity, minQuantity, price;
    public Material(long id, String name, String category, String unit, double quantity, double minQuantity, double price) {
        this.id=id; this.name=name; this.category=category; this.unit=unit;
        this.quantity=quantity; this.minQuantity=minQuantity; this.price=price;
    }
}
