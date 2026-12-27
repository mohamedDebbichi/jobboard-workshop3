package esprit.canditature;

import esprit.canditature.dto.Candidate;
import esprit.canditature.dto.JobDto;
import esprit.canditature.feignClient.CandidatClient;
import esprit.canditature.feignClient.JobClient;
import esprit.canditature.repository.ApplicationRepository;
import feign.FeignException;
import feign.Request;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Map;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CanditatureApplicationTests {

    @Autowired MockMvc mvc;
    @Autowired ApplicationRepository repository;
    @MockBean CandidatClient candidatClient;
    @MockBean JobClient jobClient;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
        when(candidatClient.findById(1L)).thenReturn(new Candidate(1L, "A", "B", "a@b.tn", null));
        when(jobClient.findById(1L)).thenReturn(new JobDto(1L, "Dev", "d", true, LocalDate.now()));
    }

    private ResultActions apply(long candidateId, long jobId, LocalDate date) throws Exception {
        String body = """
                {"candidateId": %d, "jobId": %d, "motivation": "Motivated", "applicationDate": "%s"}
                """.formatted(candidateId, jobId, date);
        return mvc.perform(post("/mic3/candidature/applications")
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    @Test
    void createsThenRefusesDuplicate() throws Exception {
        apply(1, 1, LocalDate.now()).andExpect(status().isCreated());
        apply(1, 1, LocalDate.now()).andExpect(status().isConflict());
    }

    @Test
    void refusesClosedJob() throws Exception {
        when(jobClient.findById(2L)).thenReturn(new JobDto(2L, "Old", "d", false, LocalDate.now()));
        apply(1, 2, LocalDate.now()).andExpect(status().isConflict());
    }

    @Test
    void unknownCandidateGives404() throws Exception {
        Request request = Request.create(Request.HttpMethod.GET, "/test", Map.of(),
                null, StandardCharsets.UTF_8, null);
        FeignException.NotFound notFound =
                new FeignException.NotFound("not found", request, null, null);
        when(candidatClient.findById(99L)).thenThrow(notFound);
        apply(99, 1, LocalDate.now()).andExpect(status().isNotFound());
    }

    @Test
    void refusesFutureDate() throws Exception {
        apply(1, 1, LocalDate.now().plusDays(1)).andExpect(status().isBadRequest());
    }
}