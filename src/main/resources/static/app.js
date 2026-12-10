const $ = (selector) => document.querySelector(selector);
const tracks = ["Foundations", "Joins", "Aggregates", "Subqueries", "Window functions"];
const schema = [
  { name: "employees", count: 12, columns: [["employee_id", "INT · PK"], ["first_name", "VARCHAR"], ["last_name", "VARCHAR"], ["job_title", "VARCHAR"], ["salary", "DECIMAL"], ["hire_date", "DATE"], ["department_id", "INT · FK"], ["manager_id", "INT · FK"]] },
  { name: "departments", count: 5, columns: [["department_id", "INT · PK"], ["department_name", "VARCHAR"], ["city", "VARCHAR"]] },
  { name: "projects", count: 5, columns: [["project_id", "INT · PK"], ["project_name", "VARCHAR"], ["budget", "DECIMAL"], ["department_id", "INT · FK"]] },
  { name: "assignments", count: 18, columns: [["employee_id", "INT · FK"], ["project_id", "INT · FK"], ["hours_per_week", "INT"]] }
];
const state = { challenges: [], current: 0, solved: loadSolved(), result: null, loading: false };

function loadSolved() { try { return new Set(JSON.parse(localStorage.getItem("querycraft-solved") || "[]")); } catch (_) { return new Set(); } }
function escapeHtml(value) { return String(value ?? "").replace(/[&<>"']/g, character => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[character])); }
function currentChallenge() { return state.challenges[state.current]; }

function renderLessons(filter = "") {
  const normalized = filter.trim().toLowerCase();
  const list = $("#lessonList");
  list.innerHTML = tracks.map(track => {
    const entries = state.challenges.filter(item => item.track === track && (!normalized || `${item.title} ${item.concept} ${item.difficulty}`.toLowerCase().includes(normalized)));
    if (!entries.length) return "";
    return `<div class="lesson-group-label">${escapeHtml(track.toUpperCase())}</div>${entries.map(item => {
      const index = state.challenges.indexOf(item);
      const active = index === state.current;
      const solved = state.solved.has(item.id);
      return `<button class="lesson-item ${active ? "selected" : ""} ${solved ? "solved" : ""}" data-index="${index}" aria-current="${active ? "step" : "false"}"><span class="lesson-index">${solved ? "✓" : String(item.order).padStart(2, "0")}</span><span class="lesson-name">${escapeHtml(item.title)}</span>${solved ? `<span class="lesson-check">✓</span>` : `<span class="lesson-time">${item.estimatedMinutes}m</span>`}</button>`;
    }).join("")}`;
  }).join("") || `<div class="lesson-group-label">NO MATCHING LESSON</div>`;
  list.querySelectorAll(".lesson-item").forEach(button => button.addEventListener("click", () => selectChallenge(Number(button.dataset.index))));
  renderProgress();
}

function renderProgress() {
  const total = state.challenges.length;
  const solved = state.challenges.filter(item => state.solved.has(item.id)).length;
  $("#solvedCount").textContent = solved;
  $("#progressRing").style.setProperty("--progress", `${total ? Math.round(solved * 360 / total) : 0}deg`);
  $("#progressLabel").textContent = solved === total ? "Learning path complete" : solved ? `${total - solved} lessons left in your path` : "Your first query is waiting";
}

function selectChallenge(index) {
  if (index < 0 || index >= state.challenges.length) return;
  state.current = index;
  const challenge = currentChallenge();
  $("#crumbTitle").textContent = challenge.title;
  $("#challengeTitle").textContent = challenge.title;
  $("#challengeDescription").textContent = challenge.description;
  $("#trackBadge").textContent = challenge.track.toUpperCase();
  const difficulty = $("#difficultyBadge");
  difficulty.textContent = challenge.difficulty.toUpperCase();
  difficulty.className = `difficulty-badge ${challenge.difficulty.toLowerCase()}`;
  $("#timeEstimate").textContent = `${challenge.estimatedMinutes} min`;
  $("#conceptLabel").textContent = challenge.concept;
  $("#challengeCopy").innerHTML = `<p>${escapeHtml(challenge.description)}</p><p>Tables available: <strong>${challenge.tables.map(escapeHtml).join(", ")}</strong></p>`;
  $("#hintText").textContent = challenge.hint;
  $("#hintText").classList.add("hidden");
  $("#hintButton").innerHTML = "Show hint <b>⌄</b>";
  $("#hintButton").setAttribute("aria-expanded", "false");
  $("#sqlEditor").value = challenge.starterSql;
  updateLineNumbers();
  clearResults();
  $("#feedbackText").textContent = state.solved.has(challenge.id) ? "You’ve completed this challenge." : "Ready when you are.";
  $("#nextButton").disabled = !state.solved.has(challenge.id) || index === state.challenges.length - 1;
  renderLessons($("#lessonSearch").value);
}

function renderSchema() {
  $("#schemaTables").innerHTML = schema.map(table => `<article class="schema-table-card"><header class="schema-table-head"><strong>${table.name}</strong><small>${table.count} rows</small></header>${table.columns.map(([name,type]) => `<div class="schema-col ${type.includes("PK") ? "primary" : ""}"><span>${name}</span><em>${type.replace(" · PK", "").replace(" · FK", "")} ${type.includes("PK") ? "· primary key" : type.includes("FK") ? "· foreign key" : ""}</em></div>`).join("")}</article>`).join("");
}

function updateLineNumbers() {
  const lines = Math.max(7, $("#sqlEditor").value.split("\n").length);
  $("#lineNumbers").innerHTML = Array.from({ length: lines }, (_, index) => index + 1).join("<br>");
}

function clearResults() {
  state.result = null;
  $("#resultCount").textContent = "Waiting for a query";
  $("#resultMessage").className = "result-message idle";
  $("#resultMessage").innerHTML = `<span class="message-mark">•</span><span>Write a query, then run it to see your results here.</span>`;
  $("#resultsTable").classList.add("hidden");
  $("#resultsTable").innerHTML = "";
  $("#copyButton").disabled = true;
}

function formatValue(value) {
  if (value === null || value === undefined) return `<span class="null-value">NULL</span>`;
  return escapeHtml(value);
}

function showResult(data) {
  state.result = data;
  $("#resultCount").textContent = data.success ? `${data.rowCount}${data.rowCount === 1 ? " row" : " rows"} · ${data.executionMs} ms` : "Query needs attention";
  const message = $("#resultMessage");
  const challenge = currentChallenge();
  if (!data.success) {
    message.className = "result-message error";
    message.innerHTML = `<span>⚠</span><span>${escapeHtml(data.message)}</span>`;
    $("#feedbackText").textContent = "Check the SQL and try again.";
  } else if (data.challengePassed) {
    message.className = "result-message pass";
    message.innerHTML = `<span>✓</span><span>${escapeHtml(data.message)}</span>`;
    if (challenge && !state.solved.has(challenge.id)) {
      state.solved.add(challenge.id);
      localStorage.setItem("querycraft-solved", JSON.stringify(Array.from(state.solved)));
      renderLessons($("#lessonSearch").value);
      toast("Challenge complete — progress saved in this browser.");
    }
    $("#feedbackText").textContent = "Challenge complete. Keep the momentum going.";
    $("#nextButton").disabled = state.current === state.challenges.length - 1;
  } else {
    message.className = "result-message success";
    message.innerHTML = `<span>✓</span><span>${escapeHtml(data.message)}</span>`;
    $("#feedbackText").textContent = "Good start — compare the results with the challenge.";
  }
  if (data.success && data.columns.length) {
    $("#resultsTable").classList.remove("hidden");
    const headers = data.columns.map(column => `<th>${escapeHtml(column)}</th>`).join("");
    const rows = data.rows.map(row => `<tr>${data.columns.map(column => `<td>${formatValue(row[column])}</td>`).join("")}</tr>`).join("");
    const overflow = data.rowCount > data.displayedRows ? `<caption>Showing the first ${data.displayedRows} rows of ${data.rowCount}.</caption>` : "";
    $("#resultsTable").innerHTML = `<table><thead><tr>${headers}</tr></thead><tbody>${rows}</tbody>${overflow}</table>`;
    $("#copyButton").disabled = false;
  }
}

async function runQuery() {
  if (state.loading) return;
  const sql = $("#sqlEditor").value.trim();
  if (!sql) { toast("Write a SELECT query first."); return; }
  state.loading = true;
  const button = $("#runButton"); button.disabled = true; button.innerHTML = `<span>◌</span> Running…`;
  try {
    const response = await fetch("/api/query", { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify({ sql, challengeId: currentChallenge().id }) });
    const payload = await response.json();
    if (!response.ok) throw new Error(payload.message || `Request failed (${response.status})`);
    showResult(payload);
  } catch (error) {
    showResult({ success: false, message: error.message || "Could not reach QueryCraft.", columns: [], rows: [], rowCount: 0, displayedRows: 0, executionMs: 0 });
  } finally {
    state.loading = false; button.disabled = false; button.innerHTML = `<span>▶</span> Run query <kbd>Ctrl ↵</kbd>`;
  }
}

function toast(message) { const el = $("#toast"); el.textContent = message; el.classList.add("show"); setTimeout(() => el.classList.remove("show"), 2400); }

$("#sqlEditor").addEventListener("input", updateLineNumbers);
$("#sqlEditor").addEventListener("keydown", event => {
  if ((event.ctrlKey || event.metaKey) && event.key === "Enter") { event.preventDefault(); runQuery(); }
  if (event.key === "Tab") { event.preventDefault(); const input=event.currentTarget,start=input.selectionStart,end=input.selectionEnd;input.value=input.value.slice(0,start)+"  "+input.value.slice(end);input.selectionStart=input.selectionEnd=start+2;updateLineNumbers(); }
});
$("#runButton").addEventListener("click", runQuery);
$("#resetButton").addEventListener("click", () => selectChallenge(state.current));
$("#hintButton").addEventListener("click", event => {
  const hint = $("#hintText"); const visible = hint.classList.toggle("hidden") === false;
  event.currentTarget.setAttribute("aria-expanded", String(visible)); event.currentTarget.innerHTML = visible ? "Hide hint <b>⌃</b>" : "Show hint <b>⌄</b>";
});
$("#nextButton").addEventListener("click", () => selectChallenge(state.current + 1));
$("#lessonSearch").addEventListener("input", event => renderLessons(event.currentTarget.value));
document.addEventListener("keydown", event => { if (event.key === "/" && !["INPUT","TEXTAREA"].includes(document.activeElement.tagName)) { event.preventDefault(); $("#lessonSearch").focus(); } });
$("#schemaToggle").addEventListener("click", () => $("#schemaDrawer").classList.remove("hidden"));
$("#closeSchema").addEventListener("click", () => $("#schemaDrawer").classList.add("hidden"));
$("#copyButton").addEventListener("click", async () => {
  if (!state.result || !state.result.columns.length) return;
  const result=state.result; const text=[result.columns.join("\t"),...result.rows.map(row=>result.columns.map(col=>row[col]??"").join("\t"))].join("\n");
  try { await navigator.clipboard.writeText(text); toast("Results copied as tab-separated text."); } catch (_) { toast("Clipboard access is unavailable in this browser."); }
});

async function initialize() {
  renderSchema();
  const response = await fetch("/api/challenges");
  if (!response.ok) throw new Error("Could not load the learning path.");
  state.challenges = await response.json();
  renderLessons();
  selectChallenge(0);
}
initialize().catch(error => { $("#challengeDescription").textContent=error.message; toast(error.message); });
