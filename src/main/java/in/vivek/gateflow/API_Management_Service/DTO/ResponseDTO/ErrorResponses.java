package in.vivek.gateflow.API_Management_Service.DTO.ResponseDTO;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Map;

@Getter
@AllArgsConstructor
public class ErrorResponses {
    private int status;
    private String message;
    private Map<String  , String> errors;
    private LocalDateTime timestamp;
}
