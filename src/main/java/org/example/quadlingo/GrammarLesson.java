package org.example.quadlingo;

import jakarta.persistence.*;

@Entity
@Table(name = "grammar_lessons")
public class GrammarLesson {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "lesson_order", nullable = false)
    private int lessonOrder;

    @Column(nullable = false, length = 2)
    private String level;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(name = "grammar_point", nullable = false, length = 200)
    private String grammarPoint;

    @Column(nullable = false, length = 1500)
    private String explanation;

    @Column(name = "lecture_content", nullable = false, columnDefinition = "TEXT")
    private String lectureContent;

    @Column(name = "example_kazakh", nullable = false, length = 500)
    private String exampleKazakh;

    @Column(name = "example_english", nullable = false, length = 500)
    private String exampleEnglish;

    public Long getId() { return id; }
    public int getLessonOrder() { return lessonOrder; }
    public String getLevel() { return level; }
    public String getTitle() { return title; }
    public String getGrammarPoint() { return grammarPoint; }
    public String getExplanation() { return explanation; }
    public String getLectureContent() { return lectureContent; }
    public String getExampleKazakh() { return exampleKazakh; }
    public String getExampleEnglish() { return exampleEnglish; }
}
