package ma.emsi.stockflow.service;

import ma.emsi.stockflow.model.Supplier;
import java.util.*;

public final class SupplierService {
    private final List<Supplier> suppliers = new ArrayList<>();
    private final Map<String, Long> assignments = new HashMap<>();
    private long nextId = 1;

    public List<Supplier> all() { return List.copyOf(suppliers); }
    public List<Supplier> search(String query) {
        String q = query.strip().toLowerCase(Locale.ROOT);
        return suppliers.stream().filter(s -> (s.name()+" "+s.contact()+" "+s.phone()+" "+s.email()+" "+s.city())
                .toLowerCase(Locale.ROOT).contains(q)).toList();
    }
    public Supplier save(Supplier previous, String name, String contact, String phone, String email, String city) {
        name = name.strip(); email = email.strip();
        if (name.isEmpty()) throw new IllegalArgumentException("Le nom est obligatoire.");
        if (!email.isEmpty() && !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))
            throw new IllegalArgumentException("Adresse e-mail invalide.");
        String normalized = name;
        if (suppliers.stream().anyMatch(s -> (previous == null || s.id() != previous.id()) && s.name().equalsIgnoreCase(normalized)))
            throw new IllegalArgumentException("Ce fournisseur existe déjà.");
        int index = previous == null ? -1 : suppliers.indexOf(previous);
        if (previous != null && index < 0) throw new IllegalArgumentException("Fournisseur introuvable.");
        Supplier value = new Supplier(previous == null ? nextId++ : previous.id(), name, contact.strip(), phone.strip(), email, city.strip());
        if (previous == null) suppliers.add(value); else suppliers.set(index, value);
        return value;
    }
    public void delete(Supplier supplier) {
        if (assignments.containsValue(supplier.id()))
            throw new IllegalArgumentException("Retirez les produits associés avant de supprimer ce fournisseur.");
        suppliers.remove(supplier);
    }
    public void assign(String reference, Supplier supplier) {
        if (!suppliers.contains(supplier)) throw new IllegalArgumentException("Fournisseur introuvable.");
        assignments.put(key(reference), supplier.id());
    }
    public void unassign(String reference) { assignments.remove(key(reference)); }
    public Optional<Supplier> supplierFor(String reference) {
        Long id = assignments.get(key(reference));
        return suppliers.stream().filter(s -> Objects.equals(s.id(), id)).findFirst();
    }
    public long count(Supplier supplier) {
        return assignments.values().stream().filter(id -> id == supplier.id()).count();
    }
    public void renameReference(String previous, String next) {
        Long id = assignments.remove(key(previous));
        if (id != null) assignments.put(key(next), id);
    }
    private String key(String reference) { return reference.toUpperCase(Locale.ROOT); }
}
