import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Uygulama giriş noktası. Komut satırı menüsünü yönetir.
 */
public class Main {
    private static final String DATA_FILE = "expenses.csv";
    private static final ExpenseManager manager = new ExpenseManager();
    private static final FileHandler fileHandler = new FileHandler(DATA_FILE);
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        loadData();
        printWelcome();

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> addExpense();
                case "2" -> listAllExpenses();
                case "3" -> filterByCategory();
                case "4" -> showSummary();
                case "5" -> deleteExpense();
                case "6" -> reviewScreen();
                case "0" -> {
                    saveData();
                    running = false;
                    System.out.println("Görüşmek üzere!");
                }
                default -> System.out.println("Geçersiz seçim. Lütfen tekrar deneyin.");
            }
        }
        scanner.close();
    }

    private static void printWelcome() {
        System.out.println("========================================");
        System.out.println("   Kişisel Gider Takip Uygulaması");
        System.out.println("========================================");
    }

    private static void printMenu() {
        System.out.println("\n--- ANA MENÜ ---");
        System.out.println("1. Gider Ekle");
        System.out.println("2. Tüm Giderleri Listele");
        System.out.println("3. Kategoriye Göre Filtrele");
        System.out.println("4. Özet Göster");
        System.out.println("5. Gider Sil");
        System.out.println("6. İnceleme Ekranı");
        System.out.println("0. Çıkış");
        System.out.print("Seçiminiz: ");
    }

    private static void addExpense() {
        try {
            System.out.print("Tutar (TL): ");
            double amount = Double.parseDouble(scanner.nextLine().replace(",", "."));
            if (amount <= 0) {
                System.out.println("Tutar pozitif olmalıdır.");
                return;
            }

            Category category = selectCategory();
            if (category == null) return;

            System.out.print("Açıklama: ");
            String description = scanner.nextLine().trim();
            if (description.isEmpty()) description = "-";

            System.out.print("Tarih (gg.aa.yyyy, boş = bugün): ");
            String dateInput = scanner.nextLine().trim();
            LocalDate date = dateInput.isEmpty()
                    ? LocalDate.now()
                    : LocalDate.parse(dateInput, DateTimeFormatter.ofPattern("dd.MM.yyyy"));

            Expense expense = new Expense(amount, category, description, date);
            manager.addExpense(expense);
            saveData();
            System.out.println("Gider eklendi: " + expense);
        } catch (NumberFormatException e) {
            System.out.println("Geçersiz tutar formatı.");
        } catch (DateTimeParseException e) {
            System.out.println("Geçersiz tarih formatı. (gg.aa.yyyy bekleniyor)");
        }
    }

    private static Category selectCategory() {
        System.out.println("Kategori seçin:");
        Category[] categories = Category.values();
        for (int i = 0; i < categories.length; i++) {
            System.out.printf("  %d. %s%n", i + 1, categories[i].getDisplayName());
        }
        System.out.print("Seçim: ");
        try {
            int index = Integer.parseInt(scanner.nextLine().trim()) - 1;
            if (index < 0 || index >= categories.length) {
                System.out.println("Geçersiz kategori.");
                return null;
            }
            return categories[index];
        } catch (NumberFormatException e) {
            System.out.println("Geçersiz seçim.");
            return null;
        }
    }

    private static void listAllExpenses() {
        List<Expense> expenses = manager.getAllExpenses();
        if (expenses.isEmpty()) {
            System.out.println("Henüz gider yok.");
            return;
        }
        System.out.println("\n--- TÜM GİDERLER ---");
        expenses.forEach(System.out::println);
        System.out.printf("Toplam: %.2f TL  (%d kayıt)%n",
                manager.getTotalAmount(), manager.getCount());
    }

    private static void filterByCategory() {
        Category category = selectCategory();
        if (category == null) return;

        List<Expense> filtered = manager.getExpensesByCategory(category);
        if (filtered.isEmpty()) {
            System.out.println("Bu kategoride gider bulunamadı.");
            return;
        }
        System.out.println("\n--- " + category.getDisplayName().toUpperCase() + " ---");
        filtered.forEach(System.out::println);
        System.out.printf("Toplam: %.2f TL%n", manager.getTotalByCategory(category));
    }

    private static void showSummary() {
        System.out.println("\n--- ÖZET ---");
        System.out.printf("Toplam gider sayısı: %d%n", manager.getCount());
        System.out.printf("Genel toplam: %.2f TL%n", manager.getTotalAmount());
        if (manager.getCount() == 0) return;

        System.out.println("\nKategori dağılımı:");
        for (Category cat : Category.values()) {
            double total = manager.getTotalByCategory(cat);
            if (total > 0) {
                System.out.printf("  %-10s : %9.2f TL%n", cat.getDisplayName(), total);
            }
        }
    }

    private static void deleteExpense() {
        System.out.print("Silinecek gider ID: ");
        try {
            int id = Integer.parseInt(scanner.nextLine().trim());
            if (manager.removeExpense(id)) {
                saveData();
                System.out.println("Gider silindi.");
            } else {
                System.out.println("Belirtilen ID'de gider bulunamadı.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Geçersiz ID.");
        }
    }

    private static void reviewScreen() {
        if (manager.getCount() == 0) {
            System.out.println("İncelenecek gider bulunamadı.");
            return;
        }

        boolean back = false;
        while (!back) {
            printReviewMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> reviewById();
                case "2" -> reviewByDateRange();
                case "3" -> reviewStatistics();
                case "0" -> back = true;
                default -> System.out.println("Geçersiz seçim.");
            }
        }
    }

    private static void printReviewMenu() {
        System.out.println("\n--- İNCELEME EKRANI ---");
        System.out.println("1. ID'ye Göre Gider Detayı");
        System.out.println("2. Tarih Aralığına Göre Listele");
        System.out.println("3. İstatistikler");
        System.out.println("0. Ana Menüye Dön");
        System.out.print("Seçiminiz: ");
    }

    private static void reviewById() {
        System.out.print("İncelenecek gider ID: ");
        try {
            int id = Integer.parseInt(scanner.nextLine().trim());
            Expense expense = manager.getExpenseById(id);
            if (expense == null) {
                System.out.println("Belirtilen ID'de gider bulunamadı.");
                return;
            }
            printExpenseDetail(expense);
        } catch (NumberFormatException e) {
            System.out.println("Geçersiz ID.");
        }
    }

    private static void printExpenseDetail(Expense expense) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMMM yyyy", java.util.Locale.forLanguageTag("tr"));
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║          GİDER DETAYI                ║");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.printf("║  ID        : %-23d║%n", expense.getId());
        System.out.printf("║  Tarih     : %-23s║%n", expense.getDate().format(fmt));
        System.out.printf("║  Kategori  : %-23s║%n", expense.getCategory().getDisplayName());
        System.out.printf("║  Tutar     : %-20s TL ║%n", String.format("%.2f", expense.getAmount()));
        System.out.printf("║  Açıklama  : %-23s║%n",
                expense.getDescription().length() > 23
                        ? expense.getDescription().substring(0, 20) + "..."
                        : expense.getDescription());
        System.out.println("╚══════════════════════════════════════╝");
    }

    private static void reviewByDateRange() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        try {
            System.out.print("Başlangıç tarihi (gg.aa.yyyy): ");
            LocalDate from = LocalDate.parse(scanner.nextLine().trim(), fmt);
            System.out.print("Bitiş tarihi (gg.aa.yyyy): ");
            LocalDate to = LocalDate.parse(scanner.nextLine().trim(), fmt);

            if (from.isAfter(to)) {
                System.out.println("Başlangıç tarihi bitiş tarihinden sonra olamaz.");
                return;
            }

            List<Expense> result = manager.getExpensesByDateRange(from, to);
            if (result.isEmpty()) {
                System.out.println("Bu tarih aralığında gider bulunamadı.");
                return;
            }

            System.out.printf("%n--- %s / %s ARASI GİDERLER ---%n",
                    from.format(fmt), to.format(fmt));
            result.forEach(System.out::println);
            double total = result.stream().mapToDouble(Expense::getAmount).sum();
            System.out.printf("Toplam: %.2f TL  (%d kayıt)%n", total, result.size());
        } catch (DateTimeParseException e) {
            System.out.println("Geçersiz tarih formatı. (gg.aa.yyyy bekleniyor)");
        }
    }

    private static void reviewStatistics() {
        System.out.println("\n--- İSTATİSTİKLER ---");
        System.out.printf("Toplam kayıt     : %d%n", manager.getCount());
        System.out.printf("Genel toplam     : %.2f TL%n", manager.getTotalAmount());
        System.out.printf("Ortalama gider   : %.2f TL%n", manager.getAverageAmount());

        Expense min = manager.getMinExpense();
        Expense max = manager.getMaxExpense();
        if (min != null) {
            System.out.printf("En düşük gider   : %.2f TL  (#%d - %s)%n",
                    min.getAmount(), min.getId(), min.getDescription());
        }
        if (max != null) {
            System.out.printf("En yüksek gider  : %.2f TL  (#%d - %s)%n",
                    max.getAmount(), max.getId(), max.getDescription());
        }

        System.out.println("\nKategori dağılımı (tutar / yüzde):");
        double total = manager.getTotalAmount();
        for (Category cat : Category.values()) {
            double catTotal = manager.getTotalByCategory(cat);
            if (catTotal > 0) {
                double pct = (catTotal / total) * 100;
                int bars = (int) (pct / 5);
                System.out.printf("  %-10s : %8.2f TL  %5.1f%%  %s%n",
                        cat.getDisplayName(), catTotal, pct, "█".repeat(bars));
            }
        }
    }

    private static void loadData() {
        try {
            List<Expense> loaded = fileHandler.load();
            loaded.forEach(manager::addExpense);
            if (!loaded.isEmpty()) {
                System.out.println(loaded.size() + " kayıt yüklendi.");
            }
        } catch (Exception e) {
            System.err.println("Veri yüklenirken hata: " + e.getMessage());
        }
    }

    private static void saveData() {
        try {
            fileHandler.save(manager.getAllExpenses());
        } catch (Exception e) {
            System.err.println("Veri kaydedilirken hata: " + e.getMessage());
        }
    }
}
