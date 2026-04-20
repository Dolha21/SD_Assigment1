package export;
import model.Product;
import java.io.File;
import java.io.FileWriter;
import java.util.List;

public class CsvExportStrategy implements ExportStrategy {
    @Override
    public void export(List<Product> products, File file) throws Exception {
        try (FileWriter writer = new FileWriter(file)) {
            writer.write("ID,Name,Price\n");
            for (Product p : products) {
                writer.write(p.getId() + "," + p.getName() + "," + p.getPrice() + "\n");
            }
        }
    }
}