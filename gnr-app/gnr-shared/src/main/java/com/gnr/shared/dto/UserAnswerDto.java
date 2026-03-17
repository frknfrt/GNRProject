package com.gnr.shared.dto;

public class UserAnswerDto {

    private int sentenceOrder;
    private String userAnswer;
    private long responseTimeMs;

    public UserAnswerDto() {}

    public int getSentenceOrder() {
        return sentenceOrder;
    }

    public void setSentenceOrder(int sentenceOrder) {
        this.sentenceOrder = sentenceOrder;
    }

    public String getUserAnswer() {
        return userAnswer;
    }

    public void setUserAnswer(String userAnswer) {
        this.userAnswer = userAnswer;
    }

    public long getResponseTimeMs() {
        return responseTimeMs;
    }

    public void setResponseTimeMs(long responseTimeMs) {
        this.responseTimeMs = responseTimeMs;
    }
}