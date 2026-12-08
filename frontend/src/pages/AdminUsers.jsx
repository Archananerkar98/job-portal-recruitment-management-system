
import React, { useEffect, useState } from "react";
import api from "../services/api";

function AdminUsers() {
  const [users, setUsers] = useState([]);
  const [selectedUser, setSelectedUser] = useState(null);
  const [loading, setLoading] = useState(true);
  const [detailsLoading, setDetailsLoading] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [deletingId, setDeletingId] = useState(null);

  useEffect(() => {
    fetchUsers();
  }, []);

  // Get All Users
  const fetchUsers = async () => {
    try {
      setLoading(true);
      setError("");

      const response = await api.get("/admin/users");
      setUsers(response.data);
    } catch (err) {
      setError(
        err.response?.data?.message ||
        err.response?.data?.detail ||
        "Unable to load users. Please try again."
      );
    } finally {
      setLoading(false);
    }
  };

  // Get User Details
  const handleViewUser = async (id) => {
    try {
      setDetailsLoading(true);
      setSelectedUser(null);
      setError("");

      const response = await api.get(`/admin/users/${id}`);
      setSelectedUser(response.data);
    } catch (err) {
      setError(
        err.response?.data?.message ||
        err.response?.data?.detail ||
        "Unable to load user details."
      );
    } finally {
      setDetailsLoading(false);
    }
  };

  // Delete User
  const handleDeleteUser = async (id, role) => {
    if (role?.toUpperCase() === "ADMIN") {
      setError("Admin user cannot be deleted.");
      return;
    }

    const confirmed = window.confirm(
      "Are you sure you want to delete this user?"
    );

    if (!confirmed) return;

    try {
      setDeletingId(id);
      setError("");
      setSuccess("");

      await api.delete(`/admin/users/${id}`);

      setUsers((previousUsers) =>
        previousUsers.filter((user) => user.id !== id)
      );

      if (selectedUser?.id === id) {
        setSelectedUser(null);
      }

      setSuccess("User deleted successfully.");
    } catch (err) {
      setError(
        err.response?.data?.message ||
        err.response?.data?.detail ||
        "Unable to delete user."
      );
    } finally {
      setDeletingId(null);
    }
  };

  return (
    <div className="container-fluid py-4 px-4">
      <div className="d-flex justify-content-between align-items-center mb-4">
        <div>
          <h2 className="fw-bold mb-1">User Management</h2>
          <p className="text-muted mb-0">
            View and manage registered Job Portal users.
          </p>
        </div>

        <button
          className="btn btn-outline-primary"
          onClick={fetchUsers}
          disabled={loading}
        >
          Refresh Users
        </button>
      </div>

      {error && (
        <div className="alert alert-danger alert-dismissible">
          {error}
          <button
            type="button"
            className="btn-close"
            onClick={() => setError("")}
          ></button>
        </div>
      )}

      {success && (
        <div className="alert alert-success alert-dismissible">
          {success}
          <button
            type="button"
            className="btn-close"
            onClick={() => setSuccess("")}
          ></button>
        </div>
      )}

      <div className="row mb-4">
        <div className="col-md-4">
          <div className="card border-0 shadow-sm">
            <div className="card-body">
              <p className="text-muted mb-1">Total Registered Users</p>
              <h3 className="fw-bold mb-0">{users.length}</h3>
            </div>
          </div>
        </div>
      </div>

      <div className="card border-0 shadow-sm">
        <div className="card-header bg-white py-3">
          <h5 className="fw-bold mb-0">All Users</h5>
        </div>

        <div className="card-body">
          {loading ? (
            <div className="text-center py-5">
              <div className="spinner-border text-primary"></div>
              <p className="mt-2 text-muted">Loading users...</p>
            </div>
          ) : users.length === 0 ? (
            <div className="text-center py-5">
              <h5>No users found</h5>
              <p className="text-muted">
                Registered users will appear here.
              </p>
            </div>
          ) : (
            <div className="table-responsive">
              <table className="table table-hover align-middle">
                <thead className="table-light">
                  <tr>
                    <th>ID</th>
                    <th>Name</th>
                    <th>Email</th>
                    <th>Role</th>
                    <th>Actions</th>
                  </tr>
                </thead>

                <tbody>
                  {users.map((user) => (
                    <tr key={user.id}>
                      <td>{user.id}</td>

                      <td className="fw-semibold">
                        {user.name}
                      </td>

                      <td>{user.email}</td>

                      <td>
                        <span
                          className={`badge ${
                            user.role?.toUpperCase() === "ADMIN"
                              ? "bg-danger"
                              : user.role?.toUpperCase() === "RECRUITER"
                              ? "bg-primary"
                              : "bg-success"
                          }`}
                        >
                          {user.role}
                        </span>
                      </td>

                      <td>
                        <div className="d-flex gap-2">
                          <button
                            className="btn btn-sm btn-outline-primary"
                            onClick={() => handleViewUser(user.id)}
                          >
                            View
                          </button>

                          <button
                            className="btn btn-sm btn-outline-danger"
                            onClick={() =>
                              handleDeleteUser(user.id, user.role)
                            }
                            disabled={
                              user.role?.toUpperCase() === "ADMIN" ||
                              deletingId === user.id
                            }
                          >
                            {deletingId === user.id
                              ? "Deleting..."
                              : "Delete"}
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>

      {detailsLoading && (
        <div className="text-center mt-4">
          <div className="spinner-border text-primary"></div>
          <p>Loading user details...</p>
        </div>
      )}

      {selectedUser && (
        <div className="card border-0 shadow-sm mt-4">
          <div className="card-header bg-primary text-white d-flex justify-content-between align-items-center">
            <h5 className="mb-0">User Details</h5>

            <button
              className="btn-close btn-close-white"
              onClick={() => setSelectedUser(null)}
              aria-label="Close"
            ></button>
          </div>

          <div className="card-body">
            <p>
              <strong>User ID:</strong> {selectedUser.id}
            </p>

            <p>
              <strong>Name:</strong> {selectedUser.name}
            </p>

            <p>
              <strong>Email:</strong> {selectedUser.email}
            </p>

            <p className="mb-0">
              <strong>Role:</strong> {selectedUser.role}
            </p>
          </div>
        </div>
      )}
    </div>
  );
}

export default AdminUsers;
