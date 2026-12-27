package esprit.canditature.feignClient;

import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

// Fallback: a clear error, never invented data
@Component
public class JobFallback implements FallbackFactory<JobClient> {

    @Override
    public JobClient create(Throwable cause) {
        return id -> {
            throw RemoteErrors.translate("Job", cause);
        };
    }
}
