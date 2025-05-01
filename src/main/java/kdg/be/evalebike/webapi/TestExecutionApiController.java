package kdg.be.evalebike.webapi;

import kdg.be.evalebike.service.TestExecutionService;
import kdg.be.evalebike.webapi.dto.test.TestResultDTO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/executions")
public class TestExecutionApiController {

    private final TestExecutionService executionService;

    public TestExecutionApiController(TestExecutionService executionService) {
        this.executionService = executionService;
    }

    @GetMapping("/{id}/results")
    public List<TestResultDTO> getTestResults(@PathVariable Integer id) {
        return executionService.getTestResultsForExecution(id).stream()
                .map(tr -> new TestResultDTO(
                        tr.getBikeTestCriteria().getCriteria(),
                        Double.parseDouble(tr.getValue()),
                        tr.getTimestamp()
                ))
                .toList();
    }
}
