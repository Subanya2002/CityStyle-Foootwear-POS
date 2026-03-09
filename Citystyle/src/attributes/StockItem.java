package attributes;
public class StockItem {
    private int id;
    private int productId;
    private String size;
    private String color;
    private int quantity;
    private int reorderThreshold;

    public StockItem(int id, int productId, String size, String color, int qty, int threshold) {
        this.id = id;
        this.productId = productId;
        this.size = size;
        this.color = color;
        this.quantity = qty;
        this.reorderThreshold = threshold;
    }

    public int getId() {
        return id;
    }

    public String getSize() {
        return size;
    }

    public String getColor() {
        return color;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getReorderThreshold() {
        return reorderThreshold;
    }

    public void setQuantity(int q) {
        this.quantity = q;
    }

    public void deduct(int qty) {
        this.quantity -= qty;
    }
}

