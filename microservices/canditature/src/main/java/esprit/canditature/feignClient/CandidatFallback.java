package esprit.canditature.feignClient;

import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

// Fallback: a clear error, never invented data
@Component
public class CandidatFallback implements FallbackFactory<CandidatClient> {

    @Override
    public CandidatClient create(Throwable cause) {
        return id -> {
            throw RemoteErrors.translate("Candidat", cause);
        };
    }
}
