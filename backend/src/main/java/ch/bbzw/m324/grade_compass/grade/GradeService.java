package ch.bbzw.m324.grade_compass.grade;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class GradeService {

    private final GradeRepository repository;

    public GradeService(GradeRepository repository) {
        this.repository = repository;
    }

    public GradeResponse create(CreateGradeRequest request) {
        double value = request.value();

        if (value < 1 || value > 6) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Grade must be between 1 and 6");
        }

        Grade grade = new Grade(request.subjectId(), Math.round(value * 100) / 100.0);

        return GradeResponse.from(repository.save(grade));
    }

    public List<GradeResponse> findAll() {
        return repository.findAll().stream().map(GradeResponse::from).toList();
    }
}
