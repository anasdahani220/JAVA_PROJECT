package ma.emsi.stockflow.service;

import ma.emsi.stockflow.model.DashboardData;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public final class DashboardService {
    private final DashboardData data;

    public DashboardService(DashboardData data) { this.data = data; }
    public int productCount() { return data.products().size(); }
    public int totalUnits() {
        return data.products().stream().mapToInt(DashboardData.Product::quantity).sum();
    }
    public BigDecimal stockValue() {
        return data.products().stream()
                .map(p -> p.unitPrice().multiply(BigDecimal.valueOf(p.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    public List<DashboardData.Product> lowStock() {
        return data.products().stream().filter(p -> p.quantity() <= p.threshold())
                .sorted(Comparator.comparingInt(DashboardData.Product::quantity))
                .toList();
    }
    public Map<String, Integer> unitsByCategory() {
        return data.products().stream().collect(Collectors.groupingBy(
                DashboardData.Product::category, TreeMap::new,
                Collectors.summingInt(DashboardData.Product::quantity)));
    }
    public int movementsOn(LocalDate date, boolean entry) {
        return data.movements().stream().filter(m -> m.date().equals(date) && m.entry() == entry)
                .mapToInt(DashboardData.Movement::quantity).sum();
    }
    public List<DashboardData.Movement> recentMovements() {
        return data.movements().stream().sorted(Comparator.comparing(DashboardData.Movement::date).reversed())
                .limit(5).toList();
    }
}
