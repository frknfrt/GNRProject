package com.gnr.shared.dto;

public class SentenceDto {

    private int order;
    private String english;
    private String turkish;

    public SentenceDto() {}

    public SentenceDto(int order, String english, String turkish) {
        this.order = order;
        this.english = english;
        this.turkish = turkish;
    }

    public int getOrder() { return order; }
    public void setOrder(int order) { this.order = order; }

    public String getEnglish() { return english; }
    public void setEnglish(String english) { this.english = english; }

    public String getTurkish() { return turkish; }
    public void setTurkish(String turkish) { this.turkish = turkish; }
}
