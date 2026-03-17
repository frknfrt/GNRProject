package com.gnr.engine;

import com.gnr.shared.dto.AnswerResultDto;
import com.gnr.shared.dto.SentenceDto;

import java.util.ArrayList;
import java.util.List;

public class AnswerEvaluator {

    private static final long TIME_LIMIT = 10000;

    public AnswerResultDto evaluate(
            SentenceDto sentence,
            String userAnswer,
            long responseTimeMs
    ) {

        if (responseTimeMs > TIME_LIMIT) {

            return new AnswerResultDto(
                    false,
                    true,
                    List.of()
            );
        }

        List<String> wrongWords = compareWords(
                sentence.getEnglish(),
                userAnswer
        );

        boolean correct = wrongWords.isEmpty();

        return new AnswerResultDto(
                correct,
                false,
                wrongWords
        );
    }

    private List<String> compareWords(
            String correct,
            String user
    ) {

        String[] correctWords = correct.split(" ");
        String[] userWords = user.split(" ");

        List<String> wrong = new ArrayList<>();

        for (int i = 0; i < Math.min(correctWords.length, userWords.length); i++) {

            if (!correctWords[i].equalsIgnoreCase(userWords[i])) {
                wrong.add(correctWords[i]);
            }
        }

        return wrong;
    }
}