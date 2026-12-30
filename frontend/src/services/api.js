import axios from "axios";

const sessionKey = "securetodo.session";

export function readSession() {
    try {
        const session = JSON.parse(sessionStorage.getItem(sessionKey));
        if (session?.token && ["USER", "ADMIN"].includes(session.role)) {
            return session;
        }
    } catch {
        // A damaged session should still allow the login page to load.
    }
    return null;
}

export function saveSession(session) {
    if (session) sessionStorage.setItem(sessionKey, JSON.stringify(session));
    else sessionStorage.removeItem(sessionKey);
}

const api = axios.create({
    baseURL: import.meta.env.VITE_API_URL || "http://localhost:8081/api"
});

api.interceptors.request.use(config => {
    if (!config.url.startsWith("/auth/")) {
        const token = readSession()?.token;
        if (token) config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
});

api.interceptors.response.use(
    response => response.data,
    error => {
        const token = readSession()?.token;
        if (error.response?.status === 401 && token &&
            error.config?.headers?.Authorization === `Bearer ${token}`) {
            saveSession(null);
            window.location.replace("/login");
        }
        return Promise.reject(error);
    }
);

export default api;
