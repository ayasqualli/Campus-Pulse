"use strict";
const PREVIEW = false;
const store = {
  get: () => {
    try {
      return sessionStorage.getItem("cp.token") || "";
    } catch {
      return "";
    }
  },
  set: (t) => {
    try {
      sessionStorage.setItem("cp.token", t);
    } catch {}
  },
  clear: () => {
    try {
      sessionStorage.removeItem("cp.token");
    } catch {}
  },
};
const $ = (s) => document.querySelector(s),
  app = $("#app"),
  modal = $("#modal");
const esc = (v) =>
  String(v ?? "").replace(
    /[&<>"']/g,
    (c) =>
      ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" })[
        c
      ],
  );
const paths = {
  home: '<path d="m3 10 9-7 9 7v10a1 1 0 0 1-1 1H4a1 1 0 0 1-1-1z"/><path d="M9 21v-7h6v7"/>',
  calendar:
    '<rect x="3" y="5" width="18" height="16" rx="2"/><path d="M16 3v4M8 3v4M3 10h18"/>',
  bookmark: '<path d="M6 4h12v17l-6-4-6 4z"/>',
  ticket:
    '<path d="M3 6h18v4a2 2 0 0 0 0 4v4H3v-4a2 2 0 0 0 0-4zM13 6v2m0 3v2m0 3v2"/>',
  briefcase:
    '<rect x="3" y="7" width="18" height="14" rx="2"/><path d="M8 7V4h8v3M3 12h18m-11 0v3h4v-3"/>',
  megaphone: '<path d="m3 11 15-6v14L3 13zM7 14l2 7h3l-2-8M21 10v4"/>',
  bell: '<path d="M18 8a6 6 0 0 0-12 0c0 7-3 7-3 9h18c0-2-3-2-3-9M10 21h4"/>',
  settings:
    '<circle cx="12" cy="12" r="3"/><path d="m10 2-1 3-3 1-3 1 1 4-1 4 3 1 3 1 1 3h4l1-3 3-1 3-1-1-4 1-4-3-1-3-1-1-3z"/>',
  search: '<circle cx="11" cy="11" r="7"/><path d="m16 16 4 4"/>',
  pin: '<path d="M20 10c0 6-8 11-8 11S4 16 4 10a8 8 0 1 1 16 0z"/><circle cx="12" cy="10" r="2"/>',
  clock: '<circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/>',
  arrow: '<path d="M4 12h15m-6-6 6 6-6 6"/>',
  logout: '<path d="M10 4H4v16h6m3-13 5 5-5 5m-5-5h12"/>',
  menu: '<path d="M4 6h16M4 12h16M4 18h16"/>',
  x: '<path d="m6 6 12 12M18 6 6 18"/>',
  heart:
    '<path d="M20 5a5 5 0 0 0-8 1 5 5 0 0 0-8-1C-1 10 5 16 12 21c7-5 13-11 8-16z"/><path d="M5 12h4l2-4 3 8 2-4h3"/>',
  academic: '<path d="m2 9 10-5 10 5-10 5zM6 11v6c4 3 8 3 12 0v-6m4-2v7"/>',
  workshop:
    '<path d="M8 4h8v5H8zM4 13h7v7H4zm9 0h7v7h-7zM12 9v2m-5 2v-2h10v2"/>',
  sports:
    '<circle cx="12" cy="12" r="9"/><path d="m12 7 5 4-2 5H9l-2-5zM12 3v4m9 5-4-1m-2 5 3 3m-9-3-3 3m-3-7 4-1"/>',
  social:
    '<circle cx="9" cy="8" r="3"/><path d="M3 20v-3a6 6 0 0 1 12 0v3M16 5a3 3 0 0 1 0 6m1 3c3 0 4 2 4 5"/>',
  plus: '<path d="M12 4v16M4 12h16"/>',
  check: '<path d="m5 12 4 4 10-10"/>',
  shield: '<path d="m12 2 9 4v6c0 5-5 9-9 10-4-1-9-5-9-10V6zM8 12l3 3 5-6"/>',
  download: '<path d="M12 3v12m-5-5 5 5 5-5M4 17v4h16v-4"/>',
  refresh: '<path d="M20 8a8 8 0 1 0 0 8M20 3v5h-5"/>',
  chart: '<path d="M4 4v16h17M8 16v-5m5 5V7m5 9V4"/>',
};
const icon = (n) =>
  `<svg class="icon" viewBox="0 0 24 24" aria-hidden="true">${paths[n] || paths.heart}</svg>`;
const categories = ["WORKSHOP", "CAREER", "SPORTS", "ACADEMIC", "SOCIAL"],
  catIcon = {
    WORKSHOP: "workshop",
    CAREER: "briefcase",
    SPORTS: "sports",
    ACADEMIC: "academic",
    SOCIAL: "social",
  };
const pretty = (s) =>
  String(s || "")
    .toLowerCase()
    .replace(/_/g, " ")
    .replace(/\b\w/g, (c) => c.toUpperCase());
const date = (
  v,
  opts = { month: "short", day: "numeric", year: "numeric" },
) => {
  const d = new Date(v);
  return v && !isNaN(d)
    ? d.toLocaleDateString("en-GB", opts)
    : "Date not available";
};
const time = (v) => {
  const d = new Date(v);
  return v && !isNaN(d)
    ? d.toLocaleTimeString("en-GB", { hour: "2-digit", minute: "2-digit" })
    : "";
};
const button = (label, action, extra = "", cls = "btn") =>
  `<button class="${cls}" data-action="${action}" ${extra}>${label}</button>`;
const tag = (s) =>
  `<span class="tag ${esc(String(s || "").toLowerCase())}">${esc(pretty(s))}</span>`;
const empty = (title, description, n = "calendar") =>
  `<div class="empty"><div class="symbol">${icon(n)}</div><h3>${esc(title)}</h3><p>${esc(description)}</p></div>`;
