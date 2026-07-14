// Relative path — frontend is now served by the same Spring Boot app, same origin, same port.
const API_BASE = "/api";

function getToken() {
    return localStorage.getItem("token");
}

function getSession() {
    const raw = localStorage.getItem("session");
    return raw ? JSON.parse(raw) : null;
}

function setSession(data) {
    localStorage.setItem("token", data.token);
    localStorage.setItem("session", JSON.stringify(data));
}

function clearSession() {
    localStorage.removeItem("token");
    localStorage.removeItem("session");
}

function requireAuth() {
    if (!getToken()) {
        window.location.href = "index.html";
    }
}

async function apiRequest(path, method = "GET", body = null) {
    const headers = { "Content-Type": "application/json" };
    const token = getToken();
    if (token) headers["Authorization"] = "Bearer " + token;

    const res = await fetch(API_BASE + path, {
        method,
        headers,
        body: body ? JSON.stringify(body) : null
    });

    const data = await res.json().catch(() => ({}));
    if (!res.ok) {
        throw new Error(data.error || "Something went wrong. Please try again.");
    }
    return data;
}

function logout() {
    clearSession();
    window.location.href = "index.html";
}

function renderTopbar(activePage) {
    const session = getSession();
    if (!session) return "";

    const isDoctor = session.role === "DOCTOR";
    const dashboardHref = isDoctor ? "doctor-dashboard.html" : "dashboard.html";

    return `
    <div class="topbar">
        <div class="brand">Med<span>Connect</span></div>
        <nav>
            <a href="${dashboardHref}">Dashboard</a>
            ${!isDoctor ? '<a href="doctors.html">Find a Doctor</a>' : ''}
            <span class="user-chip">${session.name} · ${session.role}</span>
            <a href="#" onclick="logout(); return false;">Log out</a>
        </nav>
    </div>`;
}
