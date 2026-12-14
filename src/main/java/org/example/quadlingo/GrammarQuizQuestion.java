package org.example.quadlingo;

import jakarta.persistence.*;

@Entity
@Table(name = "grammar_quiz_questions")
public class GrammarQuizQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lesson_id", nullable = false)
    private GrammarLesson lesson;

    @Column(name = "question_order", nullable = false)
    private int questionOrder;

    @Column(nullable = false, length = 500)
    private String prompt;

    @Column(name = "option1", nullable = false, length = 300)
    private String option1;

    @Column(name = "option2", nullable = false, length = 300)
    private String option2;

    @Column(name = "option3", nullable = false, length = 300)
    private String option3;

    @Column(name = "option4", nullable = false, length = 300)
    private String option4;

    @Column(name = "correct_option", nullable = false)
    private int correctOption;

    @Column(nullable = false, length = 1000)
    private String explanation;

    public Long getId() { return id; }
    public GrammarLesson getLesson() { return lesson; }
    public int getQuestionOrder() { return questionOrder; }
    public String getPrompt() { return prompt; }
    public String getOption1() { return option1; }
    public String getOption2() { return option2; }
    public String getOption3() { return option3; }
    public String getOption4() { return option4; }
    public int getCorrectOption() { return correctOption; }
    public String getExplanation() { return explanation; }
}
