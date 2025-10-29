package incident.incidentresponse.controller;

import incident.incidentresponse.entity.IncidentType;
import incident.incidentresponse.service.TrainingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/training")
public class TrainingController {

    @Autowired
    private TrainingService service;

    @GetMapping("/{type}")
    public String getTraining(@PathVariable IncidentType type) {
        return service.getTrainingMaterial(type);
    }

    @GetMapping("/quiz")
    public String getQuiz() {
        return service.getQuiz();
    }
}