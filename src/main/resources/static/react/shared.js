(function () {
  const h = React.createElement;
  const groups = [
    { title: "Menu", items: [["Home", "/learn/dashboard", "bxs-home", "home"], ["Profile", "/user/profile", "bxs-user", "profile"], ["All Lessons", "/learn", "bxs-book", "lessons"], ["Vocabulary", "/vocabulary", "bxs-book-open", "vocabulary"], ["Grammar", "/grammar", "bxs-spreadsheet", "grammar"]] },
    { title: "Practice", items: [["Sentence Builder", "/sentence-practice", "bx-text", "sentences"], ["Review Words", "/review", "bx-repeat", "review"], ["Speaking Practice", "/conversation", "bx-conversation", "speaking"], ["AI Tutor", "/assistant", "bx-message-rounded-dots", "assistant"]] },
    { title: "Your Journey", items: [["My Progress", "/progress", "bx-line-chart", "progress"], ["Leaderboard", "/leaderboard", "bxs-trophy", "leaderboard"], ["Mini Games", "/game", "bxs-game", "games"], ["Coin Challenge", "/game/coins", "bxs-coin-stack"], ["Level Test", "/placement", "bx-target-lock", "placement"], ["Certificate", "/certificate", "bx-certification", "certificate"]] }
  ];

  function icon(name) { return h("i", { className: "bx " + name, "aria-hidden": "true" }); }
  function Sidebar({ active, learnerName, level, csrfToken, isAdmin }) {
    return h("aside", { className: "sidebar", "aria-label": "Main navigation" },
      h("a", { className: "brand", href: "/learn/dashboard" }, h("span", { className: "brand-mark" }, "Q"), h("span", { className: "brand-name" }, "QuadLingo", h("small", null, "Learn · Practice · Speak"))),
      ...(isAdmin ? [] : groups).map(group => h("section", { className: "nav-group", key: group.title }, h("h2", null, group.title),
        ...group.items.map(([label, href, glyph, id]) => h("a", { key: label, href, className: "nav-item" + (active === id ? " active" : ""), "aria-current": active === id ? "page" : undefined }, icon(glyph), h("span", null, label))))),
      isAdmin && h("section", { className: "nav-group" }, h("h2", null, "Admin"),
        h("a", { className: "nav-item" + (active === "admin" ? " active" : ""), href: "/admin/profile" }, icon("bxs-cog"), h("span", null, "Admin dashboard")),
        h("a", { className: "nav-item" + (active === "admin-learning" ? " active" : ""), href: "/learn" }, icon("bxs-book"), h("span", null, "Course content"))),
      h("div", { className: "sidebar-promo" }, h("span", { className: "promo-icon" }, icon("bxs-hot")), h("strong", null, "Keep your streak alive"), h("p", null, "A few minutes of Kazakh practice each day makes a difference.")),
      h("div", { className: "sidebar-user" }, h("span", { className: "avatar" }, (learnerName || "Q").slice(0, 1).toUpperCase()), h("span", { className: "user-label" }, h("strong", null, learnerName || "Learner"), h("small", null, level ? "Level " + level : "Kazakh learner"))),
      h("form", { action: "/logout", method: "post", className: "logout-form" }, h("input", { type: "hidden", name: "_csrf", value: csrfToken || "" }), h("button", { className: "nav-item logout-button", type: "submit" }, icon("bx-log-out"), h("span", null, "Log Out")))
    );
  }

  function fetchJson(url, options) {
    return fetch(url, Object.assign({ credentials: "same-origin", headers: { Accept: "application/json" } }, options || {})).then(async response => {
      if (response.status === 401) { window.location.assign("/login"); throw new Error("Please sign in again."); }
      const contentType = response.headers.get("content-type") || "";
      const body = contentType.includes("json") ? await response.json().catch(() => ({})) : {};
      if (!response.ok) throw new Error(body.message || body.error || body.detail || "Request failed. Please try again.");
      return body;
    });
  }

  function Loading() { return h("div", { className: "boot-screen", role: "status" }, "Loading your learning page…"); }
  function ErrorState({ message, retry }) { return h("main", { className: "message-screen", role: "alert" }, h("div", { className: "error-card" }, h("span", { className: "error-icon" }, icon("bx-wifi-off")), h("h1", null, "Page unavailable"), h("p", null, message), h("button", { className: "button-blue", onClick: retry }, "Try again"))); }
  function Topbar({ data, searchLabel }) {
    const stats = [];
    if (data?.progress) stats.push(h("a", { className: "quick-stat", href: "/progress", key: "streak" }, icon("bxs-hot"), h("span", null, data.progress.streakDays + " day streak")));
    if (typeof data?.score === "number") stats.push(h("div", { className: "quick-stat", key: "score" }, icon("bxs-coin-stack"), h("span", null, data.score + " points")));
    if (typeof data?.lives === "number") stats.push(h("div", { className: "quick-stat", key: "lives" }, icon("bxs-heart"), h("span", null, data.lives + " lives")));
    return h("header", { className: "topbar" }, h("form", { className: "search", action: "/vocabulary", method: "get" }, icon("bx-search"), h("input", { name: "q", type: "search", placeholder: searchLabel || "Search Kazakh words...", "aria-label": "Search Kazakh words" })), h("div", { className: "quick-stats" }, ...stats));
  }

  window.QuadLingoUI = { h, icon, Sidebar, fetchJson, Loading, ErrorState, Topbar };
})();
