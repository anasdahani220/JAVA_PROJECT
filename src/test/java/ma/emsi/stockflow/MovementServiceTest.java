package ma.emsi.stockflow;

import ma.emsi.stockflow.exception.StockInsuffisantException;
import ma.emsi.stockflow.service.CatalogService;
import ma.emsi.stockflow.service.DashboardService;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MovementServiceTest {
    @Test void entryAndExitUpdateInventoryAndHistory() throws Exception {
        var catalog = CatalogService.demo();
        var p = catalog.products().getFirst();
        int initial = catalog.movements().size();
        assertEquals(45, catalog.recordMovement(p.reference(), true, 10).quantity());
        assertEquals(40, catalog.recordMovement(p.reference(), false, 5).quantity());
        assertEquals(initial + 2, catalog.movements().size());
        assertEquals(258, new DashboardService(catalog.snapshot()).totalUnits());
        assertFalse(catalog.movements().getFirst().entry());
    }

    @Test void rejectedMovementsDoNotChangeStockOrHistory() {
        var catalog = CatalogService.demo();
        var before = catalog.snapshot();
        String reference = before.products().getFirst().reference();
        assertThrows(StockInsuffisantException.class, () -> catalog.recordMovement(reference, false, 36));
        assertThrows(IllegalArgumentException.class, () -> catalog.recordMovement(reference, true, 0));
        assertThrows(IllegalArgumentException.class, () -> catalog.recordMovement(reference, true, Integer.MAX_VALUE));
        assertThrows(IllegalArgumentException.class, () -> catalog.recordMovement("UNKNOWN", true, 1));
        assertEquals(before, catalog.snapshot());
    }

    @Test void exactStockExitIsAllowed() throws Exception {
        var catalog = CatalogService.demo();
        var p = catalog.products().getFirst();
        assertEquals(0, catalog.recordMovement(p.reference(), false, p.quantity()).quantity());
        assertEquals(4, new DashboardService(catalog.snapshot()).lowStock().size());
    }
}
