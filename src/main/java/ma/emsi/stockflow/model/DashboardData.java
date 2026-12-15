package ma.emsi.stockflow.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record DashboardData(List<Product> products, List<Movement> movements) {
    public DashboardData {
        products = List.copyOf(products);
        movements = List.copyOf(movements);
    }
    public record Product(String reference, String name, String category, int quantity,
                          int threshold, BigDecimal unitPrice) {}
    public record Movement(LocalDate date, String product, boolean entry, int quantity) {}

    public static DashboardData demo(LocalDate today) {
        return new DashboardData(List.of(
            new Product("INF-001", "Clavier sans fil", "Informatique", 35, 10, new BigDecimal("180")),
            new Product("INF-002", "Écran 24 pouces", "Informatique", 8, 10, new BigDecimal("1250")),
            new Product("INF-003", "Souris optique", "Informatique", 48, 15, new BigDecimal("90")),
            new Product("BUR-001", "Papier A4", "Bureau", 120, 25, new BigDecimal("55")),
            new Product("BUR-002", "Stylos bleus", "Bureau", 18, 20, new BigDecimal("5")),
            new Product("ACC-001", "Câble HDMI", "Accessoires", 24, 10, new BigDecimal("75")),
            new Product("ACC-002", "Adaptateur USB-C", "Accessoires", 0, 5, new BigDecimal("140"))
        ), List.of(
            new Movement(today, "Clavier sans fil", true, 15),
            new Movement(today, "Écran 24 pouces", false, 4),
            new Movement(today.minusDays(1), "Papier A4", true, 40),
            new Movement(today.minusDays(2), "Souris optique", false, 12),
            new Movement(today.minusDays(3), "Câble HDMI", true, 20),
            new Movement(today.minusDays(4), "Stylos bleus", false, 22),
            new Movement(today.minusDays(5), "Clavier sans fil", true, 10),
            new Movement(today.minusDays(6), "Papier A4", false, 15)
        ));
    }
}
