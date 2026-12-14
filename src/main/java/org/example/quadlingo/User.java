package org.example.quadlingo;

import jakarta.persistence.*;

import static jakarta.persistence.GenerationType.IDENTITY;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = IDENTITY)
    @Column(name = "id", unique = true, nullable = false)
    private Integer id;

    @Column(name = "name", nullable = false)
    public String name;

    @Column(name = "email", nullable = false, unique = true)
    public String email;

    @Column(name = "password", nullable = false)
    public String password;

    @Column(name = "role", nullable = false)
    public String role;

    @Column(name = "daily_word_goal", nullable = false)
    private int dailyWordGoal = 10;

    @Column(name = "recommended_level", length = 2)
    private String recommendedLevel;

    @Column(name = "placement_score")
    private Integer placementScore;

    public User() {
    }

    public User(String name, String email, String password, String role) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public int getDailyWordGoal() { return dailyWordGoal; }

    public void setDailyWordGoal(int dailyWordGoal) { this.dailyWordGoal = dailyWordGoal; }
    public String getRecommendedLevel() { return recommendedLevel; }
    public void setRecommendedLevel(String recommendedLevel) { this.recommendedLevel = recommendedLevel; }
    public Integer getPlacementScore() { return placementScore; }
    public void setPlacementScore(Integer placementScore) { this.placementScore = placementScore; }
}
