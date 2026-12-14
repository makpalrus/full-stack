(function () {
  const { h, icon, Sidebar, fetchJson, Loading, ErrorState, Topbar } = window.QuadLingoUI;
  const { useEffect, useState } = React;

  function App() {
    const [params, setParams] = useState(() => new URLSearchParams(window.location.search));
    const [data, setData] = useState(null);
    const [error, setError] = useState("");
    const [busyWord, setBusyWord] = useState(null);
    const [notice, setNotice] = useState("");
    const queryString = params.toString();

    useEffect(() => {
      let active = true;
      fetchJson("/api/vocabulary" + (queryString ? "?" + queryString : ""))
        .then(payload => { if (active) { setData(payload); setError(""); } })
        .catch(problem => { if (active) setError(problem.message); });
      return () => { active = false; };
    }, [queryString]);

    function applyFilters(event) {
      event.preventDefault();
      const values = new FormData(event.currentTarget);
      const next = new URLSearchParams();
      ["q", "level", "topic"].forEach(name => { const value = values.get(name); if (value) next.set(name, value); });
      if (values.get("savedOnly") === "true") next.set("savedOnly", "true");
      window.history.replaceState(null, "", "/vocabulary" + (next.size ? "?" + next : ""));
      setParams(next);
    }

    function clearFilters(event) {
      const form = event.currentTarget.form;
      form.elements.q.value = "";
      form.elements.level.value = "";
      form.elements.topic.value = "";
      form.elements.savedOnly.value = "false";
      const next = new URLSearchParams();
      window.history.replaceState(null, "", "/vocabulary");
      setParams(next);
    }

    function toggleSaved(word) {
      if (!data || busyWord === word.id) return;
      setBusyWord(word.id);
      fetchJson("/api/vocabulary/" + word.id + "/saved", { method: "POST", headers: { "X-CSRF-TOKEN": data.csrfToken } })
        .then(result => {
          setData(current => ({ ...current, words: current.savedOnly && !result.saved
            ? current.words.filter(item => item.id !== word.id)
            : current.words.map(item => item.id === word.id ? { ...item, saved: result.saved } : item) }));
          setNotice(result.saved ? "Word saved to your vocabulary." : "Word removed from your saved list.");
        })
        .catch(problem => setNotice(problem.message))
        .finally(() => setBusyWord(null));
    }

    function renderWord(word) {
      return h("article", { className: "word-card", key: word.id },
        h("div", { className: "word-card-top" },
          h("span", { className: "level-tag" }, word.level),
          h("button", { type: "button", className: word.saved ? "bookmark-button active" : "bookmark-button", onClick: () => toggleSaved(word), disabled: busyWord === word.id, "aria-label": word.saved ? "Remove saved word" : "Save word" }, icon(word.saved ? "bxs-bookmark" : "bx-bookmark"))),
        h("h3", { className: "word-kazakh", lang: "kk" }, word.kazakh),
        h("p", { className: "word-english" }, word.english), h("span", { className: "topic-tag" }, word.topic),
        h("div", { className: "word-example" }, h("strong", null, "Example sentence"), h("p", { lang: "kk" }, word.exampleKazakh || "—"), h("p", { className: "translation" }, word.exampleEnglish || "—")),
        h("button", { type: "button", className: "listen-button", onClick: () => {
          if (!("speechSynthesis" in window)) { setNotice("Speech is not available in this browser."); return; }
          const utterance = new SpeechSynthesisUtterance(word.kazakh);
          utterance.lang = "kk-KZ";
          window.speechSynthesis.speak(utterance);
        } }, icon("bx-volume-full"), " Listen")
      );
    }

    if (error) return h(ErrorState, { message: error, retry: () => { setError(""); setParams(new URLSearchParams(window.location.search)); } });
    if (!data) return h(Loading);

    const filterForm = h("form", { className: "filter-panel", onSubmit: applyFilters },
      h("label", { className: "search-field" }, h("span", null, "Search"), h("input", { type: "search", name: "q", defaultValue: data.query, placeholder: "Kazakh or English word" })),
      h("label", null, h("span", null, "Level"), h("select", { name: "level", defaultValue: data.selectedLevel || "" }, h("option", { value: "" }, "All levels"), ...data.levels.map(level => h("option", { key: level, value: level }, level)))),
      h("label", null, h("span", null, "Topic"), h("select", { name: "topic", defaultValue: data.selectedTopic || "" }, h("option", { value: "" }, "All topics"), ...data.topics.map(topic => h("option", { key: topic, value: topic }, topic)))),
      h("input", { type: "hidden", name: "savedOnly", value: data.savedOnly ? "true" : "false" }),
      h("button", { className: "button-blue", type: "submit" }, icon("bx-filter-alt"), " Apply filters"),
      h("button", { className: "text-button", type: "button", onClick: clearFilters }, "Clear")
    );

    const savedFilter = h("button", { type: "button", className: data.savedOnly ? "saved-filter selected" : "saved-filter", onClick: () => {
      const next = new URLSearchParams(params);
      if (data.savedOnly) next.delete("savedOnly"); else next.set("savedOnly", "true");
      window.history.replaceState(null, "", "/vocabulary" + (next.size ? "?" + next : ""));
      setParams(next);
    } }, icon("bxs-bookmark"), data.savedOnly ? " Show all words" : " My saved words");

    const wordResults = data.words.length
      ? h("div", { className: "vocab-grid" }, ...data.words.map(renderWord))
      : h("div", { className: "empty-card" }, h("span", null, icon("bx-search-alt")), h("h3", null, "No words found"), h("p", null, "Try another search or filter. New words will appear here."));

    return h("div", { className: "app-layout" },
      h(Sidebar, { active: "vocabulary", learnerName: data.learnerName, level: data.level, csrfToken: data.csrfToken }),
      h("main", { className: "main-content" },
        h(Topbar, { data }),
        h("section", { className: "page-intro" }, h("p", { className: "eyebrow" }, "Build your word bank"), h("h1", null, "Kazakh Vocabulary"), h("p", null, "Learn Kazakh words first, then check the English meaning and example sentence.")),
        filterForm,
        h("div", { className: "word-results-heading" }, h("div", null, h("h2", null, data.savedOnly ? "Saved Words" : "Explore Words"), h("p", null, data.words.length + (data.words.length === 1 ? " word" : " words") + " found")), savedFilter),
        notice && h("p", { className: "status-message", role: "status" }, notice),
        wordResults
      )
    );
  }

  ReactDOM.createRoot(document.getElementById("root")).render(h(App));
})();
