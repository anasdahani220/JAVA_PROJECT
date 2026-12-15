package ma.emsi.stockflow;

import ma.emsi.stockflow.service.CatalogService;
import ma.emsi.stockflow.service.DashboardService;
import ma.emsi.stockflow.model.DashboardData.Product;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class CatalogServiceTest {
    private final CatalogService catalog = CatalogService.demo();
    private final Product product = new Product("NEW-001", "Test", "Bureau", 10, 2, BigDecimal.TEN);

    @Test void crudAndDashboard() {
        catalog.save(null, product);
        assertEquals(8, new DashboardService(catalog.snapshot()).productCount());
        assertEquals(1, catalog.search("new-001", "Bureau").size());
        Product changed = new Product("NEW-001", "Modifié", "Bureau", 12, 2, BigDecimal.TEN);
        catalog.save(product, changed);
        assertEquals("Modifié", catalog.search("new-001", null).getFirst().name());
        catalog.delete(changed);
        assertEquals(7, catalog.products().size());
    }
    @Test void validatesDuplicateAndNegativeQuantity() {
        catalog.save(null, product);
        assertThrows(IllegalArgumentException.class, () -> catalog.save(null, product));
        assertThrows(IllegalArgumentException.class, () -> catalog.save(null,
                new Product("NEG", "Test", "Bureau", -1, 0, BigDecimal.ONE)));
    }
    @Test void categoryIntegrity() {
        assertThrows(IllegalArgumentException.class, () -> catalog.deleteCategory("Bureau"));
        catalog.saveCategory("Bureau", "Papeterie");
        assertEquals(2, catalog.search("", "Papeterie").size());
        catalog.saveCategory(null, "Divers");
        catalog.deleteCategory("Divers");
        assertFalse(catalog.categories().contains("Divers"));
    }
}
