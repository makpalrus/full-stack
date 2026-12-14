(function () {
  const { h, icon, Sidebar, fetchJson, Loading, ErrorState, Topbar } = window.QuadLingoUI;
  const { useEffect, useState } = React;

  function App() {
    const [data, setData] = useState(null);
    const [error, setError] = useState("");
    const [saving, setSaving] = useState(false);
    const [notice, setNotice] = useState("");

    function load() {
      setError("");
      fetchJson("/api/progress").then(setData).catch(problem => setError(problem.message));
    }
    useEffect(() => { load(); }, []);

    function updateGoal(event) {
      event.preventDefault();
      const dailyGoal = Number(new FormData(event.currentTarget).get("dailyGoal"));
      setSaving(true);
      setNotice("");
      fetchJson("/api/progress/goal", {
        method: "PUT",
        headers: { "Content-Type": "application/json", "X-CSRF-TOKEN": data.csrfToken },
        body: JSON.stringify({ dailyGoal })
      }).then(payload => { setData(payload); setNotice("Daily goal updated."); })
        .catch(problem => setNotice(problem.message))
        .finally(() => setSaving(false));
    }

    if (error) return h(ErrorState, { message: error, retry: load });
    if (!data) return h(Loading);
    const progress = data.progress;
    const plan = data.studyPlan;

    const statInfo = [
      ["Completed quizzes", progress.testsTaken, "bx-check-circle", "blue"],
      ["Lessons practiced", progress.lessonsCompleted, "bxs-book-open", "purple"],
      ["Answer accuracy", progress.accuracyPercent + "%", "bx-bullseye", "green"],
      ["Learning streak", progress.streakDays + " days", "bxs-hot", "orange"]
    ];
    const stats = statInfo.map(([label, value, glyph, tone]) => h("article", { className: "progress-stat", key: label },
      h("span", { className: "skill-icon " + tone }, icon(glyph)), h("small", null, label), h("strong", null, value)));

    const goalPanel = h("section", { className: "learning-panel" },
      h("div", { className: "panel-heading" }, h("span", { className: "panel-icon mint" }, icon("bx-target-lock")), h("div", null, h("h2", null, "Daily Goal"), h("p", null, "Words practiced today"))),
      h("div", { className: "goal-detail-row" }, h("strong", null, progress.wordsToday + " / " + progress.dailyGoal), h("span", null, progress.goalPercent + "%")),
      h("div", { className: "progress-track large" }, h("span", { style: { width: progress.goalPercent + "%" } })),
      notice && h("p", { className: "status-message", role: "status" }, notice),
      h("form", { className: "goal-form", onSubmit: updateGoal }, h("label", { htmlFor: "daily-goal" }, "Set your daily word goal"),
        h("input", { id: "daily-goal", type: "number", name: "dailyGoal", min: 1, max: 100, defaultValue: progress.dailyGoal, required: true }),
        h("button", { className: "button-blue", type: "submit", disabled: saving }, saving ? "Saving…" : "Save goal"))
    );

    const suggestedWords = plan.suggestedWords.length
      ? h("ul", null, ...plan.suggestedWords.map(word => h("li", { key: word.id }, h("b", null, word.kazakh), h("span", null, word.english))))
      : h("p", null, "No words are available for this level yet.");
    const recommendedAction = plan.quizId
      ? h("a", { className: "button-blue", href: "/learn/quiz/take?id=" + encodeURIComponent(plan.quizId) }, "Start recommended quiz", icon("bx-right-arrow-alt"))
      : h("a", { className: "button-blue", href: "/learn" }, "Browse lessons", icon("bx-right-arrow-alt"));
    const recommendationPanel = h("section", { className: "learning-panel recommendation-panel" },
      h("div", { className: "panel-heading" }, h("span", { className: "panel-icon lavender" }, icon("bx-bulb")), h("div", null, h("h2", null, "Recommended Next Step"), h("p", null, "A suggestion based on your level and quiz results."))),
      h("span", { className: "level-tag" }, plan.level), h("h3", null, plan.lessonTitle || "Explore your first lesson"), h("p", null, plan.reason),
      recommendedAction,
      h("div", { className: "suggested-words" }, h("strong", null, "Suggested words"), suggestedWords)
    );

    const attempts = progress.recentAttempts.map(attempt => {
      const answers = attempt.answers.map((answer, index) => h("li", { key: index, className: answer.correct ? "correct-answer" : "incorrect-answer" },
        h("strong", null, answer.question), h("span", null, "Your answer: " + (answer.selectedAnswer || "—")),
        !answer.correct && h("span", null, "Correct answer: " + answer.correctAnswer)));
      return h("details", { className: "attempt-card", key: attempt.id },
        h("summary", null, h("span", { className: "attempt-title" }, h("strong", null, attempt.quizTitle), h("small", null, attempt.lessonTitle)),
          h("span", { className: "attempt-result" }, attempt.correctAnswers + "/" + attempt.totalQuestions + " · " + attempt.accuracy + "%")),
        h("ol", { className: "answer-list" }, ...answers));
    });
    const historyContent = attempts.length ? h("div", { className: "attempt-list" }, ...attempts)
      : h("div", { className: "empty-card" }, h("p", null, "No completed quizzes yet. Your results will appear here."));

    return h("div", { className: "app-layout" },
      h(Sidebar, { active: "progress", learnerName: data.learnerName, level: plan.level, csrfToken: data.csrfToken }),
      h("main", { className: "main-content" },
        h(Topbar, { data }),
        h("section", { className: "page-intro" }, h("p", { className: "eyebrow" }, "Your learning journey"), h("h1", null, "My Learning Progress"), h("p", null, "See your results, keep your daily routine, and choose what to study next.")),
        h("div", { className: "stat-grid" }, ...stats),
        h("div", { className: "progress-columns" }, goalPanel, recommendationPanel),
        h("section", { className: "learning-panel history-panel" },
          h("div", { className: "panel-heading" }, h("span", { className: "panel-icon peach" }, icon("bx-history")), h("div", null, h("h2", null, "Quiz History"), h("p", null, "Review your answers and learn from mistakes."))),
          historyContent),
        h("section", { className: "learning-panel certificate-panel" }, h("span", { className: "panel-icon gold" }, icon("bxs-award")),
          h("div", null, h("h2", null, "Course Certificate"), h("p", null, "Complete each course quiz to unlock your certificate.")),
          h("a", { className: "text-link", href: "/certificate" }, "Check certificate status", icon("bx-right-arrow-alt")))
      )
    );
  }

  ReactDOM.createRoot(document.getElementById("root")).render(h(App));
})();
