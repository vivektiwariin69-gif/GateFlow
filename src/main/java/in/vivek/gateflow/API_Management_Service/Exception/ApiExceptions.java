package in.vivek.gateflow.API_Management_Service.Exception;

import org.springframework.http.HttpStatus;

public class ApiExceptions extends Exception {
    private final HttpStatus status;

    public ApiExceptions(HttpStatus status , String message) {
        super(message);
        this.status = status;

    }

    public HttpStatus getStatus() {
        return status;
    }
}
