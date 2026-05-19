import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Gider listesini yöneten servis sınıfı.
 * Ekleme, silme, filtreleme ve toplam hesaplama işlemlerini içerir.
 */
public class ExpenseManager {
    private final List<Expense> expenses;

    public ExpenseManager() {
        this.expenses = new ArrayList<>();
    }

    public void addExpense(Expense expense) {
        expenses.add(expense);
    }

    public boolean removeExpense(int id) {
        return expenses.removeIf(e -> e.getId() == id);
    }

    public List<Expense> getAllExpenses() {
        return new ArrayList<>(expenses);
    }

    public List<Expense> getExpensesByCategory(Category category) {
        return expenses.stream()
                .filter(e -> e.getCategory() == category)
                .collect(Collectors.toList());
    }

    public double getTotalAmount() {
        return expenses.stream()
                .mapToDouble(Expense::getAmount)
                .sum();
    }

    public double getTotalByCategory(Category category) {
        return expenses.stream()
                .filter(e -> e.getCategory() == category)
                .mapToDouble(Expense::getAmount)
                .sum();
    }

    public int getCount() {
        return expenses.size();
    }

    public Expense getExpenseById(int id) {
        return expenses.stream()
                .filter(e -> e.getId() == id)
                .findFirst()
                .orElse(null);
    }

    public List<Expense> getExpensesByDateRange(java.time.LocalDate from, java.time.LocalDate to) {
        return expenses.stream()
                .filter(e -> !e.getDate().isBefore(from) && !e.getDate().isAfter(to))
                .sorted(java.util.Comparator.comparing(Expense::getDate))
                .collect(Collectors.toList());
    }

    public Expense getMinExpense() {
        return expenses.stream()
                .min(java.util.Comparator.comparingDouble(Expense::getAmount))
                .orElse(null);
    }

    public Expense getMaxExpense() {
        return expenses.stream()
                .max(java.util.Comparator.comparingDouble(Expense::getAmount))
                .orElse(null);
    }

    public double getAverageAmount() {
        return expenses.stream()
                .mapToDouble(Expense::getAmount)
                .average()
                .orElse(0.0);
    }
}
