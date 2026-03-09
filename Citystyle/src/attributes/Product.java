package attributes;
import java.util.ArrayList;
import java.util.List;

public class Product {
    private int id;
    private String brand, model;
    private Category category;
    private double price, discount;
    private List<StockItem> stockVariations = new ArrayList<>();

    public Product(int id, String brand, String model, Category category, double price, double discount) {
        this.id = id;
        this.brand = brand;
        this.model = model;
        this.category = category;
        this.price = price;
        this.discount = discount;
    }

    public void addStock(StockItem item) {
        stockVariations.add(item);
    }

    public int getId() {
        return id;
    }

    public Category getCategory() {
        return category;
    }

    public String getFullName() {
        return brand + " " + model;
    }

    public String getBrand() {
        return brand;
    }

    public String getModel() {
        return model;
    }

    public double getPrice() {
        return price;
    }

    public double getDiscount() {
        return discount;
    }

    public int getTotalStock() {
        return stockVariations.stream().mapToInt(StockItem::getQuantity).sum();
    }

    public List<StockItem> getStockVariations() {
        return stockVariations;
    }
}

