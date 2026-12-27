package esprit.canditature.service;

import esprit.canditature.dto.*;
import esprit.canditature.entity.Application;
import esprit.canditature.feignClient.CandidatClient;
import esprit.canditature.feignClient.JobClient;
import esprit.canditature.repository.ApplicationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class ApplicationService {

    private final ApplicationRepository repository;
    private final CandidatClient candidatClient;
    private final JobClient jobClient;

    public ApplicationService(ApplicationRepository repository, CandidatClient candidatClient,
                              JobClient jobClient) {
        this.repository = repository;
        this.candidatClient = candidatClient;
        this.jobClient = jobClient;
    }

    public ApplicationDetails create(ApplicationRequest request) {
        Candidate candidate = candidatClient.findById(request.candidateId());   // rule 1
        JobDto job = jobClient.findById(request.jobId());                       // rule 2
        if (!job.available()) {                                                 // rule 3
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This job is not available");
        }
        if (repository.existsByCandidateIdAndJobId(request.candidateId(), request.jobId())) { // rule 4
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "This candidate has already applied to this job");
        }
        LocalDate date = request.applicationDate() != null ? request.applicationDate() : LocalDate.now();
        // rule 5 (no future date) is checked by @PastOrPresent on the request
        Application saved = repository.save(new Application(
                request.candidateId(), request.jobId(), request.motivation(), date));
        return details(saved, candidate, job);
    }

    public List<Application> findAll(Long candidateId, Long jobId) {
        if (candidateId != null && jobId != null) {
            return repository.findByCandidateIdAndJobId(candidateId, jobId);
        }
        if (candidateId != null) {
            return repository.findByCandidateId(candidateId);
        }
        if (jobId != null) {
            return repository.findByJobId(jobId);
        }
        return repository.findAll();
    }

    public ApplicationDetails findDetails(Long id) {
        Application application = find(id);
        return details(application,
                candidatClient.findById(application.getCandidateId()),
                jobClient.findById(application.getJobId()));
    }

    public Application update(Long id, ApplicationUpdate update) {
        Application application = find(id);
        if (update.motivation() != null) {
            application.setMotivation(update.motivation());
        }
        if (update.applicationDate() != null) {
            application.setApplicationDate(update.applicationDate());
        }
        return repository.save(application);
    }

    public void delete(Long id) {
        repository.delete(find(id));
    }

    private Application find(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Application not found"));
    }

    private ApplicationDetails details(Application a, Candidate candidate, JobDto job) {
        return new ApplicationDetails(a.getId(), a.getMotivation(), a.getApplicationDate(), candidate, job);
    }
}
