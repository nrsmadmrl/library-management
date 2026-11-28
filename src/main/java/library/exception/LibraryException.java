package library.exception;

// Temel exception: diğer tüm exception'larımız bundan türeyecek.
// RuntimeException'dan türediği için "unchecked": try/catch zorunlu değil.
public class LibraryException extends RuntimeException {
    public LibraryException(String message) {
        super(message);   // mesajı üst sınıfa veriyoruz, getMessage() bunu döndürür
    }
}
