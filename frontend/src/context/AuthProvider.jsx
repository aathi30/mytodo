import { useState } from "react";
import { AuthContext } from "./AuthContext";
import { login as signIn } from "../services/authService";
import { readSession, saveSession } from "../services/api";

export function AuthProvider({ children }) {
    const [user, setUser] = useState(readSession);

    async function login(credentials) {
        const session = await signIn(credentials);
        saveSession(session);
        setUser(session);
        return session;
    }

    function logout() {
        saveSession(null);
        setUser(null);
    }

    return (
        <AuthContext.Provider value={{ user, login, logout }}>
            {children}
        </AuthContext.Provider>
    );
}