const state = {
  token: store.get(),
  user: null,
  demo: false,
  page: "home",
  category: "ALL",
  query: "",
  job: "",
  industry: "",
  data: {},
  errors: {},
  loading: false,
};
const student = () => state.user?.role === "STUDENT",
  club = () => state.user?.role === "CLUB_LEADER",
  admin = () => state.user?.role === "STUDENT_ACTIVITIES_ADMIN",
  career = () => state.user?.role === "CAREER_STAFF";
const items = (k) => state.data[k] || [];
const ev = (id) =>
  [...items("events"), ...items("allEvents")].find(
    (e) => String(e.id) === String(id),
  );
const hasSaved = (id) =>
  items("bookmarks").some((x) => String(x.eventId) === String(id));
const regFor = (id) =>
  items("registrations").find(
    (x) => String(x.eventId) === String(id) && x.status === "CONFIRMED",
  );
const authError = (e) => e?.message || "Something went wrong.";
async function api(path, options = {}) {
  if (PREVIEW)
    throw Error(
      "This standalone preview uses demo data. Run the Spring Boot application to sign in.",
    );
  const headers = new Headers(options.headers || {});
  if (state.token) headers.set("Authorization", "Bearer " + state.token);
  let body = options.body;
  if (body && !(body instanceof FormData)) {
    headers.set("Content-Type", "application/json");
    body = JSON.stringify(body);
  }
  const r = await fetch(path, { ...options, headers, body });
  if (!r.ok) {
    const text = await r.text();
    let msg;
    try {
      const x = JSON.parse(text);
      msg =
        x.message ||
        x.error ||
        Object.values(x)
          .filter((v) => typeof v === "string")
          .join(" · ");
    } catch {
      msg = text.slice(0, 350);
    }
    throw new Error(
      (r.status === 401 || r.status === 403 ? "Access denied. " : "") +
        (msg || `Request failed (${r.status}).`),
    );
  }
  if (options.blob) return r.blob();
  if (r.status === 204) return null;
  const t = await r.text();
  try {
    return JSON.parse(t);
  } catch {
    return t;
  }
}
let toastTimer;
function toast(msg) {
  const t = $("#toast");
  t.textContent = msg;
  t.classList.add("show");
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => t.classList.remove("show"), 3800);
}
function logo(cls = "logo") {
  return `<img class="${cls}" src="assets/brand.png" alt="Campus Pulse">`;
}
function field(label, name, type = "text", extra = "") {
  return `<div class="field"><label for="f-${name}">${label}</label><input id="f-${name}" name="${name}" type="${type}" ${extra}></div>`;
}
function area(label, name) {
  return `<div class="field"><label for="f-${name}">${label}</label><textarea id="f-${name}" name="${name}" required maxlength="2000"></textarea></div>`;
}
function select(label, name, values) {
  return `<div class="field"><label for="f-${name}">${label}</label><select id="f-${name}" name="${name}">${values.map((x) => `<option value="${esc(x)}">${esc(pretty(x))}</option>`).join("")}</select></div>`;
}
function auth(mode = "login", error = "") {
  const sign = mode === "register";
  app.innerHTML = `<main class="auth"><section class="auth-art">${logo()}<h1>Your campus.<br>More connected.</h1><p>Discover what’s happening, find your people, and make every campus moment count.</p></section><section class="auth-form"><div class="auth-form-inner">${logo("auth-logo")}<div class="eyebrow">Welcome to campus</div><h1>${sign ? "Create your account" : "Welcome back"}</h1><p class="muted">${sign ? "Your next campus adventure starts here." : "Sign in to keep up with your campus community."}</p>${error ? `<div class="error" role="alert">${esc(error)}</div>` : ""}<form data-form="${mode}">${sign ? field("Full name", "fullName", "text", 'required autocomplete="name"') : ""}${field("Email address", "email", "email", 'required autocomplete="email" placeholder="you@university.edu"')}${field("Password", "password", "password", `required autocomplete="${sign ? "new-password" : "current-password"}" ${sign ? 'minlength="8"' : ""} placeholder="Enter your password"`)}<button class="btn" type="submit">${sign ? "Create account" : "Sign in"} ${icon("arrow")}</button></form><div class="auth-footer">${sign ? "Already have an account?" : "New to Campus Pulse?"} ${button(sign ? "Sign in" : "Create an account", "auth", `data-mode="${sign ? "login" : "register"}"`, "text-btn")}</div><div class="auth-divider"></div>${button("Explore interactive demo", "demo", "", "btn secondary")}<p class="footer-note">Demo uses illustrative local data. No account needed.</p></div></section></main>`;
}
const navItems = () => [
  ["home", "Discover", "home"],
  ["events", "Events", "calendar"],
  ...(student()
    ? [
        ["saved", "Saved events", "bookmark"],
        ["tickets", "My tickets", "ticket"],
      ]
    : []),
  ["careers", "Career hub", "briefcase"],
  ["announcements", "Announcements", "megaphone"],
  ...(student()
    ? [
        ["notifications", "Notifications", "bell"],
        ["settings", "Preferences", "settings"],
      ]
    : []),
  ...(club() || admin() || career()
    ? [["manage", "Management", "shield"]]
    : []),
];
function render() {
  if (!state.user) {
    auth();
    return;
  }
  const u = state.user,
    name = u.fullName || u.email,
    initials = name
      .split(/\s+/)
      .slice(0, 2)
      .map((x) => x[0]?.toUpperCase())
      .join("");
  app.innerHTML = `<div class="shell"><div class="overlay" data-action="menu"></div><aside class="sidebar">${logo()}<div class="nav-title">WORKSPACE</div><nav class="nav" aria-label="Main navigation">${navItems()
    .map(
      ([p, l, i]) =>
        `<button data-action="nav" data-page="${p}" class="${state.page === p ? "active" : ""}" ${state.page === p ? 'aria-current="page"' : ""}>${icon(i)} ${l}</button>`,
    )
    .join(
      "",
    )}</nav><div class="side-bottom"><div class="side-note"><strong>Find your campus rhythm.</strong><p>Stay curious. Get involved. Make it yours.</p></div><button class="logout" data-action="logout">${icon("logout")} Sign out</button></div></aside><main class="main"><header class="topbar"><button class="icon-btn mobile-toggle" data-action="menu" aria-label="Open menu">${icon("menu")}</button><form class="search" data-form="search">${icon("search")}<input name="query" aria-label="Search campus events" placeholder="Search campus events..." value="${esc(state.query)}"></form><div class="top-actions">${student() ? `<button class="icon-btn" data-action="nav" data-page="notifications" aria-label="Notifications">${icon("bell")}</button>` : ""}<div class="profile"><div class="avatar">${esc(initials)}</div><div><strong>${esc(name)}</strong><small>${esc(pretty(u.role))}</small></div></div></div></header><div class="content">${state.demo ? `<div class="demo-banner"><span>Interactive demo · Sample content and local actions only</span>${button("Exit demo", "logout", "", "text-btn")}</div>` : ""}${state.loading ? '<div class="loading"><div class="spinner"></div>Loading your campus...</div>' : page()}</div></main></div>`;
}
function head(title, desc) {
  return `<div class="page-title"><div class="eyebrow">Campus Pulse</div><h1>${title}</h1><p>${desc}</p></div>`;
}
function err(key) {
  return state.errors[key]
    ? `<div class="error" role="alert">${esc(state.errors[key])} ${button("Retry", "reload", "", "text-btn")}</div>`
    : "";
}
function poster(e) {
  let p = String(e.posterUrl || "");
  if (/^https?:\/\//i.test(p)) {
    try {
      p = new URL(p).pathname;
    } catch {
      p = "";
    }
  }
  return p.startsWith("/uploads/")
    ? `<img src="${esc(p)}" alt="" loading="lazy" onerror="this.remove()">`
    : "";
}
function cover(e, save = true) {
  return `<div class="cover ${esc(e.eventType)}"><div class="cover-icon">${icon(catIcon[e.eventType] || "calendar")}</div>${poster(e)}${tag(e.eventType)}${save && student() ? `<button class="icon-btn bookmark ${hasSaved(e.id) ? "saved" : ""}" data-action="bookmark" data-id="${esc(e.id)}" aria-label="${hasSaved(e.id) ? "Remove bookmark" : "Save event"}" aria-pressed="${hasSaved(e.id)}">${icon("bookmark")}</button>` : ""}</div>`;
}
function card(e) {
  return `<article class="event-card">${cover(e)}<div class="event-body"><h3>${esc(e.title)}</h3><p class="description">${esc(e.description)}</p><div class="meta">${icon("calendar")} ${esc(date(e.startDateTime, { month: "short", day: "numeric" }))} · ${esc(time(e.startDateTime))}</div><div class="meta">${icon("pin")} ${esc(e.location || "Location TBD")}</div><div class="event-footer"><span class="small muted">${regFor(e.id) ? "Registered" : e.capacity ? esc(e.capacity) + " capacity" : "Campus event"}</span>${button("Details " + icon("arrow"), "event", `data-id="${esc(e.id)}"`, "text-btn")}</div></div></article>`;
}
function grid(es) {
  return es.length
    ? `<div class="event-grid">${es.map(card).join("")}</div>`
    : empty(
        "No events found",
        "Try another filter or check back for upcoming events.",
      );
}
function filtered() {
  return items("events").filter(
    (e) =>
      (state.category === "ALL" || e.eventType === state.category) &&
      (!state.query ||
        [e.title, e.description, e.location]
          .join(" ")
          .toLowerCase()
          .includes(state.query.toLowerCase())),
  );
}
function chips() {
  return `<div class="chips">${["ALL", ...categories].map((c) => `<button class="chip ${state.category === c ? "active" : ""}" data-action="category" data-value="${c}">${c === "ALL" ? "All events" : pretty(c)}</button>`).join("")}</div>`;
}
function stat(n, l, i, cls = "") {
  return `<div class="stat"><div class="symbol ${cls}">${icon(i)}</div><div><strong>${n}</strong><small>${l}</small></div></div>`;
}
function calendar() {
  const d = new Date(),
    y = d.getFullYear(),
    m = d.getMonth(),
    first = (new Date(y, m, 1).getDay() + 6) % 7,
    days = new Date(y, m + 1, 0).getDate(),
    marked = new Set(
      items("events")
        .map((e) => new Date(e.startDateTime))
        .filter((t) => t.getMonth() === m && t.getFullYear() === y)
        .map((t) => t.getDate()),
    );
  return `<div class="panel"><div class="section-head"><h3>Your calendar</h3>${icon("calendar")}</div><strong class="small">${esc(date(d, { month: "long", year: "numeric" }))}</strong><div class="mini-calendar">${["M", "T", "W", "T", "F", "S", "S"].map((x) => `<span>${x}</span>`).join("")}${"<span></span>".repeat(first)}${Array.from({ length: days }, (_, i) => `<span class="${i + 1 === d.getDate() ? "today" : marked.has(i + 1) ? "has-event" : ""}">${i + 1}</span>`).join("")}</div></div>`;
}
function miniAnnouncements() {
  return `<div class="panel"><div class="section-head"><h3>Campus updates</h3>${button("View all", "nav", 'data-page="announcements"', "text-btn")}</div>${err("announcements")}${
    items("announcements")
      .slice(0, 3)
      .map(
        (a) =>
          `<div class="mini-item"><div class="symbol ${a.priority ? "gold" : ""}">${icon("megaphone")}</div><div><strong>${esc(a.title)}</strong><p>${esc(date(a.publishedAt, { month: "short", day: "numeric" }))}${a.priority ? " · Priority" : ""}</p></div></div>`,
      )
      .join("") || '<p class="muted small">No announcements yet.</p>'
  }</div>`;
}
function hero() {
  return `<section class="hero"><div class="hero-copy"><div class="eyebrow">Life beyond the classroom</div><h2>Make campus life<br>your kind of adventure.</h2><p>Explore events, unlock opportunities, and stay connected to everything happening around you.</p>${button("Explore events " + icon("arrow"), "nav", 'data-page="events"')}</div><div class="hero-art" aria-hidden="true"><svg viewBox="0 0 300 235"><circle cx="164" cy="118" r="102" fill="#ffffff12"/><circle cx="164" cy="118" r="76" fill="#ffffff13"/><circle cx="245" cy="42" r="19" fill="#f6c0da" opacity=".35"/><path d="M164 174C73 112 98 52 133 60c15 2 25 10 31 22 9-14 21-22 38-22 42 0 51 61-38 114Z" fill="#f584b4"/><path d="M108 113h35l9-20 12 37 13-48 12 31h32" fill="none" stroke="white" stroke-width="6" stroke-linecap="round" stroke-linejoin="round"/><path d="m164 61 39-20 39 20-39 20z" fill="#55203e"/><path d="M184 71v14c11 6 27 6 38 0V71" fill="#55203e"/><path d="M222 60v23" stroke="#f9cc64" stroke-width="3"/><circle cx="222" cy="85" r="4" fill="#f9cc64"/><path d="m62 74 5 12 12 5-12 5-5 12-5-12-12-5 12-5z" fill="#d3b5f8"/><path d="m255 139 4 9 9 4-9 4-4 9-4-9-9-4 9-4z" fill="#f9cc64"/><circle cx="72" cy="171" r="4" fill="#fff"/></svg></div></section>`;
}
function home() {
  return `<div class="welcome"><div><div class="eyebrow">Your campus dashboard</div><h1>Hello, ${esc((state.user.fullName || state.user.email).split(/\s|@/)[0])}! <span style="color:var(--pink)">✦</span></h1><p>Here’s what’s happening on campus.</p></div><span class="date-label">${esc(date(new Date(), { weekday: "long", month: "long", day: "numeric" }))}</span></div>${hero()}<div class="stats">${stat(items("events").length, "Campus events", "calendar")}${student() ? stat(items("bookmarks").length, "Saved events", "bookmark", "lav") : stat(items("announcements").length, "Announcements", "megaphone", "lav")}${student() ? stat(items("registrations").filter((r) => r.status === "CONFIRMED").length, "My tickets", "ticket", "gold") : stat(items("careers").length, "Career opportunities", "briefcase", "gold")}</div><div class="dashboard-grid"><section><div class="section-head"><h2>Explore events</h2>${button("See all " + icon("arrow"), "nav", 'data-page="events"', "text-btn")}</div>${chips()}${err("events")}${grid(filtered().slice(0, 4))}</section><aside class="rail">${calendar()}${miniAnnouncements()}</aside></div>`;
}
function listCard(title, desc, ico, meta = "", actions = "") {
  return `<article class="list-card"><div class="symbol">${icon(ico)}</div><div class="grow">${meta}<h3>${esc(title)}</h3><p>${esc(desc)}</p>${actions ? `<div class="actions">${actions}</div>` : ""}</div></article>`;
}
function eventsPage() {
  return (
    head(
      "Explore events",
      "Find workshops, sports, social gatherings and more.",
    ) +
    `<div class="filters"><input id="event-query" aria-label="Filter events" placeholder="Search by name, place or topic" value="${esc(state.query)}"></div>${chips()}${err("events")}<div id="event-results">${grid(filtered())}</div>`
  );
}
function saved() {
  return (
    head("Saved events", "Keep the campus moments you want to revisit.") +
    err("bookmarks") +
    (items("bookmarks").length
      ? `<div class="list-stack">${items("bookmarks")
          .map((b) =>
            listCard(
              b.eventTitle,
              date(b.eventDate),
              "bookmark",
              "",
              button(
                "View event",
                "event",
                `data-id="${esc(b.eventId)}"`,
                "btn compact",
              ) +
                button(
                  "Remove",
                  "bookmark",
                  `data-id="${esc(b.eventId)}"`,
                  "btn secondary compact",
                ),
            ),
          )
          .join("")}</div>`
      : empty(
          "Nothing saved yet",
          "Save events using the bookmark icon.",
          "bookmark",
        ))
  );
}
function tickets() {
  return (
    head("My tickets", "Your registrations, QR tickets and calendar exports.") +
    err("registrations") +
    (items("registrations").length
      ? `<div class="list-stack">${items("registrations")
          .map((r) =>
            listCard(
              r.eventTitle,
              "Registered " + date(r.registrationDate),
              "ticket",
              tag(r.status),
              r.status === "CONFIRMED"
                ? button(
                    "Show QR ticket",
                    "ticket",
                    `data-id="${esc(r.registrationId)}"`,
                    "btn compact",
                  ) +
                    (r.eventId
                      ? button(
                          "Calendar file",
                          "ics",
                          `data-id="${esc(r.eventId)}"`,
                          "btn secondary compact",
                        ) +
                        button(
                          "Cancel registration",
                          "cancel",
                          `data-id="${esc(r.eventId)}"`,
                          "btn danger compact",
                        )
                      : "")
                : "",
            ),
          )
          .join("")}</div>`
      : empty(
          "No tickets yet",
          "Register for an event to receive your ticket.",
          "ticket",
        ))
  );
}
function careersPage() {
  const cs = items("careers"),
    sectors = [...new Set(cs.map((x) => x.industrySector).filter(Boolean))],
    jobs = [...new Set(cs.map((x) => x.jobType).filter(Boolean))],
    selectFilter = (id, label, arr, val) =>
      `<select id="${id}" aria-label="${label}"><option value="">${label}</option>${arr.map((x) => `<option ${x === val ? "selected" : ""} value="${esc(x)}">${esc(x)}</option>`).join("")}</select>`;
  const fs = cs.filter(
    (x) =>
      (!state.industry || x.industrySector === state.industry) &&
      (!state.job || x.jobType === state.job),
  );
  return (
    head(
      "Career hub",
      "Discover opportunities shared by your campus career team.",
    ) +
    `<div class="filters">${selectFilter("industry", "All industries", sectors, state.industry)}${selectFilter("job", "All job types", jobs, state.job)}</div>${err("careers")}${fs.length ? `<div class="list-stack">${fs.map((c) => listCard(c.title, c.description + "\nApplicable majors: " + (c.applicableMajors || "Not specified"), "briefcase", tag(c.jobType) + " " + tag(c.industrySector))).join("")}</div>` : empty("No opportunities found", "Try a different filter or check back later.", "briefcase")}`
  );
}
function announcements() {
  return (
    head("Announcements", "Stay up to date with official campus news.") +
    err("announcements") +
    (items("announcements").length
      ? `<div class="list-stack">${items("announcements")
          .map((a) =>
            listCard(
              a.title,
              a.body,
              "megaphone",
              (a.priority ? tag("Priority") + " " : "") +
                `<span class="small muted">${esc(date(a.publishedAt))}</span>`,
            ),
          )
          .join("")}</div>`
      : empty(
          "You’re all caught up",
          "New campus announcements will appear here.",
          "megaphone",
        ))
  );
}
function notifications() {
  return (
    head("Notifications", "Important updates from your campus.") +
    err("notifications") +
    (items("notifications").length
      ? `<div class="list-stack">${items("notifications")
          .map((n) =>
            listCard(
              n.message,
              date(n.sentAt),
              "bell",
              n.priority ? tag("Priority") : "",
            ),
          )
          .join("")}</div>`
      : empty("No notifications", "You’re all caught up.", "bell"))
  );
}
function settings() {
  return (
    head("Preferences", "Customize how you hear about campus life.") +
    `<div class="panel" style="margin-bottom:18px"><h2>Calendar integration</h2><p class="muted" style="margin:8px 0 15px">Connect Google Calendar using the campus authorization service.</p>${button("Connect Google Calendar", "google")} ${button("Refresh connection", "google-refresh", "", "btn secondary")}</div><div class="panel"><div class="section-head"><h2>Notification preferences</h2>${button(icon("plus") + " Add", "preference")}</div>${err("preferences")}${
      items("preferences").length
        ? items("preferences")
            .map(
              (p) =>
                `<div class="mini-item"><div class="symbol">${icon("bell")}</div><div style="flex:1"><strong>${esc(p.interestTag)} · ${esc(p.channel)}</strong><p>${p.enabled ? "Enabled" : "Disabled"}</p><div class="actions">${button(p.enabled ? "Disable" : "Enable", "toggle-pref", `data-id="${esc(p.id)}"`, "btn secondary compact")}${button("Delete", "delete-pref", `data-id="${esc(p.id)}"`, "btn danger compact")}</div></div></div>`,
            )
            .join("")
        : '<p class="muted">No preferences configured.</p>'
    }</div>`
  );
}
function manage() {
  const es = items("allEvents").filter(
    (e) => !club() || e.host?.id === state.user.id,
  );
  return (
    head("Management", "Tools for your campus role.") +
    `<div class="actions" style="margin-bottom:20px">${club() ? button(icon("plus") + " Create event", "create-event") : ""}${admin() ? button(icon("plus") + " Publish announcement", "create-announcement") : ""}${career() ? button(icon("plus") + " Publish opportunity", "create-career") : ""}${club() || admin() ? button("Check in attendee", "checkin", "", "btn secondary") : ""}</div>${club() || admin() ? err("allEvents") + (es.length ? `<div class="list-stack">${es.map((e) => listCard(e.title, `${date(e.startDateTime)} · ${e.location || ""}${e.adminFeedback ? "\nFeedback: " + e.adminFeedback : ""}`, "calendar", tag(e.status), (admin() && e.status === "PENDING" ? button("Approve", "approve", `data-id="${esc(e.id)}"`, "btn compact") : "") + (admin() && e.status === "PENDING" ? button("Reject", "reject", `data-id="${esc(e.id)}"`, "btn danger compact") : "") + (admin() && e.status === "PENDING" ? button("Request edits", "request-edits", `data-id="${esc(e.id)}"`, "btn secondary compact") : "") + button("Upload poster", "poster", `data-id="${esc(e.id)}"`, "btn secondary compact") + button("Attendance", "attendance", `data-id="${esc(e.id)}"`, "btn secondary compact"))).join("")}</div>` : empty("No events to manage", "Events you can manage will appear here.")) : empty("Career staff workspace", "Publish a career opportunity using the action above.", "briefcase")}`
  );
}
function page() {
  return (
    {
      home,
      events: eventsPage,
      saved,
      tickets,
      careers: careersPage,
      announcements,
      notifications,
      settings,
      manage,
    }[state.page] || home
  )();
}
async function load() {
  state.loading = true;
  render();
  const endpoints = {
    events: "/api/events/approved",
    announcements: "/api/announcements",
    careers: "/api/career-opportunities",
    ...(student()
      ? {
          bookmarks: "/api/bookmarks",
          registrations: "/api/registrations/my",
          notifications: "/api/notifications/my",
          preferences: "/api/notification-preferences/my",
        }
      : {}),
    ...(club() || admin() ? { allEvents: "/api/events" } : {}),
  };
  state.errors = {};
  await Promise.all(
    Object.entries(endpoints).map(async ([k, url]) => {
      try {
        state.data[k] = await api(url);
      } catch (e) {
        state.errors[k] = authError(e);
      }
    }),
  );
  state.loading = false;
  render();
}
function showModal(title, content) {
  modal.innerHTML = `<div class="modal-body"><div class="modal-head"><h2>${esc(title)}</h2><button class="icon-btn" data-action="close" aria-label="Close dialog">${icon("x")}</button></div>${content}</div>`;
  if (!modal.open) modal.showModal();
}
function eventModal(id) {
  const e = ev(id);
  if (!e) {
    toast("Event details are not available.");
    return;
  }
  showModal(
    e.title,
    `${cover(e, false)}<p>${esc(e.description)}</p><div class="meta">${icon("calendar")} ${esc(date(e.startDateTime))} · ${esc(time(e.startDateTime))}</div><div class="meta">${icon("clock")} Ends ${esc(date(e.endDateTime))} · ${esc(time(e.endDateTime))}</div><div class="meta">${icon("pin")} ${esc(e.location)}</div><div class="meta">${icon("social")} ${esc(e.capacity)} capacity · ${esc(e.host?.fullName || "Campus host")}</div>${student() ? `<div class="actions">${regFor(id) ? button("Cancel registration", "cancel", `data-id="${esc(id)}"`, "btn danger") : button("Register for event", "register-event", `data-id="${esc(id)}"`)}${button(hasSaved(id) ? "Remove bookmark" : "Save event", "bookmark", `data-id="${esc(id)}"`, "btn secondary")}</div>` : ""}`,
  );
}
function formModal(title, kind, fields, id = "") {
  showModal(
    title,
    `<form data-form="${kind}" data-id="${esc(id)}">${fields}<button class="btn" type="submit">${icon("check")} Submit</button></form>`,
  );
}
function demo() {
  const d = (n, h) => {
    let t = new Date();
    t.setDate(t.getDate() + n);
    t.setHours(h, 0, 0, 0);
    return new Date(t.getTime() - t.getTimezoneOffset() * 60000)
      .toISOString()
      .slice(0, 19);
  };
  state.demo = true;
  state.token = "";
  state.user = {
    id: "demo",
    fullName: "Alex Morgan",
    email: "alex@example.edu",
    role: "STUDENT",
  };
  state.data = {
    events: [
      [
        "e1",
        "Design thinking workshop",
        "Hands-on creative problem solving with the innovation club.",
        "Innovation Lab",
        "WORKSHOP",
        2,
        14,
        60,
      ],
      [
        "e2",
        "Campus career connections",
        "Meet recruiters and explore your next career step.",
        "Main Auditorium",
        "CAREER",
        4,
        10,
        120,
      ],
      [
        "e3",
        "Interclub volleyball tournament",
        "Bring your team and cheer on your campus friends.",
        "Sports Center",
        "SPORTS",
        6,
        16,
        80,
      ],
      [
        "e4",
        "Coffee & community",
        "Meet new people over coffee and relaxed conversations.",
        "Student Commons",
        "SOCIAL",
        8,
        15,
        35,
      ],
      [
        "e5",
        "Research showcase",
        "Discover student research and innovative ideas.",
        "Library Hall",
        "ACADEMIC",
        12,
        11,
        100,
      ],
    ].map(([id, title, description, location, eventType, n, h, capacity]) => ({
      id,
      title,
      description,
      location,
      eventType,
      capacity,
      startDateTime: d(n, h),
      endDateTime: d(n, h + 2),
      status: "APPROVED",
      host: { fullName: "Campus community" },
    })),
    announcements: [
      {
        id: "a1",
        title: "Student club applications open",
        body: "Explore the student clubs and submit your application this week.",
        publishedAt: d(0, 9),
        priority: true,
      },
      {
        id: "a2",
        title: "Library study spaces",
        body: "Additional study spaces are available during the exam period.",
        publishedAt: d(-1, 9),
        priority: false,
      },
    ],
    careers: [
      {
        id: "c1",
        title: "Software engineering internship",
        description:
          "Explore software engineering through a hands-on team project.",
        industrySector: "Technology",
        jobType: "Internship",
        applicableMajors: "Computer Science, Engineering",
      },
      {
        id: "c2",
        title: "Graduate business analyst",
        description: "Build analytical skills in a collaborative environment.",
        industrySector: "Consulting",
        jobType: "Full-time",
        applicableMajors: "Business, Data Science",
      },
    ],
    bookmarks: [
      {
        id: "b1",
        eventId: "e2",
        eventTitle: "Campus career connections",
        eventDate: d(4, 10),
      },
    ],
    registrations: [],
    notifications: [
      {
        id: "n1",
        message: "Welcome to Campus Pulse! Explore upcoming events.",
        sentAt: d(0, 9),
        priority: false,
      },
    ],
    preferences: [],
  };
  state.errors = {};
  state.page = "home";
  state.category = "ALL";
  state.query = "";
  render();
}
function logout() {
  store.clear();
  Object.assign(state, {
    token: "",
    user: null,
    demo: false,
    page: "home",
    category: "ALL",
    query: "",
    job: "",
    industry: "",
    data: {},
    errors: {},
    loading: false,
  });
  modal.close();
  auth();
}
async function mutate(path, method, body, message) {
  await api(path, { method, body });
  modal.close();
  toast(message);
  await load();
}
function download(blob, name) {
  const url = URL.createObjectURL(blob);
  const a = document.createElement("a");
  a.href = url;
  a.download = name;
  a.click();
  setTimeout(() => URL.revokeObjectURL(url), 1000);
}
async function action(a, b) {
  const id = b.dataset.id;
  switch (a) {
    case "auth":
      auth(b.dataset.mode);
      break;
    case "demo":
      demo();
      break;
    case "logout":
      logout();
      break;
    case "menu":
      $(".shell")?.classList.toggle("menu-open");
      break;
    case "nav":
      state.page = b.dataset.page;
      state.category = "ALL";
      state.query = "";
      render();
      window.scrollTo(0, 0);
      break;
    case "reload":
      await load();
      break;
    case "category":
      state.category = b.dataset.value;
      render();
      break;
    case "close":
      modal.close();
      break;
    case "event":
      eventModal(id);
      break;
    case "bookmark": {
      const saved = hasSaved(id);
      if (state.demo) {
        const e = ev(id);
        state.data.bookmarks = saved
          ? items("bookmarks").filter((x) => x.eventId !== id)
          : [
              ...items("bookmarks"),
              {
                id: "b" + Date.now(),
                eventId: id,
                eventTitle: e.title,
                eventDate: e.startDateTime,
              },
            ];
        modal.close();
        render();
        toast(saved ? "Bookmark removed" : "Event saved");
      } else
        await mutate(
          "/api/bookmarks/" + encodeURIComponent(id),
          saved ? "DELETE" : "POST",
          null,
          saved ? "Bookmark removed" : "Event saved",
        );
      break;
    }
    case "register-event": {
      if (state.demo) {
        const e = ev(id);
        state.data.registrations.push({
          registrationId: "r" + Date.now(),
          eventId: id,
          eventTitle: e.title,
          registrationDate: new Date().toISOString(),
          status: "CONFIRMED",
          ticketCode: "DEMO-" + id,
        });
        modal.close();
        render();
        toast("Demo registration confirmed");
      } else
        await mutate(
          "/api/registrations/" + encodeURIComponent(id),
          "POST",
          null,
          "Registration confirmed",
        );
      break;
    }
    case "cancel":
      showModal(
        "Cancel registration?",
        `<p>This will cancel your ticket for this event.</p><div class="actions">${button("Confirm cancellation", "confirm-cancel", `data-id="${esc(id)}"`, "btn danger")}${button("Keep ticket", "close", "", "btn secondary")}</div>`,
      );
      break;
    case "confirm-cancel":
      if (state.demo) {
        state.data.registrations = items("registrations").map((r) =>
          r.eventId === id ? { ...r, status: "CANCELLED" } : r,
        );
        modal.close();
        render();
        toast("Demo registration cancelled");
      } else
        await mutate(
          "/api/registrations/" + encodeURIComponent(id),
          "DELETE",
          null,
          "Registration cancelled",
        );
      break;
    case "ticket": {
      const r = items("registrations").find((x) => x.registrationId === id);
      showModal(
        "Your event ticket",
        `<h3>${esc(r?.eventTitle)}</h3><p class="muted">${state.demo ? "Demo ticket, not valid for entry." : "Present this ticket at the event entrance."}</p><div class="code-display">${esc(r?.ticketCode)}</div>${state.demo ? "" : '<p id="qr-status" class="muted">Loading QR code...</p><img id="qr-image" class="qr" alt="Ticket QR code" hidden>'}`,
      );
      if (!state.demo) {
        const blob = await api(
          "/api/tickets/" + encodeURIComponent(id) + "/qr",
          { blob: true },
        );
        const url = URL.createObjectURL(blob),
          img = $("#qr-image");
        if (img) {
          img.onload = () => URL.revokeObjectURL(url);
          img.src = url;
          img.hidden = false;
          $("#qr-status").remove();
        } else URL.revokeObjectURL(url);
      }
      break;
    }
    case "ics":
      if (state.demo) {
        const e = ev(id),
          fmt = (v) =>
            new Date(v)
              .toISOString()
              .replace(/[-:]/g, "")
              .replace(/\.\d+Z$/, "Z");
        download(
          new Blob(
            [
              `BEGIN:VCALENDAR\r\nVERSION:2.0\r\nPRODID:-//Campus Pulse//Demo//EN\r\nBEGIN:VEVENT\r\nUID:${e.id}@demo\r\nDTSTAMP:${fmt(new Date())}\r\nDTSTART:${fmt(e.startDateTime)}\r\nDTEND:${fmt(e.endDateTime)}\r\nSUMMARY:${e.title}\r\nEND:VEVENT\r\nEND:VCALENDAR\r\n`,
            ],
            { type: "text/calendar" },
          ),
          "campus-event.ics",
        );
      } else
        download(
          await api(
            "/api/registrations/" + encodeURIComponent(id) + "/calendar",
            { blob: true },
          ),
          "campus-event.ics",
        );
      break;
    case "google":
      if (state.demo) {
        toast("Google Calendar requires a real account.");
        break;
      }
      {
        const r = await api("/api/calendar/google/connect");
        const u = new URL(r.authorizationUrl);
        if (u.protocol !== "https:" || u.hostname !== "accounts.google.com")
          throw Error("Unexpected authorization destination.");
        location.href = u.href;
        break;
      }
    case "google-refresh":
      if (state.demo) toast("Calendar connection is unavailable in demo.");
      else toast(await api("/api/calendar/google/refresh"));
      break;
    case "preference":
      formModal(
        "Add notification preference",
        "preference",
        select("Channel", "channel", ["EMAIL", "PUSH"]) +
          field(
            "Interest tag",
            "interestTag",
            "text",
            'required placeholder="e.g. WORKSHOP"',
          ) +
          '<label class="check"><input type="checkbox" name="enabled" checked> Enabled</label>',
      );
      break;
    case "toggle-pref": {
      const p = items("preferences").find((x) => x.id === id);
      if (state.demo) {
        p.enabled = !p.enabled;
        render();
      } else
        await mutate(
          "/api/notification-preferences/" + encodeURIComponent(id),
          "PUT",
          {
            channel: p.channel,
            interestTag: p.interestTag,
            enabled: !p.enabled,
          },
          "Preference updated",
        );
      break;
    }
    case "delete-pref":
      if (state.demo) {
        state.data.preferences = items("preferences").filter(
          (x) => x.id !== id,
        );
        render();
      } else
        await mutate(
          "/api/notification-preferences/" + encodeURIComponent(id),
          "DELETE",
          null,
          "Preference deleted",
        );
      break;
    case "create-event":
      formModal(
        "Create an event",
        "create-event",
        field("Event title", "title", "text", "required") +
          area("Description", "description") +
          field("Location", "location", "text", "required") +
          `<div class="form-grid">${field("Starts", "startDateTime", "datetime-local", "required")}${field("Ends", "endDateTime", "datetime-local", "required")}${field("Capacity", "capacity", "number", 'required min="1"')}${select("Category", "eventType", categories)}</div>`,
      );
      break;
    case "create-announcement":
      formModal(
        "Publish announcement",
        "create-announcement",
        field("Title", "title", "text", "required") +
          area("Announcement", "body") +
          '<label class="check"><input type="checkbox" name="priority"> Priority announcement</label>',
      );
      break;
    case "create-career":
      formModal(
        "Publish career opportunity",
        "create-career",
        field("Title", "title", "text", "required") +
          area("Description", "description") +
          field("Industry sector", "industrySector", "text", "required") +
          field("Job type", "jobType", "text", "required") +
          field("Applicable majors", "applicableMajors", "text", "required"),
      );
      break;
    case "checkin":
      formModal(
        "Check in attendee",
        "checkin",
        field("Ticket code", "ticketCode", "text", "required"),
      );
      break;
    case "approve":
    case "reject":
      showModal(
        pretty(a) + " event?",
        `<p>Confirm this event review action.</p><div class="actions">${button("Confirm", "review", `data-id="${esc(id)}" data-review="${a}"`)}${button("Cancel", "close", "", "btn secondary")}</div>`,
      );
      break;
    case "review":
      await mutate(
        "/api/events/" + encodeURIComponent(id) + "/" + b.dataset.review,
        "PUT",
        null,
        "Event review updated",
      );
      break;
    case "request-edits":
      formModal(
        "Request edits",
        "request-edits",
        area("Feedback", "feedback"),
        id,
      );
      break;
    case "poster":
      formModal(
        "Upload event poster",
        "poster",
        field("Poster image", "file", "file", 'required accept="image/*"'),
        id,
      );
      break;
    case "attendance": {
      const r = await api(
        "/api/registrations/" +
          encodeURIComponent(id) +
          "/attendance-statistics",
      );
      showModal(
        "Attendance statistics",
        `<div class="list-stack">${stat(r.totalRegistrations, "Registrations", "ticket")}${stat(r.attended, "Attended", "check", "lav")}${stat(r.notAttended, "Not attended", "social", "gold")}</div><p style="margin-top:15px">Attendance rate: <strong>${esc(Number(r.attendanceRate).toFixed(1))}%</strong></p>`,
      );
      break;
    }
  }
}
async function login(email, password) {
  state.token = await api("/api/users/login", {
    method: "POST",
    body: { email, password },
  });
  if (typeof state.token !== "string" || state.token.split(".").length !== 3)
    throw Error("Unexpected login response.");
  try {
    state.user = await api("/api/users/me");
    store.set(state.token);
    await load();
  } catch (e) {
    state.token = "";
    state.user = null;
    store.clear();
    throw e;
  }
}
async function submit(f) {
  const kind = f.dataset.form,
    data = Object.fromEntries(new FormData(f)),
    id = f.dataset.id;
  switch (kind) {
    case "login":
      await login(data.email, data.password);
      break;
    case "register":
      await api("/api/users/register", { method: "POST", body: data });
      await login(data.email, data.password);
      break;
    case "search":
      state.query = data.query.trim();
      state.page = "events";
      state.category = "ALL";
      render();
      break;
    case "preference":
      data.enabled = f.elements.enabled.checked;
      if (state.demo) {
        state.data.preferences.push({ ...data, id: "p" + Date.now() });
        modal.close();
        render();
        toast("Demo preference saved");
      } else
        await mutate(
          "/api/notification-preferences",
          "POST",
          data,
          "Preference saved",
        );
      break;
    case "create-event":
      data.capacity = Number(data.capacity);
      if (data.endDateTime <= data.startDateTime)
        throw Error("End date must be after start date.");
      await mutate("/api/events", "POST", data, "Event submitted for review");
      break;
    case "create-announcement":
      data.priority = f.elements.priority.checked;
      await mutate(
        "/api/announcements",
        "POST",
        data,
        "Announcement published",
      );
      break;
    case "create-career":
      await mutate(
        "/api/career-opportunities",
        "POST",
        data,
        "Opportunity published",
      );
      break;
    case "checkin":
      await mutate(
        "/api/registrations/check-in",
        "POST",
        data,
        "Attendee checked in",
      );
      break;
    case "request-edits":
      await mutate(
        "/api/events/" + encodeURIComponent(id) + "/request-edits",
        "PUT",
        data,
        "Feedback sent",
      );
      break;
    case "poster":
      await mutate(
        "/api/events/" + encodeURIComponent(id) + "/poster",
        "POST",
        new FormData(f),
        "Poster uploaded",
      );
      break;
  }
}
document.addEventListener("click", async (e) => {
  const b = e.target.closest("[data-action]");
  if (!b) return;
  const a = b.dataset.action;
  if (b.disabled) return;
  if (b.tagName === "BUTTON") b.disabled = true;
  try {
    await action(a, b);
  } catch (e) {
    toast(authError(e));
  } finally {
    b.disabled = false;
  }
});
document.addEventListener("submit", async (e) => {
  const f = e.target.closest("[data-form]");
  if (!f) return;
  e.preventDefault();
  const b = f.querySelector('button[type="submit"],button');
  if (b) b.disabled = true;
  try {
    await submit(f);
  } catch (e) {
    if (["login", "register"].includes(f.dataset.form))
      auth(f.dataset.form, authError(e));
    else toast(authError(e));
  } finally {
    if (b) b.disabled = false;
  }
});
document.addEventListener("input", (e) => {
  if (e.target.id === "event-query") {
    state.query = e.target.value;
    $("#event-results").innerHTML = grid(filtered());
  }
});
document.addEventListener("change", (e) => {
  if (["industry", "job"].includes(e.target.id)) {
    state[e.target.id] = e.target.value;
    render();
  }
});
modal.addEventListener("click", (e) => {
  if (e.target === modal) modal.close();
});
(async () => {
  if (PREVIEW) {
    demo();
    return;
  }
  if (state.token) {
    try {
      state.user = await api("/api/users/me");
      await load();
      return;
    } catch {
      store.clear();
      state.token = "";
    }
  }
  auth();
})();
