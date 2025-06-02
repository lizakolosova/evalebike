package kdg.be.evalebike.controller;

import kdg.be.evalebike.service.TestExecutionService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import java.util.Map;

@Controller
@RequestMapping("/tests")
public class TestController {

    private final TestExecutionService testExecutionService;

    public TestController(TestExecutionService testExecutionService) {
        this.testExecutionService = testExecutionService;
    }

    @GetMapping("/{id}")
    public ModelAndView showCompletedTest(@PathVariable Integer id) {
        ModelAndView modelAndView = new ModelAndView("test/completed-test");
        modelAndView.addObject("testId", id);
        return modelAndView;
    }

    @GetMapping("/no-tests")
    public ModelAndView showNoTestsPage() {
        ModelAndView modelAndView = new ModelAndView("test/completed-test");
        modelAndView.addObject("noTests", true);
        return modelAndView;
    }

    @GetMapping("/executions/compare")
    public ModelAndView compareExecutions(@RequestParam("first") int firstId,
                                          @RequestParam("second") int secondId) {
        ModelAndView modelAndView = new ModelAndView("test/compare-tests");
        Map<String, Map<String, Double>> firstAverages = testExecutionService.findResultsAndCalculateStats(firstId);
        Map<String, Map<String, Double>>  secondAverages = testExecutionService.findResultsAndCalculateStats(secondId);

        modelAndView.addObject("firstAvg", firstAverages);
        modelAndView.addObject("secondAvg", secondAverages);

        return modelAndView;
    }

    @GetMapping("/executions/compare/visual")
    public ModelAndView compareExecutionVisuals(@RequestParam("first") int firstId,
                                                @RequestParam("second") int secondId) {
        ModelAndView modelAndView = new ModelAndView("test/compare-tests-visual");
        modelAndView.addObject("FirstTestId", firstId);
        modelAndView.addObject("SecondTestId", secondId);
        return modelAndView;
    }
}
