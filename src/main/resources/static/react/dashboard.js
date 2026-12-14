(function () {
  const h = React.createElement;
  const { useEffect, useState } = React;

  const menuGroups = [
    { title: "Menu", items: [
      ["Home", "/learn/dashboard", "bxs-home", true], ["Profile", "/user/profile", "bxs-user"],
      ["All Lessons", "/learn", "bxs-book"], ["Vocabulary", "/vocabulary", "bxs-book-open"],
      ["Grammar", "/grammar", "bxs-spreadsheet"]
    ]},
    { title: "Practice", items: [
      ["Sentence Builder", "/sentence-practice", "bx-text"], ["Review Words", "/review", "bx-repeat"],
      ["Speaking Practice", "/conversation", "bx-conversation"], ["AI Tutor", "/assistant", "bx-message-rounded-dots"]
    ]},
    { title: "Your Journey", items: [
      ["My Progress", "/progress", "bx-line-chart"], ["Leaderboard", "/leaderboard", "bxs-trophy"],
      ["Mini Games", "/game", "bxs-game"], ["Coin Challenge", "/game/coins", "bxs-coin-stack"],
      ["Level Test", "/placement", "bx-target-lock"]
    ]}
  ];

  function icon(name) { return h("i", { className: "bx " + name, "aria-hidden": "true" }); }
  function linkItem(item) {
    return h("a", { key: item[0], href: item[1], className: "nav-item" + (item[3] ? " active" : ""), "aria-current": item[3] ? "page" : undefined }, icon(item[2]), h("span", null, item[0]));
  }

  function Sidebar({ data }) {
    return h("aside", { className: "sidebar", "aria-label": "Main navigation" },
      h("a", { className: "brand", href: "/learn/dashboard" }, h("span", { className: "brand-mark" }, "Q"),
        h("span", { className: "brand-name" }, "QuadLingo", h("small", null, "Learn · Practice · Speak"))),
      ...menuGroups.map(group => h("section", { className: "nav-group", key: group.title },
        h("h2", null, group.title), ...group.items.map(linkItem))),
      h("div", { className: "sidebar-promo" }, h("span", { className: "promo-icon" }, icon("bxs-hot")),
        h("strong", null, "Keep your streak alive"),
        h("p", null, "A few minutes of Kazakh practice each day makes a difference.")),
      h("div", { className: "sidebar-user" }, h("span", { className: "avatar" }, (data.learnerName || "Q").slice(0, 1).toUpperCase()),
        h("span", { className: "user-label" }, h("strong", null, data.learnerName), h("small", null, "Level " + data.studyPlan.level))),
      h("form", { action: "/logout", method: "post", className: "logout-form" },
        h("input", { type: "hidden", name: "_csrf", value: data.csrfToken }),
        h("button", { className: "nav-item logout-button", type: "submit" }, icon("bx-log-out"), h("span", null, "Log Out")))
    );
  }

  function GoalCard({ data }) {
    const progress = data.progress;
    return h("section", { className: "side-card" },
      h("div", { className: "side-title" }, h("h2", null, "Daily Goal"), icon("bx-target-lock")),
      h("div", { className: "goal-layout" },
        h("div", { className: "goal-ring", style: { "--goal": progress.goalPercent + "%" }, role: "img", "aria-label": progress.goalPercent + "% of daily word goal" },
          h("div", { className: "goal-value" }, h("strong", null, progress.wordsToday), h("span", null, "of " + progress.dailyGoal + " words"))),
        h("div", { className: "goal-copy" }, h("strong", null, progress.goalPercent >= 100 ? "Goal reached!" : "Keep it up!"),
          h("p", null, "Reach your daily goal to keep your learning streak strong."))),
      h("a", { className: "goal-link", href: "/vocabulary" }, "Practice vocabulary ", icon("bx-right-arrow-alt"))
    );
  }

  function Dashboard({ data }) {
    const pct = data.courseProgress;
    const recommendedHref = data.studyPlan.quizId ? "/learn/quiz/take?id=" + encodeURIComponent(data.studyPlan.quizId) : "/learn";
    const skillCards = [
      ["Vocabulary", "Learn useful Kazakh words", "/vocabulary", "bxs-book-content", "blue"],
      ["Speaking", "Practice real-life dialogues", "/conversation", "bx-conversation", "orange"],
      ["Grammar", "Understand how Kazakh works", "/grammar", "bxs-edit-alt", "purple"],
      ["Sentence Builder", "Put words in the right order", "/sentence-practice", "bx-text", "green"]
    ];

    return h("div", { className: "app-layout" }, h(Sidebar, { data }),
      h("main", { className: "main-content" },
        h("header", { className: "topbar" },
          h("form", { className: "search", action: "/vocabulary", method: "get" }, icon("bx-search"),
            h("input", { name: "q", type: "search", placeholder: "Search Kazakh words...", "aria-label": "Search Kazakh words" })),
          h("div", { className: "quick-stats" },
            h("div", { className: "quick-stat" }, icon("bxs-hot"), h("span", null, data.progress.streakDays + " day streak")),
            h("div", { className: "quick-stat" }, icon("bxs-coin-stack"), h("span", null, data.score + " points")),
            h("div", { className: "quick-stat" }, icon("bxs-heart"), h("span", null, data.lives + " lives")))),
        h("div", { className: "dashboard-grid" },
          h("section", { className: "main-column" },
            h("section", { className: "hero" },
              h("div", { className: "hero-copy" }, h("p", { className: "eyebrow" }, "Your Kazakh journey continues"),
                h("h1", null, "Hello, " + data.learnerName + "!"),
                h("p", { className: "hero-description" }, "Build your confidence one word at a time. Your next short practice is ready."),
                h("a", { className: "primary-button", href: recommendedHref }, "Continue learning ", icon("bx-right-arrow-alt"))),
              h("div", { className: "hero-art", "aria-label": "Kazakhstan flag" }, h("span", { className: "flag" }, "🇰🇿"), h("span", { className: "speech" }, "Сәлем!"))),
            h("div", { className: "section-heading" }, h("h2", null, "Continue Learning"), h("a", { href: "/learn" }, "View all lessons ", icon("bx-right-arrow-alt"))),
            h("article", { className: "continue-card" },
              h("div", { className: "lesson-summary" }, h("span", { className: "lesson-icon" }, icon("bxs-book-open")),
                h("div", null, h("h3", null, data.studyPlan.lessonTitle || "Start your first lesson"),
                  h("p", null, data.studyPlan.reason || "Choose a lesson to begin your learning journey."),
                  h("div", { className: "progress-meta" }, h("span", null, "Course progress"), h("span", null, data.completedQuizzes + "/" + data.totalQuizzes)),
                  h("div", { className: "progress-track", "aria-label": "Course progress " + pct + "%" }, h("span", { style: { width: pct + "%" } })))),
              h("div", { className: "continue-actions" }, h("span", { className: "level-pill" }, icon("bx-bar-chart-alt-2"), data.studyPlan.level),
                h("a", { className: "button-blue", href: recommendedHref }, "Continue", icon("bx-right-arrow-alt")))),
            h("div", { className: "section-heading" }, h("h2", null, "Build Your Skills")),
            h("div", { className: "skill-grid" }, ...skillCards.map(skill => h("a", { className: "skill-card", href: skill[2], key: skill[0] },
              h("span", { className: "skill-icon " + skill[4] }, icon(skill[3])), h("strong", null, skill[0]), h("small", null, skill[1])))),
            h("div", { className: "section-heading lesson-heading" }, h("h2", null, "Your Learning Snapshot"), h("a", { href: "/progress" }, "Full progress ", icon("bx-right-arrow-alt"))),
            h("div", { className: "snapshot-grid" },
              h("article", { className: "snapshot-card" }, h("span", { className: "snapshot-icon lavender" }, icon("bx-check-circle")), h("div", null, h("strong", null, data.progress.testsTaken), h("small", null, "Tests completed"))),
              h("article", { className: "snapshot-card" }, h("span", { className: "snapshot-icon mint" }, icon("bx-bullseye")), h("div", null, h("strong", null, data.progress.accuracyPercent + "%"), h("small", null, "Quiz accuracy"))),
              h("article", { className: "snapshot-card" }, h("span", { className: "snapshot-icon peach" }, icon("bxs-book")), h("div", null, h("strong", null, data.progress.lessonsCompleted), h("small", null, "Lessons completed"))))),
          h("aside", { className: "right-column" },
            h(GoalCard, { data }),
            h("section", { className: "side-card streak-card" }, h("div", { className: "side-title" }, h("h2", null, "Your Streak"), icon("bxs-hot")),
              h("div", { className: "streak-content" }, h("span", { className: "streak-flame" }, icon("bxs-hot")), h("div", null,
                h("strong", null, data.progress.streakDays + " days"), h("small", null, "Learning every day adds up")))),
            h("section", { className: "side-card" }, h("div", { className: "side-title" }, h("h2", null, "Leaderboard"), h("a", { href: "/leaderboard" }, "View all")),
              data.topPlayers.length ? h("ol", { className: "leader-list" }, ...data.topPlayers.map((player, index) => h("li", { key: player.name + index },
                h("span", { className: "rank" + (index === 0 ? " gold" : "") }, index + 1), h("span", { className: "leader-avatar" }, (player.name || "Q").slice(0, 1).toUpperCase()),
                h("strong", { className: "leader-name" }, player.name), h("span", { className: "leader-score" }, player.score + " pts"))))
                : h("p", { className: "muted-copy" }, "Complete a quiz to appear here.")),
            h("section", { className: "side-card certificate-card" }, h("div", { className: "side-title" }, h("h2", null, "Course Certificate"), icon("bxs-award")),
              h("p", null, data.completedQuizzes + " of " + data.totalQuizzes + " quizzes completed. Finish the course to earn your certificate."),
              h("a", { className: "certificate-button", href: "/certificate" }, "View course progress"))
          )
        )
      )
    );
  }

  function App() {
    const [data, setData] = useState(null);
    const [error, setError] = useState("");
    useEffect(() => {
      let active = true;
      fetch("/api/dashboard", { credentials: "same-origin", headers: { Accept: "application/json" } })
        .then(response => {
          if (response.status === 401) { window.location.assign("/login"); throw new Error("Please sign in again."); }
          if (!response.ok) throw new Error("We could not load your dashboard. Please try again.");
          return response.json();
        })
        .then(payload => { if (active) setData(payload); })
        .catch(problem => { if (active) setError(problem.message || "Connection error. Please refresh the page."); });
      return () => { active = false; };
    }, []);
    if (error) return h("main", { className: "message-screen", role: "alert" }, h("div", { className: "error-card" },
      h("span", { className: "error-icon" }, icon("bx-wifi-off")), h("h1", null, "Dashboard unavailable"), h("p", null, error),
      h("button", { className: "button-blue", onClick: () => window.location.reload() }, "Try again")));
    if (!data) return h("div", { className: "app-layout" }, h("aside", { className: "sidebar skeleton-sidebar" }),
      h("main", { className: "main-content loading-content", "aria-live": "polite" }, h("p", null, "Loading your learning dashboard…"), h("div", { className: "skeleton hero-skeleton" }), h("div", { className: "skeleton card-skeleton" })));
    return h(Dashboard, { data });
  }

  ReactDOM.createRoot(document.getElementById("root")).render(h(App));
})();
