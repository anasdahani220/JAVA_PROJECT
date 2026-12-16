package ma.emsi.stockflow;

import ma.emsi.stockflow.model.DashboardData;
import ma.emsi.stockflow.service.ReportService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.nio.file.Files;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ReportServiceTest {
    @TempDir Path dir;
    private final ReportService service = new ReportService();
    private final DashboardData demo = DashboardData.demo(LocalDate.of(2026,12,16));

    @Test void exportsInventoryAndAlerts() throws Exception {
        Path inventory = dir.resolve("inventory.csv");
        service.export(inventory, demo, ReportService.Type.INVENTORY);
        assertEquals(8, Files.readAllLines(inventory).size());
        Path alerts = dir.resolve("alerts.csv");
        service.export(alerts, demo, ReportService.Type.ALERTS);
        assertEquals(4, Files.readAllLines(alerts).size());
        assertTrue(Files.readString(alerts).contains("Adaptateur USB-C"));
        assertFalse(Files.readString(alerts).contains("Papier A4"));
    }

    @Test void exportsMovements() throws Exception {
        Path path = dir.resolve("movements.csv");
        service.export(path, demo, ReportService.Type.MOVEMENTS);
        assertEquals(9, Files.readAllLines(path).size());
        assertTrue(Files.readString(path).contains("Sortie"));
    }

    @Test void escapesSpreadsheetText() throws Exception {
        var product = new DashboardData.Product("P1", "=1+1", "A;\"B", 1, 0, BigDecimal.ONE);
        Path path = dir.resolve("safe.csv");
        service.export(path, new DashboardData(List.of(product), List.of()), ReportService.Type.INVENTORY);
        String csv = Files.readString(path);
        assertTrue(csv.contains("\"'=1+1\""));
        assertTrue(csv.contains("\"A;\"\"B\""));
    }
}
