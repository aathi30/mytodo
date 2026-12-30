import api from "./api";

export const getAllUsers = () => api.get("/admin/users");
export const updateUserStatus = (id, enabled) =>
    api.patch(`/admin/users/${id}/status`, null, { params: { enabled } });
export const deleteUser = id => api.delete(`/admin/users/${id}`);
