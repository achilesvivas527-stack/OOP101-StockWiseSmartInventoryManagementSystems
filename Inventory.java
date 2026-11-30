import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class Inventory {
    private ArrayList<Item> items;
    private double totalSales;
    private static final String FILE_NAME = "inventory.csv";

    public Inventory() {
        items = new ArrayList<>();
        totalSales = 0.0;
        if (!loadFromFile()) {
            seedSampleData();
            saveToFile();
        }
    }

    private void seedSampleData() {
        items.add(new Item("Fresh Milk 1L", 4, 85.00, LocalDate.now().plusDays(2), "2025-05-15", 20));
        items.add(new Item("Whole Wheat Bread", 15, 60.00, LocalDate.now().plusDays(5), "2025-05-12", 25));
        items.add(new Item("Canned Tuna", 3, 42.50, LocalDate.now().plusMonths(8), "2025-05-01", 50));
        items.add(new Item("Yogurt Cup", 10, 35.00, LocalDate.now().minusDays(1), "2025-05-05", 15));
        items.add(new Item("Organic Eggs (12s)", 12, 145.00, LocalDate.now().plusDays(10), "2025-05-10", 30));
    }

    public void addItem(Item newItem) {
        for (Item existing : items) {
            if (existing.getName().equalsIgnoreCase(newItem.getName().trim())) {
                throw new IllegalArgumentException("Item '" + newItem.getName() + "' already exists in inventory.");
            }
        }
        items.add(newItem);
        saveToFile();
    }

        public double sellItem(int index, int qtyToSell) throws Exception {
        if (index < 0 || index >= items.size()) {
            throw new IllegalArgumentException("Invalid item selected.");
        }
        Item item = items.get(index);
        if (item.isExpired()) {
            throw new IllegalStateException("Cannot sell expired item: " + item.getName());
        }
        item.deductStock(qtyToSell);
        double saleAmount = item.getPrice() * qtyToSell;
        totalSales += saleAmount;
        saveToFile();
        return saleAmount;
    }


    private void saveToFile() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            writer.println("TOTAL_SALES," + totalSales);
            for (Item item : items) {
                writer.println(String.join(",",
                        item.getName().replace(",", " "),
                        String.valueOf(item.getQuantity()),
                        String.valueOf(item.getPrice()),
                        item.getExpirationDate().toString(),
                        item.getEta().replace(",", " "),
                        String.valueOf(item.getAmountReceived())
                ));
            }
        } catch (IOException e) {
            System.err.println("Failed to save inventory: " + e.getMessage());
        }
    }

    private boolean loadFromFile() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return false;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String firstLine = reader.readLine();
            if (firstLine == null || !firstLine.startsWith("TOTAL_SALES,")) return false;
            totalSales = Double.parseDouble(firstLine.split(",")[1]);

            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 6) {
                    items.add(new Item(
                            parts[0],
                            Integer.parseInt(parts[1]),
                            Double.parseDouble(parts[2]),
                            LocalDate.parse(parts[3]),
                            parts[4],
                            Integer.parseInt(parts[5])
                    ));
                }
            }
            return true;
        } catch (Exception e) {
            items.clear();
            totalSales = 0.0;
            return false;
        }
    }

    public ArrayList<Item> getItems() {
        return items;
    }

    public double getTotalSales() {
        return totalSales;
    }

    public String checkAlerts() {
        StringBuilder alerts = new StringBuilder();
        for (Item item : items) {
            if (item.isExpired()) {
                alerts.append("• EXPIRED: ").append(item.getName())
                      .append(" (Expired on ").append(item.getExpirationDate()).append(")\n");
            } else if (item.isExpiringSoon()) {
                alerts.append("• EXPIRING SOON: ").append(item.getName())
                      .append(" (Expires on ").append(item.getExpirationDate()).append(")\n");
            }
            if (item.isLowStock()) {
                alerts.append("• LOW STOCK: ").append(item.getName())
                      .append(" (Only ").append(item.getQuantity()).append(" left)\n");
            }
        }
        return alerts.toString();
    }
}
