package com.edu.system.controller;

import com.edu.system.entity.EduCourse;
import com.edu.system.entity.EduQuestionnaireAnswer;
import com.edu.system.mapper.EduCourseMapper;
import com.edu.system.mapper.EduQuestionnaireMapper;
import com.edu.system.service.EvaluationCompute;
import com.edu.system.service.SysConfigService;
import com.edu.system.utils.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/questionnaire")
public class QuestionnaireController {

    @Autowired private EduQuestionnaireMapper questionnaireMapper;
    @Autowired private EduCourseMapper courseMapper;
    @Autowired private EvaluationCompute evaluationCompute;
    @Autowired private SysConfigService configService;

    @GetMapping("/course/{courseId}")
    public R<?> getForCourse(@PathVariable Long courseId) {
        String semester = configService.getCurrentSemester();
        Map<String, Object> q = questionnaireMapper.findActiveByCourse(courseId, semester);
        return R.ok(q);
    }

    @PostMapping("/answer")
    public R<?> submitAnswer(@RequestBody Map<String, Object> body) {
        Long courseId = ((Number) body.get("courseId")).longValue();
        Long studentId = ((Number) body.get("studentId")).longValue();
        String semester = configService.getCurrentSemester();

        // Find or create questionnaire
        Map<String, Object> q = questionnaireMapper.findActiveByCourse(courseId, semester);
        Long questionnaireId;
        if (q == null) {
            EduCourse course = courseMapper.selectById(courseId);
            String title = semester + "学期 " + (course != null ? course.getCourseName() : courseId) + " 教学质量评价";
            questionnaireMapper.createQuestionnaire(title, courseId, semester);
            q = questionnaireMapper.findActiveByCourse(courseId, semester);
        }
        if (q == null) return R.fail("无法获取问卷");
        questionnaireId = ((Number) q.get("id")).longValue();

        // Check if already submitted
        int count = questionnaireMapper.countAnswer(questionnaireId, studentId);
        if (count > 0) return R.fail("您已提交过该课程评价");

        EduQuestionnaireAnswer answer = new EduQuestionnaireAnswer();
        answer.setQuestionnaireId(questionnaireId);
        answer.setStudentId(studentId);
        answer.setTeachingScore(toBD(body.get("teachingScore")));
        answer.setContentScore(toBD(body.get("contentScore")));
        answer.setInteractionScore(toBD(body.get("interactionScore")));
        answer.setOverallScore(toBD(body.get("overallScore")));
        answer.setComment((String) body.get("comment"));
        questionnaireMapper.insert(answer);

        // Re-compute evaluations
        try {
            evaluationCompute.computeCourse(courseId);
            EduCourse course = courseMapper.selectById(courseId);
            if (course != null && course.getTeacherId() != null) {
                evaluationCompute.computeTeacher(course.getTeacherId());
            }
        } catch (Exception ignored) {}

        return R.ok();
    }

    @GetMapping("/check")
    public R<?> checkSubmitted(@RequestParam Long courseId, @RequestParam Long studentId) {
        String semester = configService.getCurrentSemester();
        Map<String, Object> q = questionnaireMapper.findActiveByCourse(courseId, semester);
        if (q == null) return R.ok(false);
        Long qId = ((Number) q.get("id")).longValue();
        return R.ok(questionnaireMapper.countAnswer(qId, studentId) > 0);
    }

    private BigDecimal toBD(Object val) {
        if (val == null) return BigDecimal.ZERO;
        return new BigDecimal(val.toString());
    }
}
