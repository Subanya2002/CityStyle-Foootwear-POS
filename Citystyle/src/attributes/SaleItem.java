package attributes;
public class SaleItem {
    private int stockId;
    private String productName;
    private String size;
    private String color;
    private int quantity;
    private double price;
    private double originalPrice;
    private boolean pendingDiscount = false;

    public SaleItem(int stockId, String productName, String size, String color, int quantity, double price) {
        this.stockId = stockId;
        this.productName = productName;
        this.size = size;
        this.color = color;
        this.quantity = quantity;
        this.price = price;
        this.originalPrice = price;
    }

    public double getOriginalPrice() {
        return originalPrice;
    }

    public int getStockId() {
        return stockId;
    }

    public String getProductName() {
        return productName;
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

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public double getPrice() {
        return price;
    }

    public double getSubtotal() {
        return price * quantity;
    }

    public boolean isPendingDiscount() {
        return pendingDiscount;
    }

    public void setPendingDiscount(boolean pendingDiscount) {
        this.pendingDiscount = pendingDiscount;
    }
}

