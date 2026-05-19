import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

/**
 * Giderleri CSV dosyasına kaydetme ve dosyadan yükleme işlemlerini yapar.
 */
public class FileHandler {
    private final String filename;

    public FileHandler(String filename) {
        this.filename = filename;
    }

    /**
     * Tüm giderleri CSV dosyasına yazar (try-with-resources ile).
     */
    public void save(List<Expense> expenses) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            for (Expense expense : expenses) {
                writer.println(expense.toCsvLine());
            }
        }
    }

    /**
     * Dosyadan giderleri okur. Dosya yoksa boş liste döner.
     * Bozuk satırlar atlanır.
     */
    public List<Expense> load() throws IOException {
        List<Expense> expenses = new ArrayList<>();
        File file = new File(filename);
        if (!file.exists()) {
            return expenses;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                try {
                    expenses.add(Expense.fromCsvLine(line));
                } catch (Exception e) {
                    System.err.println("Bozuk satır atlandı: " + line);
                }
            }
        }
        return expenses;
    }
}
