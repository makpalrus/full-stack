(function () {
  const { h, icon, Sidebar, fetchJson, Loading, ErrorState, Topbar } = window.QuadLingoUI;
  const { useEffect, useState } = React;

  function App() {
    const [lessons, setLessons] = useState(null);
    const [data, setData] = useState(null);
    const [error, setError] = useState("");
    const [query, setQuery] = useState("");

    function load() {
      setError("");
      Promise.all([fetchJson("/api/lessons"), fetchJson("/api/dashboard")])
        .then(([items, dashboard]) => { setLessons(items); setData(dashboard); })
        .catch(problem => setError(problem.message));
    }
    useEffect(() => { load(); }, []);
    if (error) return h(ErrorState, { message: error, retry: load });
    if (!lessons || !data) return h(Loading);

    const filtered = lessons.filter(lesson => (lesson.title + " " + lesson.description).toLowerCase().includes(query.toLowerCase()));
    const lessonCards = filtered.map((lesson, index) => {
      const quizzes = lesson.quizzes.length
        ? h("div", { className: "quiz-list" }, ...lesson.quizzes.map(quiz => h("div", { className: "quiz-row", key: quiz.id },
          h("span", null, icon("bxs-edit-alt"), quiz.title),
          h("a", { className: "button-blue", href: "/learn/quiz/take?id=" + encodeURIComponent(quiz.id) }, "Start quiz", icon("bx-right-arrow-alt")))))
        : h("p", { className: "empty-quiz" }, "A quiz for this lesson is coming soon.");

      return h("article", { className: "course-card", key: lesson.id },
        h("div", { className: "course-card-head" }, h("span", { className: "course-number" }, String(index + 1).padStart(2, "0")), h("span", { className: "quiz-count" }, icon("bx-list-check"), lesson.quizzes.length + (lesson.quizzes.length === 1 ? " quiz" : " quizzes"))),
        h("h2", null, lesson.title), h("p", { className: "course-description" }, lesson.description),
        h("details", { className: "lesson-notes" }, h("summary", null, "Read lesson notes"), h("div", { className: "lesson-content" }, lesson.content)),
        quizzes
      );
    });

    return h("div", { className: "app-layout" },
      h(Sidebar, { active: "lessons", learnerName: data.learnerName, level: data.studyPlan.level, csrfToken: data.csrfToken }),
      h("main", { className: "main-content" },
        h(Topbar, { data }),
        h("section", { className: "page-intro" }, h("p", { className: "eyebrow" }, "Learn step by step"), h("h1", null, "Kazakh Lessons"), h("p", null, "Choose a lesson, study the topic, and check what you have learned with a quiz.")),
        h("div", { className: "lesson-toolbar" }, h("p", null, lessons.length + (lessons.length === 1 ? " lesson" : " lessons") + " in your course"),
          h("label", { className: "lesson-search" }, icon("bx-search"), h("input", { value: query, onChange: event => setQuery(event.target.value), placeholder: "Search lessons", "aria-label": "Search lessons" }))),
        filtered.length ? h("div", { className: "lesson-grid" }, ...lessonCards)
          : h("div", { className: "empty-card" }, h("h3", null, "No lessons match"), h("p", null, "Try a different search term."))
      )
    );
  }

  ReactDOM.createRoot(document.getElementById("root")).render(h(App));
})();
