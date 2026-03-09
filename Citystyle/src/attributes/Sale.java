package attributes;
public class Sale {
    private int id;
    private String itemName;
    private int qty;
    private double total;
    private String method;

    public Sale(int id, Product p, int qty, String method) {
        this.id = id;
        this.itemName = p.getFullName();
        this.qty = qty;
        this.method = method;
        double subtotal = p.getPrice() * qty;
        this.total = subtotal - (subtotal * (p.getDiscount() / 100));
    }

    public Object[] toRow() {
        return new Object[]{id, itemName, qty, String.format("$%.2f", total), method};
    }

    public double getTotalValue() {
        return total;
    }
}

