/**
 * Gider kategorilerini temsil eden enum.
 * Her kategorinin kullanıcıya gösterilecek bir adı vardır.
 */
public enum Category {
    YIYECEK("Yiyecek"),
    ULASIM("Ulaşım"),
    KIRA("Kira"),
    EGLENCE("Eğlence"),
    FATURA("Fatura"),
    SAGLIK("Sağlık"),
    DIGER("Diğer");

    private final String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
