import { useState, useEffect } from "react";
import Navbar from "../components/Navbar";
import * as todoService from "../services/todoService";

const emptyForm = {
    title: "",
    description: "",
    completed: false
};

export default function UserDashboard() {

    const [todos, setTodos] = useState([]);
    const [form, setForm] = useState(emptyForm);
    const [editingId, setEditingId] = useState(null);
    const [error, setError] = useState("");

    const loadTodos = async () => {

        try {
            const data = await todoService.getTodos();
            setTodos(data);
        } catch (err) {
            setError("Failed to load todos");
        }
    };

    useEffect(() => {
        loadTodos();
    }, []);

    const handleSubmit = async (e) => {

        e.preventDefault();
        setError("");

        try {

            if (editingId) {

                await todoService.updateTodo(
                    editingId, form
                );

            } else {

                await todoService.createTodo(form);
            }

            setForm(emptyForm);
            setEditingId(null);

            await loadTodos();

        } catch (err) {
            setError("Failed to save todo");
        }
    };

    const handleEdit = (todo) => {

        setEditingId(todo.id);

        setForm({
            title: todo.title,
            description: todo.description || "",
            completed: todo.completed
        });
    };

    const handleDelete = async (id) => {

        if (!window.confirm("Delete this todo?")) {
            return;
        }

        try {

            await todoService.deleteTodo(id);

            if (editingId === id) {
                setEditingId(null);
                setForm(emptyForm);
            }

            await loadTodos();

        } catch (err) {
            setError("Failed to delete todo");
        }
    };

    const handleToggle = async (todo) => {

        try {

            await todoService.updateTodo(todo.id, {
                title: todo.title,
                description: todo.description,
                completed: !todo.completed
            });

            await loadTodos();

        } catch (err) {
            setError("Failed to update todo");
        }
    };

    return (
        <>
            <Navbar />

            <main className="dashboard">

                <h1>My Todos</h1>

                {error && (
                    <p className="error">{error}</p>
                )}

                <form
                    className="todo-form"
                    onSubmit={handleSubmit}
                >

                    <input
                        placeholder="Todo title"
                        value={form.title}
                        onChange={e => setForm({
                            ...form,
                            title: e.target.value
                        })}
                        required
                    />

                    <textarea
                        placeholder="Description"
                        value={form.description}
                        onChange={e => setForm({
                            ...form,
                            description: e.target.value
                        })}
                    />

                    <button type="submit">
                        {editingId ? "Update Todo" : "Add Todo"}
                    </button>

                    {editingId && (
                        <button
                            type="button"
                            className="secondary"
                            onClick={() => {
                                setEditingId(null);
                                setForm(emptyForm);
                            }}
                        >
                            Cancel
                        </button>
                    )}

                </form>

                <h2>Tasks ({todos.length})</h2>

                {todos.length === 0 && (
                    <p>No todos available.</p>
                )}

                {todos.map(todo => (

                    <div className="todo-card" key={todo.id}>

                        <input
                            type="checkbox"
                            checked={todo.completed}
                            onChange={() => handleToggle(todo)}
                        />

                        <div className="todo-content">

                            <h3 className={
                                todo.completed ? "completed" : ""
                            }>
                                {todo.title}
                            </h3>

                            <p>{todo.description}</p>

                        </div>

                        <button
                            onClick={() => handleEdit(todo)}
                        >
                            Edit
                        </button>

                        <button
                            className="danger"
                            onClick={() => handleDelete(todo.id)}
                        >
                            Delete
                        </button>

                    </div>

                ))}

            </main>
        </>
    );
}