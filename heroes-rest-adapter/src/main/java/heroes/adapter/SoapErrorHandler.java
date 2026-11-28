package heroes.adapter;

import heroes.dto.ErrorResponseDto;
import heroes.soap.HeroesFault;
import heroes.soap.HeroesFaultInfo;
import jakarta.xml.ws.WebServiceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class SoapErrorHandler {

    @ExceptionHandler(HeroesFault.class)
    public ResponseEntity<ErrorResponseDto> onFault(HeroesFault fault) {
        HeroesFaultInfo info = fault.getFaultInfo();
        if (info == null) {
            return error(HttpStatus.BAD_GATEWAY, fault.getMessage());
        }
        return ResponseEntity.status(info.getStatus())
                .body(new ErrorResponseDto(info.getMessage(), info.getViolations()));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponseDto> onBadPathParam(MethodArgumentTypeMismatchException e) {
        return error(HttpStatus.BAD_REQUEST, "Параметр " + e.getName() + " должен быть целым числом");
    }

    @ExceptionHandler(WebServiceException.class)
    public ResponseEntity<ErrorResponseDto> onSoapUnavailable(WebServiceException e) {
        return error(HttpStatus.BAD_GATEWAY, "SOAP-сервис команд недоступен: " + e.getMessage());
    }

    private static ResponseEntity<ErrorResponseDto> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(new ErrorResponseDto(message));
    }
}
