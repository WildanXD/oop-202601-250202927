package id.ac.upb.asetpinjam.api.error;

import id.ac.upb.asetpinjam.api.aset.AsetSudahAdaException;
import id.ac.upb.asetpinjam.api.aset.AsetTidakDitemukanException;
import id.ac.upb.asetpinjam.exception.AsetPinjamException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Minggu 12-13: satu tempat memetakan exception ke respons HTTP berbentuk KesalahanApi.
 *
 * <p>Pemetaan yang diuji:
 * AsetTidakDitemukanException -> 404; AsetSudahAdaException -> 409;
 * MethodArgumentNotValidException (validasi @Valid) -> 400 dengan "kesalahan" berisi pesan per field;
 * IllegalArgumentException (mis. dari AsetFactory) -> 400.
 *
 * <p>TODO: tambahkan metode @ExceptionHandler untuk masing-masing.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AsetTidakDitemukanException.class)
    public ResponseEntity<KesalahanApi> tanganiTidakDitemukan(AsetTidakDitemukanException ex) {
        KesalahanApi body = new KesalahanApi(HttpStatus.NOT_FOUND.value(), ex.getMessage(), Map.of());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    @ExceptionHandler(AsetSudahAdaException.class)
    public ResponseEntity<KesalahanApi> tanganiSudahAda(AsetSudahAdaException ex) {
        KesalahanApi body = new KesalahanApi(HttpStatus.CONFLICT.value(), ex.getMessage(), Map.of());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<KesalahanApi> tanganiValidasi(MethodArgumentNotValidException ex) {
        Map<String, String> kesalahan = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            String pesanField = error.getDefaultMessage() != null ? error.getDefaultMessage() : "Tidak valid";
            kesalahan.putIfAbsent(error.getField(), pesanField);
        }
        KesalahanApi body = new KesalahanApi(HttpStatus.BAD_REQUEST.value(), "Data permintaan tidak valid", kesalahan);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler({IllegalArgumentException.class, AsetPinjamException.class})
    public ResponseEntity<KesalahanApi> tanganiAturanDomain(RuntimeException ex) {
        KesalahanApi body = new KesalahanApi(HttpStatus.BAD_REQUEST.value(), ex.getMessage(), Map.of());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }
}
