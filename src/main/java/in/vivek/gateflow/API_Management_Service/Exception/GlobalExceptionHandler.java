package in.vivek.gateflow.API_Management_Service.Exception;

import in.vivek.gateflow.API_Management_Service.DTO.ResponseDTO.ErrorResponses;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ApiExceptions.class)
    public ResponseEntity<ErrorResponses> handleApiException(ApiExceptions e) {
        return response(e.getStatus() , e.getMessage() , null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponses> handleValidation(MethodArgumentNotValidException e) {
        Map<String, String> errors = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach((fieldError) -> {
            errors.put(fieldError.getField(), fieldError.getDefaultMessage());

        });
        return response(HttpStatus.BAD_REQUEST , "Request Validation failed" , errors);


    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponses> handleUnexcepted(Exception e) {

        return response(HttpStatus.INTERNAL_SERVER_ERROR , "Unexpected server error" , null);

    }



    public ResponseEntity<ErrorResponses> response(HttpStatus status , String message ,
                                                  Map<String, String> errors) {
        ErrorResponses body = new ErrorResponses(status.value() , message , errors , LocalDateTime.now());

        return ResponseEntity.status(status).body(body);
    }


}
