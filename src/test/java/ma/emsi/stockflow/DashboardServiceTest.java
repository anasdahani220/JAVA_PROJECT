package ma.emsi.stockflow;

import ma.emsi.stockflow.model.DashboardData;
import ma.emsi.stockflow.service.DashboardService;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class DashboardServiceTest {
    private final LocalDate date = LocalDate.of(2026, 12, 15);
    private final DashboardService service = new DashboardService(DashboardData.demo(date));

    @Test
    void calculatesInventoryMetrics() {
        assertEquals(7, service.productCount());
        assertEquals(253, service.totalUnits());
        assertEquals(0, new BigDecimal("29110").compareTo(service.stockValue()));
        assertEquals(3, service.lowStock().size());
        assertEquals(0, service.lowStock().getFirst().quantity());
        assertEquals(Map.of("Informatique", 91, "Bureau", 138, "Accessoires", 24), service.unitsByCategory());
    }

    @Test
    void aggregatesMovements() {
        assertEquals(15, service.movementsOn(date, true));
        assertEquals(4, service.movementsOn(date, false));
        assertEquals(0, service.movementsOn(date.minusDays(10), true));
        assertEquals(5, service.recentMovements().size());
    }
}
