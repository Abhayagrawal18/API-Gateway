package in.production.gatekeeper.management.dto.responseDto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Map;

@Getter
@AllArgsConstructor
public class ErrorResponse {
//    This is only created for how we gave the structure of error response to the client.
//    what we can send as a response to the client :- (status , message , set of errors , timestamp)

    private int status;
    private String message;
    private Map<String , String> errors;
    private LocalDateTime timestamp;





}
