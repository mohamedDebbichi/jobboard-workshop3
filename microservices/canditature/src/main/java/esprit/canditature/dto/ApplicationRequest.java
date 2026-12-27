package esprit.canditature.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDate;

public record ApplicationRequest(
        @NotNull(message = "candidateId is required") Long candidateId,
        @NotNull(message = "jobId is required") Long jobId,
        @NotBlank(message = "motivation is required") String motivation,
        @PastOrPresent(message = "applicationDate cannot be in the future") LocalDate applicationDate) {
}
