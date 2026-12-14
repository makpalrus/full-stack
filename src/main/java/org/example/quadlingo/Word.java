package org.example.quadlingo;

import jakarta.persistence.*;

@Entity
@Table(name = "words")
public class Word {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String kazakh;

    @Column(nullable = false)
    private String english;

    @Column(nullable = false)
    private String difficulty; 

    @Column(name = "cefr_level", nullable = false, length = 2)
    private String cefrLevel = "A1";

    @Column(nullable = false, length = 80)
    private String topic = "Everyday life";

    @Column(name = "example_kazakh", nullable = false, length = 1000)
    private String exampleKazakh = "";

    @Column(name = "example_english", nullable = false, length = 1000)
    private String exampleEnglish = "";
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getKazakh() {
        return kazakh;
    }

    public void setKazakh(String kazakh) {
        this.kazakh = kazakh;
    }

    public String getEnglish() {
        return english;
    }

    public void setEnglish(String english) {
        this.english = english;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public String getCefrLevel() { return cefrLevel; }
    public void setCefrLevel(String cefrLevel) { this.cefrLevel = cefrLevel; }
    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }
    public String getExampleKazakh() { return exampleKazakh; }
    public void setExampleKazakh(String exampleKazakh) { this.exampleKazakh = exampleKazakh; }
    public String getExampleEnglish() { return exampleEnglish; }
    public void setExampleEnglish(String exampleEnglish) { this.exampleEnglish = exampleEnglish; }
}
