import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Tek bir gider kaydını temsil eden model sınıfı.
 * Her giderin ID, tutar, kategori, açıklama ve tarih bilgisi vardır.
 */
public class Expense {
    private static int nextId = 1;

    private final int id;
    private final double amount;
    private final Category category;
    private final String description;
    private final LocalDate date;

    /**
     * Yeni gider oluşturmak için constructor (otomatik ID atar).
     */
    public Expense(double amount, Category category, String description, LocalDate date) {
        this.id = nextId++;
        this.amount = amount;
        this.category = category;
        this.description = description;
        this.date = date;
    }

    /**
     * Dosyadan yüklerken kullanılan constructor (mevcut ID'yi korur).
     */
    public Expense(int id, double amount, Category category, String description, LocalDate date) {
        this.id = id;
        this.amount = amount;
        this.category = category;
        this.description = description;
        this.date = date;
        if (id >= nextId) {
            nextId = id + 1;
        }
    }

    public int getId() { return id; }
    public double getAmount() { return amount; }
    public Category getCategory() { return category; }
    public String getDescription() { return description; }
    public LocalDate getDate() { return date; }

    @Override
    public String toString() {
        return String.format("#%-3d | %s | %9.2f TL | %-8s | %s",
                id,
                date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")),
                amount,
                category.getDisplayName(),
                description);
    }

    /**
     * Gideri CSV satırına dönüştürür (dosyaya kaydetmek için).
     */
    public String toCsvLine() {
        return String.format(Locale.US, "%d,%.2f,%s,%s,%s",
                id, amount, category.name(),
                description.replace(",", ";"),
                date.toString());
    }

    /**
     * CSV satırından gider oluşturur (dosyadan yüklemek için).
     */
    public static Expense fromCsvLine(String line) {
        String[] parts = line.split(",", 5);
        int id = Integer.parseInt(parts[0]);
        double amount = Double.parseDouble(parts[1]);
        Category category = Category.valueOf(parts[2]);
        String description = parts[3].replace(";", ",");
        LocalDate date = LocalDate.parse(parts[4]);
        return new Expense(id, amount, category, description, date);
    }
}
