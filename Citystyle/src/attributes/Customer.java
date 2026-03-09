package attributes;

public class Customer {
    private int id;
    private String name;
    private String phone;
    private String address;
    private int loyaltyPoints;

    public Customer(int id, String name, String phone, String address, int loyaltyPoints) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.loyaltyPoints = loyaltyPoints;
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

    public int getLoyaltyPoints() {
        return loyaltyPoints;
    }

    public void setLoyaltyPoints(int points) {
        this.loyaltyPoints = points;
    }
}
