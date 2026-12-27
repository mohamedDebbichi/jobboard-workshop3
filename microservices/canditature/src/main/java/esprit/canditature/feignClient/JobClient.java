package esprit.canditature.feignClient;

import esprit.canditature.dto.JobDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "JOB", fallbackFactory = JobFallback.class)
public interface JobClient {

    // the real path of the job controller is /mic2/jobs
    @GetMapping("/mic2/jobs/{id}")
    JobDto findById(@PathVariable("id") Long id);
}
