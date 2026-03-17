package com.gnr.engine;

import com.gnr.shared.dto.SentenceDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class SentenceGenerator {
    @Autowired
    private  GeminiService geminiService;
    public List<SentenceDto> generateSession() {

//            return geminiService.getGeneratedSentences();



        List<SentenceDto> sentences = new ArrayList<>();

        sentences.add(new SentenceDto(1, "I wake up early", "Erken uyanırım."));
        sentences.add(new SentenceDto(2, "I drink coffee", "Kahve içerim."));
        sentences.add(new SentenceDto(3, "I go to work", "İşe giderim."));
        sentences.add(new SentenceDto(4, "I start working", "Çalışmaya başlarım."));
        sentences.add(new SentenceDto(5, "I have lunch", "Öğle yemeği yerim."));
        sentences.add(new SentenceDto(6, "I finish work", "İşi bitiririm."));
        sentences.add(new SentenceDto(7, "I go home", "Eve giderim."));
        sentences.add(new SentenceDto(8, "I watch TV", "Televizyon izlerim."));
        sentences.add(new SentenceDto(9, "I read a book", "Kitap okurum."));
        sentences.add(new SentenceDto(10, "I go to sleep", "Uyumaya giderim."));

        return sentences;
    }
}
