package esprit.canditature.exception;

import feign.FeignException;
import feign.codec.DecodeException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(FeignException.NotFound.class)
    public ProblemDetail remoteNotFound(FeignException.NotFound e) {
        return problem(HttpStatus.NOT_FOUND, "Candidate or job not found");
    }

    @ExceptionHandler(DecodeException.class)
    public ProblemDetail unreadable(DecodeException e) {
        return problem(HttpStatus.BAD_GATEWAY, "Unreadable response from a remote service");
    }

    @ExceptionHandler({FeignException.class, ServiceUnavailableException.class})
    public ProblemDetail unavailable(RuntimeException e) {
        return problem(HttpStatus.SERVICE_UNAVAILABLE, "A remote service is unavailable");
    }

    // two identical POSTs at the same time: the database constraint stops the second
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail duplicate(DataIntegrityViolationException e) {
        return problem(HttpStatus.CONFLICT, "This candidate has already applied to this job");
    }

    private ProblemDetail problem(HttpStatus status, String detail) {
        return ProblemDetail.forStatusAndDetail(status, detail);
    }
}
