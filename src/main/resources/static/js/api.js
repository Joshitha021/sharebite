/* ShareBite - shared API client + helpers, loaded on every page */

const API_BASE = '/api';

const Auth = {
    getToken() { return localStorage.getItem('sb_token'); },
    getUser() {
        const raw = localStorage.getItem('sb_user');
        return raw ? JSON.parse(raw) : null;
    },
    setSession(authResponse) {
        localStorage.setItem('sb_token', authResponse.token);
        localStorage.setItem('sb_user', JSON.stringify({
            userId: authResponse.userId,
            fullName: authResponse.fullName,
            email: authResponse.email,
            roles: authResponse.roles
        }));
    },
    clearSession() {
        localStorage.removeItem('sb_token');
        localStorage.removeItem('sb_user');
    },
    isLoggedIn() { return !!this.getToken(); },
    isAdmin() {
        const u = this.getUser();
        return u && u.roles && u.roles.includes('ADMIN');
    },
    requireLogin() {
        if (!this.isLoggedIn()) {
            window.location.href = '/login.html';
        }
    },
    logout() {
        this.clearSession();
        window.location.href = '/index.html';
    }
};

async function api(path, options = {}) {
    const headers = options.headers || {};
    if (!(options.body instanceof FormData)) {
        headers['Content-Type'] = 'application/json';
    }
    const token = Auth.getToken();
    if (token) headers['Authorization'] = 'Bearer ' + token;

    const res = await fetch(API_BASE + path, { ...options, headers });

    if (res.status === 204) return null;

    let data = null;
    try { data = await res.json(); } catch (e) { /* no body */ }

    if (!res.ok) {
        const message = (data && (data.message || data.error)) || `Request failed (${res.status})`;
        const err = new Error(message);
        err.status = res.status;
        err.body = data;
        throw err;
    }
    return data;
}

/* ---------- Small UI helpers reused across pages ---------- */

function showToast(message, variant = 'success') {
    let container = document.getElementById('sb-toast-container');
    if (!container) {
        container = document.createElement('div');
        container.id = 'sb-toast-container';
        container.style.cssText = 'position:fixed;top:16px;right:16px;z-index:2000;display:flex;flex-direction:column;gap:8px;';
        document.body.appendChild(container);
    }
    const toast = document.createElement('div');
    const bg = variant === 'error' ? '#b3452f' : (variant === 'info' ? '#1b4332' : '#3f7d58');
    toast.style.cssText = `background:${bg};color:#faf6ee;padding:12px 18px;border-radius:8px;font-family:'Inter',sans-serif;font-size:0.9rem;box-shadow:0 4px 16px rgba(0,0,0,0.18);max-width:320px;`;
    toast.textContent = message;
    container.appendChild(toast);
    setTimeout(() => toast.remove(), 4000);
}

function timeRemainingLabel(expiryIso) {
    const diffMs = new Date(expiryIso).getTime() - Date.now();
    if (diffMs <= 0) return 'Expired';
    const mins = Math.floor(diffMs / 60000);
    if (mins < 60) return `${mins}m left`;
    const hrs = Math.floor(mins / 60);
    const remMins = mins % 60;
    return `${hrs}h ${remMins}m left`;
}

/** Renders the signature expiry countdown ring into a container element. */
function renderExpiryRing(container, expiryIso, createdIso) {
    const radius = 24;
    const circumference = 2 * Math.PI * radius;
    const totalMs = new Date(expiryIso).getTime() - new Date(createdIso || Date.now() - 3600000).getTime();
    const remainingMs = new Date(expiryIso).getTime() - Date.now();
    const fraction = Math.max(0, Math.min(1, remainingMs / (totalMs || 1)));
    const offset = circumference * (1 - fraction);
    const urgent = remainingMs < 30 * 60000;

    container.innerHTML = `
        <div class="expiry-ring ${urgent ? 'urgent' : ''}">
            <svg width="56" height="56">
                <circle class="track" cx="28" cy="28" r="${radius}"></circle>
                <circle class="progress" cx="28" cy="28" r="${radius}"
                    stroke-dasharray="${circumference}" stroke-dashoffset="${offset}"></circle>
            </svg>
            <div class="label">${remainingMs <= 0 ? '0m' : Math.max(1, Math.round(remainingMs / 60000)) + 'm'}</div>
        </div>`;
}

function foodTypeStamp(foodType) {
    const map = { VEG: ['veg', 'Veg'], NON_VEG: ['non-veg', 'Non-Veg'], VEGAN: ['vegan', 'Vegan'] };
    const [cls, label] = map[foodType] || ['veg', foodType];
    return `<span class="sb-stamp ${cls}">${label}</span>`;
}

function initNavbar() {
    const navRight = document.getElementById('sb-nav-right');
    if (!navRight) return;
    const user = Auth.getUser();
    if (user) {
        navRight.innerHTML = `
            <a class="nav-link" href="/dashboard.html">Dashboard</a>
            <a class="nav-link" href="/notifications.html">Notifications</a>
            ${Auth.isAdmin() ? '<a class="nav-link" href="/admin.html">Admin</a>' : ''}
            <span class="nav-link">Hi, ${user.fullName.split(' ')[0]}</span>
            <button class="btn btn-nav-cta ms-2" onclick="Auth.logout()">Log out</button>`;
    } else {
        navRight.innerHTML = `
            <a class="nav-link" href="/login.html">Log in</a>
            <button class="btn btn-nav-cta ms-2" onclick="window.location.href='/register.html'">Join free</button>`;
    }
}

document.addEventListener('DOMContentLoaded', initNavbar);
