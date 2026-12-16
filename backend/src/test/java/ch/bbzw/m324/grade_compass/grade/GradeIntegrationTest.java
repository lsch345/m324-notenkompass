package ch.bbzw.m324.grade_compass.grade;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class GradeIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GradeRepository repository;

    @BeforeEach
    void cleanDatabase() {
        repository.deleteAll();
    }

    private void postGrade(long subjectId, String value, int expectedStatus) throws Exception {
        mockMvc.perform(post("/api/grades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"subjectId\":" + subjectId + ",\"value\":" + value + "}"))
                .andExpect(status().is(expectedStatus));
    }

    @Test
    void createThenList_showsCreatedGrade() throws Exception {
        postGrade(1, "5.5", 201);

        mockMvc.perform(get("/api/grades"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].subjectId").value(1))
                .andExpect(jsonPath("$[0].value").value(5.5));
    }

    @Test
    void post_valueSeven_returns400AndSavesNothing() throws Exception {
        postGrade(1, "7", 400);

        assertThat(repository.count()).isZero();
    }

    @Test
    void post_moreThanTwoDecimals_isSavedRounded() throws Exception {
        postGrade(1, "4.567", 201);

        assertThat(repository.findAll()).extracting(Grade::getValue).containsExactly(4.57);
    }

    @Test
    void post_nonExistentSubject_isCurrentlyAccepted() throws Exception {
        postGrade(99999, "4.0", 201);

        assertThat(repository.count()).isEqualTo(1);
    }
}
