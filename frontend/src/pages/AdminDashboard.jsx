import { useState, useEffect } from "react";
import Navbar from "../components/Navbar";
import * as adminService from "../services/adminService";

export default function AdminDashboard() {

    const [users, setUsers] = useState([]);
    const [error, setError] = useState("");

    const loadUsers = async () => {

        try {

            const data = await adminService.getAllUsers();
            setUsers(data);

        } catch (err) {
            setError("Failed to load users");
        }
    };

    useEffect(() => {
        loadUsers();
    }, []);

    const handleStatus = async (user) => {

        try {

            await adminService.updateUserStatus(
                user.id,
                !user.enabled
            );

            await loadUsers();

        } catch (err) {
            setError("Failed to update account");
        }
    };

    const handleDelete = async (id) => {

        if (!window.confirm(
            "Delete this account and all its todos?"
        )) {
            return;
        }

        try {

            await adminService.deleteUser(id);
            await loadUsers();

        } catch (err) {
            setError("Failed to delete account");
        }
    };

    return (
        <>
            <Navbar />

            <main className="dashboard">

                <h1>Admin Dashboard</h1>

                {error && (
                    <p className="error">{error}</p>
                )}

                <div className="stats">

                    <div className="stat-card">
                        <h3>Total Accounts</h3>
                        <h2>{users.length}</h2>
                    </div>

                    <div className="stat-card">
                        <h3>Active Accounts</h3>
                        <h2>
                            {users.filter(u => u.enabled).length}
                        </h2>
                    </div>

                    <div className="stat-card">
                        <h3>Disabled Accounts</h3>
                        <h2>
                            {users.filter(u => !u.enabled).length}
                        </h2>
                    </div>

                </div>

                <h2>Manage Accounts</h2>

                <div className="table-wrapper">

                    <table>

                        <thead>
                            <tr>
                                <th>Name</th>
                                <th>Email</th>
                                <th>Role</th>
                                <th>Status</th>
                                <th>Actions</th>
                            </tr>
                        </thead>

                        <tbody>

                            {users.map(user => (

                                <tr key={user.id}>

                                    <td>{user.name}</td>
                                    <td>{user.email}</td>
                                    <td>{user.role}</td>

                                    <td>
                                        {user.enabled
                                            ? "Active"
                                            : "Disabled"}
                                    </td>

                                    <td>

                                        {user.role !== "ADMIN" && (
                                            <div className="actions">

                                                <button onClick={() =>
                                                    handleStatus(user)
                                                }>
                                                    {user.enabled
                                                        ? "Disable"
                                                        : "Enable"}
                                                </button>

                                                <button
                                                    className="danger"
                                                    onClick={() =>
                                                        handleDelete(user.id)
                                                    }
                                                >
                                                    Delete
                                                </button>

                                            </div>
                                        )}

                                    </td>

                                </tr>

                            ))}

                        </tbody>

                    </table>

                </div>

            </main>
        </>
    );
}