package ma.emsi.stockflow;

import ma.emsi.stockflow.service.CatalogService;
import ma.emsi.stockflow.model.DashboardData.Product;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SupplierServiceTest {
    @Test void crudAndValidation() {
        var service = CatalogService.demo().suppliers();
        var s = service.save(null,"Atlas","Contact","0600000000","contact@example.com","Rabat");
        assertEquals(1,service.search("rabat").size());
        assertThrows(IllegalArgumentException.class, () -> service.save(null,"atlas","","","",""));
        assertThrows(IllegalArgumentException.class, () -> service.save(null,"Test","","","invalid",""));
        var edited = service.save(s,"Atlas Pro","","","","");
        assertEquals(s.id(), edited.id());
        service.delete(edited);
        assertTrue(service.all().isEmpty());
    }
    @Test void associationsFollowProductChanges() {
        var catalog = CatalogService.demo();
        var service = catalog.suppliers();
        var s = service.save(null,"Atlas","","","","");
        var p = catalog.products().getFirst();
        service.assign(p.reference(),s);
        assertEquals(1,service.count(s));
        assertThrows(IllegalArgumentException.class, () -> service.delete(s));
        var renamed = new Product("NEW-REF",p.name(),p.category(),p.quantity(),p.threshold(),p.unitPrice());
        catalog.save(p,renamed);
        assertEquals(s,service.supplierFor("NEW-REF").orElseThrow());
        assertTrue(service.supplierFor(p.reference()).isEmpty());
        catalog.delete(renamed);
        assertEquals(0,service.count(s));
        service.delete(s);
    }
}
