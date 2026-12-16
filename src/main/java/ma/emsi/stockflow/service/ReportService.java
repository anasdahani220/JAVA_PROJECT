package ma.emsi.stockflow.service;

import ma.emsi.stockflow.model.DashboardData;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ReportService {
    public enum Type { INVENTORY, ALERTS, MOVEMENTS }

    public void export(Path path, DashboardData data, Type type) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write('\uFEFF');
            if (type == Type.MOVEMENTS) {
                row(writer, "Date", "Produit", "Type", "Quantité");
                for (var m : data.movements())
                    row(writer, m.date().toString(), m.product(), m.entry() ? "Entrée" : "Sortie", Integer.toString(m.quantity()));
            } else {
                row(writer, "Référence", "Produit", "Catégorie", "Quantité", "Seuil", "Prix unitaire (DH)");
                var products = type == Type.ALERTS ? new DashboardService(data).lowStock() : data.products();
                for (var p : products)
                    row(writer, p.reference(), p.name(), p.category(), Integer.toString(p.quantity()),
                            Integer.toString(p.threshold()), p.unitPrice().toPlainString().replace('.', ','));
            }
        }
    }

    private void row(BufferedWriter writer, String... values) throws IOException {
        for (int i = 0; i < values.length; i++) {
            if (i > 0) writer.write(';');
            String value = values[i];
            // Prevent spreadsheet formulas in exported user-provided text.
            String stripped = value.stripLeading();
            if (!stripped.isEmpty() && "=+-@".indexOf(stripped.charAt(0)) >= 0)
                value = "'" + value;
            writer.write("\"" + value.replace("\"", "\"\"") + "\"");
        }
        writer.newLine();
    }
}
