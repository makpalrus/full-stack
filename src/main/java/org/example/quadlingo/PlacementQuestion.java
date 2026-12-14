package org.example.quadlingo;

import jakarta.persistence.*;

@Entity
@Table(name = "placement_questions")
public class PlacementQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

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

    public Long getId() { return id; }
    public int getQuestionOrder() { return questionOrder; }
    public String getPrompt() { return prompt; }
    public String getOption1() { return option1; }
    public String getOption2() { return option2; }
    public String getOption3() { return option3; }
    public String getOption4() { return option4; }
    public int getCorrectOption() { return correctOption; }
    public String option(int number) {
        return switch (number) { case 1 -> option1; case 2 -> option2; case 3 -> option3; case 4 -> option4; default -> ""; };
    }
}
