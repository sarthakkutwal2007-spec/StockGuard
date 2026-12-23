
package com.inventory.model;

// OOP: Supplier entity

public class Supplier {

    private final int id;
    private String name;
    private String phone;
    private String address;

    public Supplier(int id, String name,
                    String phone, String address) {

        if (id <= 0)
            throw new IllegalArgumentException("Invalid supplier ID");

        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Supplier name required");

        this.id = id;
        this.name = name.trim();
        this.phone = phone == null ? "" : phone.trim();
        this.address = address == null ? "" : address.trim();
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }

    public void update(String name, String phone, String address) {

        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Name required");

        this.name = name.trim();
        this.phone = phone == null ? "" : phone.trim();
        this.address = address == null ? "" : address.trim();
    }

    @Override
    public String toString() {

        return "Supplier ID=" + id +
                " | Name=" + name +
                " | Phone=" + phone +
                " | Address=" + address;
    }
}
