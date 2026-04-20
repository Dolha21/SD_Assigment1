package export;
import model.Product;
import java.io.File;
import java.io.FileWriter;
import java.util.List;

public class XmlExportStrategy implements ExportStrategy {
    @Override
    public void export(List<Product> products, File file) throws Exception {
        try (FileWriter writer = new FileWriter(file)) {
            writer.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<products>\n");
            for (Product p : products) {
                writer.write("  <product>\n");
                writer.write("    <id>" + p.getId() + "</id>\n");
                writer.write("    <name>" + p.getName() + "</name>\n");
                writer.write("    <price>" + p.getPrice() + "</price>\n");
                writer.write("  </product>\n");
            }
            writer.write("</products>");
        }
    }
}