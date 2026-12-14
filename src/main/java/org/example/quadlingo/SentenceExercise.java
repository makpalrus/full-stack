package org.example.quadlingo;

import jakarta.persistence.*;

@Entity
@Table(name = "sentence_exercises")
public class SentenceExercise {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 2)
    private String level;

    @Column(nullable = false, length = 80)
    private String topic;

    @Column(name = "english_prompt", nullable = false, length = 500)
    private String englishPrompt;

    @Column(name = "kazakh_sentence", nullable = false, length = 500)
    private String kazakhSentence;

    public Long getId() { return id; }
    public String getLevel() { return level; }
    public String getTopic() { return topic; }
    public String getEnglishPrompt() { return englishPrompt; }
    public String getKazakhSentence() { return kazakhSentence; }
}
