package export;
import model.Product;
import java.io.File;
import java.io.FileWriter;
import java.util.List;

public class JsonExportStrategy implements ExportStrategy {
    @Override
    public void export(List<Product> products, File file) throws Exception {
        try (FileWriter writer = new FileWriter(file)) {
            writer.write("[\n");
            for (int i = 0; i < products.size(); i++) {
                Product p = products.get(i);
                writer.write("  {\n");
                writer.write("    \"id\": " + p.getId() + ",\n");
                writer.write("    \"name\": \"" + p.getName() + "\",\n");
                writer.write("    \"price\": " + p.getPrice() + "\n");
                writer.write("  }" + (i < products.size() - 1 ? "," : "") + "\n");
            }
            writer.write("]");
        }
    }
}