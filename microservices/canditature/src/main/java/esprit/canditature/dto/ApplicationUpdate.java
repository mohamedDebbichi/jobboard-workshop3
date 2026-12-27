package esprit.canditature.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDate;

public record ApplicationUpdate(
        @Pattern(regexp = "(?s).*\\S.*", message = "motivation cannot be blank") String motivation,
        @PastOrPresent(message = "applicationDate cannot be in the future") LocalDate applicationDate) {
}
