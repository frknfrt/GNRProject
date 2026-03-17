package com.gnr.shared.dto;

import java.util.List;

public class AnswerResultDto {

    private boolean correct;
    private boolean timeout;
    private List<String> wrongWords;

    private String correctAnswer;
    private SentenceDto nextSentence;
    private boolean sessionFinished;

    public AnswerResultDto(
            boolean correct,
            boolean timeout,
            List<String> wrongWords
    ) {
        this.correct = correct;
        this.timeout = timeout;
        this.wrongWords = wrongWords;
    }

    public boolean isCorrect() {
        return correct;
    }

    public void setCorrect(boolean correct) {
        this.correct = correct;
    }

    public boolean isTimeout() {
        return timeout;
    }

    public void setTimeout(boolean timeout) {
        this.timeout = timeout;
    }

    public List<String> getWrongWords() {
        return wrongWords;
    }

    public void setWrongWords(List<String> wrongWords) {
        this.wrongWords = wrongWords;
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }

    public void setCorrectAnswer(String correctAnswer) {
        this.correctAnswer = correctAnswer;
    }

    public SentenceDto getNextSentence() {
        return nextSentence;
    }

    public void setNextSentence(SentenceDto nextSentence) {
        this.nextSentence = nextSentence;
    }

    public boolean isSessionFinished() {
        return sessionFinished;
    }

    public void setSessionFinished(boolean sessionFinished) {
        this.sessionFinished = sessionFinished;
    }
}