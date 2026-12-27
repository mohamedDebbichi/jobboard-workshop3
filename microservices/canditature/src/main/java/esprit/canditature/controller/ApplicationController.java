package esprit.canditature.controller;

import esprit.canditature.dto.*;
import esprit.canditature.entity.Application;
import esprit.canditature.feignClient.CandidatClient;
import esprit.canditature.service.ApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/mic3/candidature")
public class ApplicationController {

    private final ApplicationService service;
    private final CandidatClient candidatClient;

    public ApplicationController(ApplicationService service, CandidatClient candidatClient) {
        this.service = service;
        this.candidatClient = candidatClient;
    }

    // guided demonstration (part III)
    @GetMapping("/candidat/{id}")
    public Candidate getCandidat(@PathVariable("id") Long id) {
        return candidatClient.findById(id);
    }

    @GetMapping("/applications")
    public List<Application> findAll(@RequestParam(name = "candidateId", required = false) Long candidateId,
                                     @RequestParam(name = "jobId", required = false) Long jobId) {
        return service.findAll(candidateId, jobId);
    }

    @GetMapping("/applications/{id}")
    public ApplicationDetails findById(@PathVariable("id") Long id) {
        return service.findDetails(id);
    }

    @PostMapping("/applications")
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationDetails create(@Valid @RequestBody ApplicationRequest request) {
        return service.create(request);
    }

    @PutMapping("/applications/{id}")
    public Application update(@PathVariable("id") Long id, @Valid @RequestBody ApplicationUpdate update) {
        return service.update(id, update);
    }

    @DeleteMapping("/applications/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) {
        service.delete(id);
    }
}
