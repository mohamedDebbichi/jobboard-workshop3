package esprit.canditature.feignClient;

import esprit.canditature.exception.ServiceUnavailableException;
import feign.FeignException;

final class RemoteErrors {

    private RemoteErrors() {
    }

    // keep Feign errors (404, 502, 503); anything else (open circuit, ...) becomes 503
    static RuntimeException translate(String service, Throwable cause) {
        for (Throwable t = cause; t != null; t = t.getCause()) {
            if (t instanceof FeignException feignException) {
                return feignException;
            }
        }
        return new ServiceUnavailableException(service + " service is unavailable");
    }
}
