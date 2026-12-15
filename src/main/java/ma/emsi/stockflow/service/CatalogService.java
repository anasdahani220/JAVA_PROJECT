package ma.emsi.stockflow.service;

import ma.emsi.stockflow.model.DashboardData;
import ma.emsi.stockflow.model.DashboardData.Product;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.time.LocalDate;

public final class CatalogService {
    private final SupplierService suppliers = new SupplierService();
    public SupplierService suppliers() { return suppliers; }
    private final List<Product> products = new ArrayList<>();
    private final List<String> categories = new ArrayList<>();
    private final List<DashboardData.Movement> movements;

    public CatalogService(DashboardData initial) {
        products.addAll(initial.products());
        initial.products().stream().map(Product::category).distinct().sorted().forEach(categories::add);
        movements = initial.movements();
    }

    public static CatalogService demo() { return new CatalogService(DashboardData.demo(LocalDate.now())); }
    public List<Product> products() { return List.copyOf(products); }
    public List<String> categories() { return List.copyOf(categories); }
    public DashboardData snapshot() { return new DashboardData(products, movements); }

    public List<Product> search(String query, String category) {
        String q = query.strip().toLowerCase(Locale.ROOT);
        return products.stream().filter(p -> category == null || p.category().equals(category))
                .filter(p -> (p.reference() + " " + p.name()).toLowerCase(Locale.ROOT).contains(q)).toList();
    }

    public void save(Product previous, Product value) {
        if (value.reference().isBlank() || value.name().isBlank())
            throw new IllegalArgumentException("La référence et le nom sont obligatoires.");
        if (!categories.contains(value.category()))
            throw new IllegalArgumentException("Sélectionnez une catégorie.");
        if (value.quantity() < 0 || value.threshold() < 0 || value.unitPrice().compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("Les valeurs doivent être positives ou nulles.");
        if (products.stream().anyMatch(p -> p != previous && p.reference().equalsIgnoreCase(value.reference())))
            throw new IllegalArgumentException("Cette référence existe déjà.");
        if (previous == null) products.add(value);
        else {
            int index = products.indexOf(previous);
            if (index < 0) throw new IllegalArgumentException("Produit introuvable.");
            products.set(index, value);
            suppliers.renameReference(previous.reference(), value.reference());
        }
    }

    public void delete(Product product) { if (products.remove(product)) suppliers.unassign(product.reference()); }

    public void saveCategory(String previous, String value) {
        String name = value.strip();
        if (name.isEmpty()) throw new IllegalArgumentException("Le nom est obligatoire.");
        if (categories.stream().anyMatch(c -> !c.equals(previous) && c.equalsIgnoreCase(name)))
            throw new IllegalArgumentException("Cette catégorie existe déjà.");
        if (previous == null) categories.add(name);
        else {
            int index = categories.indexOf(previous);
            if (index < 0) throw new IllegalArgumentException("Catégorie introuvable.");
            categories.set(index, name);
            products.replaceAll(p -> p.category().equals(previous)
                    ? new Product(p.reference(), p.name(), name, p.quantity(), p.threshold(), p.unitPrice()) : p);
        }
    }

    public void deleteCategory(String name) {
        if (products.stream().anyMatch(p -> p.category().equals(name)))
            throw new IllegalArgumentException("Cette catégorie contient des produits.");
        categories.remove(name);
    }
}
