import { useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

export default function Navbar() {

    const { user, logout } = useAuth();
    const navigate = useNavigate();

    const handleLogout = () => {

        logout();
        navigate("/login");
    };

    return (
        <nav className="navbar">

            <h2>SecureTodo</h2>

            {user && (
                <div className="nav-actions">

                    <span>
                        {user.name} ({user.role})
                    </span>

                    <button onClick={handleLogout}>
                        Logout
                    </button>

                </div>
            )}

        </nav>
    );
}