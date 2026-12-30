import api from "./api";

export const login = credentials => api.post("/auth/login", credentials);
export const register = form => api.post("/auth/register", form);
