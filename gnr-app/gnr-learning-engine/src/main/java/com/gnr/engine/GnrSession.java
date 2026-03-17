package com.gnr.engine;


import com.gnr.shared.dto.SentenceDto;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

// com.gnr.engine.GnrSession
public class GnrSession {
    private List<SentenceDto> sentences;
    private Queue<SentenceDto> missedQueue = new LinkedList<>();
    private List<String> mistakeWords = new ArrayList<>();
    private int currentIndex = 0;

    public GnrSession(List<SentenceDto> sentences) {
        this.sentences = sentences;
    }

    public SentenceDto getCurrentSentence() {
        if (currentIndex < sentences.size()) {
            return sentences.get(currentIndex);
        }
        return missedQueue.peek(); // Missed olanları sırayla döner
    }

    public void nextSentence() {
        if (currentIndex < sentences.size()) {
            currentIndex++;
        } else {
            missedQueue.poll(); // Yanlış yapılanlardan birini eksilt
        }
    }

    public boolean isFinished() {
        return currentIndex >= sentences.size() && missedQueue.isEmpty();
    }

    public void addMissed(SentenceDto sentence) {
        // Aynı cümle tekrar tekrar eklenmesin diye kontrol eklenebilir
        if (!missedQueue.contains(sentence)) {
            missedQueue.add(sentence);
        }
    }
    public void addMistakeWord(String word) {
        mistakeWords.add(word);
    }
}