package mypack.mbeans;

import mypack.util.Lang;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import mypack.ebeans.ExamApplication;
import mypack.ebeans.ExamResult;
import mypack.sbeans.ExamApplicationFacade;
import mypack.sbeans.ExamResultFacade;

/** Stores an online attempt and its result atomically. */
@Stateless
public class ExamSubmissionWorkflow {
    @EJB private ExamApplicationFacade applications;
    @EJB private ExamResultFacade results;

    public ExamResult submit(Integer applicationId, BigDecimal score, String suggestedLevel, Boolean passed) {
        ExamApplication application = applications.find(applicationId);
        if (application == null || !"Accepted".equals(application.getStatus())
                || !"Online".equals(application.getExam().getMode())) {
            throw new IllegalStateException(Lang.t("The exam application is not valid or not accepted yet"));
        }
        if (application.getSubmittedAt() != null) {
            return results.findBy("application", application).stream().findFirst()
                    .orElseThrow(() -> new IllegalStateException(Lang.t("The exam was submitted but has no result yet; please contact an advisor")));
        }

        ExamResult result = new ExamResult();
        result.setApplication(application);
        result.setScore(score);
        result.setSuggestedLevel(suggestedLevel);
        result.setIsPassed(passed);
        application.setSubmittedAt(LocalDateTime.now());
        applications.edit(application);
        results.create(result);
        return result;
    }
}
