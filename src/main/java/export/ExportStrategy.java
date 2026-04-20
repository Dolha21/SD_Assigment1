package export;
import model.Product;
import java.io.File;
import java.util.List;

public interface ExportStrategy {
    void export(List<Product> products, File file) throws Exception;
}