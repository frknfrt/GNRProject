package com.gnr.api.Controller;

import com.gnr.engine.AnswerEvaluator;
import com.gnr.engine.GnrSession;
import com.gnr.engine.SentenceGenerator;
import com.gnr.shared.dto.SentenceDto;
import com.gnr.shared.dto.UserAnswerDto;
import com.gnr.shared.dto.AnswerResultDto;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(origins = "http://localhost:3000")
@RequestMapping("/api/session")
public class SessionController {

    private SentenceGenerator generator = new SentenceGenerator();

    private AnswerEvaluator evaluator = new AnswerEvaluator();

    private GnrSession session;

    @GetMapping("/start")
    public SentenceDto start() {

        session = new GnrSession(
                generator.generateSession()
        );

        return session.getCurrentSentence();
    }
    @PostMapping("/answer")
    public AnswerResultDto answer(@RequestBody UserAnswerDto dto) {

        SentenceDto current = session.getCurrentSentence();

        AnswerResultDto result =
                evaluator.evaluate(
                        current,
                        dto.getUserAnswer(),
                        dto.getResponseTimeMs()
                );

        // doğru cevap her zaman dönsün
        result.setCorrectAnswer(current.getEnglish());

        if (!result.isCorrect()) {

            session.addMissed(current);

            result.getWrongWords()
                    .forEach(session::addMistakeWord);
        }

        session.nextSentence();

        // Eğer session bittiyse
        if (session.isFinished()) {

            result.setSessionFinished(true);
            result.setNextSentence(null);

        } else {

            result.setNextSentence(
                    session.getCurrentSentence()
            );

            result.setSessionFinished(false);
        }

        return result;
    }
}