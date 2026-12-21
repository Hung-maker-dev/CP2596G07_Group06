//-------------------------- MAIN ----------------------------//
//  Filename	:	PaperService.java
//  Purpose		:	UC19.1 Builds an exam paper from the question bank: random questions by difficulty, or every question of a course for an adaptive exam.
//  Create date	:	21/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.util;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import mypack.ebeans.*;
import mypack.sbeans.*;

/** UC19.1 Builds an exam paper from the question bank: random questions by difficulty, or every question of a course for an adaptive exam. */
@Stateless
public class PaperService {
    public static final String[] LEVELS = {"Easy", "Medium", "Hard"};
    @EJB private QuestionFacade questions;
    @EJB private ExamPaperFacade papers;
    @EJB private ExamPaperQuestionFacade paperQuestions;
    @EJB private AuditService audit;

    /** Active questions of a course; every difficulty when level is null. */
    public List<Question> bank(Subject subject, String level) {
        return new ArrayList<>(questions.findBy("subject", subject).stream().filter(q -> "Active".equals(q.getStatus()) && (level == null || level.equals(q.getDifficulty()))).toList());
    }

    /** Why a random paper cannot be made from these numbers of easy, medium and hard questions; null when it can. */
    public String problem(Subject subject, int[] need) {
        if (Arrays.stream(need).anyMatch(n -> n < 0) || Arrays.stream(need).sum() < 1) return Lang.t("The number of questions per difficulty cannot be negative, and the total must be at least 1");
        for (int i = 0; i < LEVELS.length; i++) {
            int has = bank(subject, LEVELS[i]).size();
            if (has < need[i]) return Lang.t("The question bank only has ") + has + Lang.t(" questions of difficulty ") + Lang.code(LEVELS[i]) + Lang.t(" that are active (needed: ") + need[i] + ")";
        }
        return null;
    }

    /** A paper with random questions; call problem first. */
    public ExamPaper random(Subject subject, ExamType type, String title, int[] need, AppUser user) {
        List<Question> chosen = new ArrayList<>(); Random rnd = new Random();
        for (int i = 0; i < LEVELS.length; i++) { List<Question> pool = bank(subject, LEVELS[i]); Collections.shuffle(pool, rnd); chosen.addAll(pool.subList(0, need[i])); }
        return store(subject, type, title, chosen, user);
    }

    /** The question pool of an adaptive exam: every active question of the course. */
    public ExamPaper pool(Subject subject, ExamType type, String title, AppUser user) { return store(subject, type, title, bank(subject, null), user); }

    /** Saves the paper; the marks add up to the maximum score of the exam type. */
    private ExamPaper store(Subject subject, ExamType type, String title, List<Question> chosen, AppUser user) {
        ExamPaper p = new ExamPaper(); p.setSubject(subject); p.setExamType(type); p.setTitle(title.trim()); p.setCreatedBy(user); papers.createWithId(p);
        BigDecimal each = type.getMaxScore().divide(BigDecimal.valueOf(chosen.size()), 2, RoundingMode.DOWN), used = BigDecimal.ZERO;
        for (int i = 0; i < chosen.size(); i++) {
            BigDecimal m = i == chosen.size() - 1 ? type.getMaxScore().subtract(used) : each; used = used.add(m);
            ExamPaperQuestion q = new ExamPaperQuestion(); q.setPaperID(p.getPaperID()); q.setQuestionID(chosen.get(i).getQuestionID()); q.setMark(m); q.setSortOrder(i + 1); paperQuestions.create(q);
        }
        audit.record(user, "Create", p, p.getTitle() + ", " + chosen.size() + " questions");
        return p;
    }
}
