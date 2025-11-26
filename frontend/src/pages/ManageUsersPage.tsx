import React, { useEffect, useState } from "react";
import { fetchUsers, deleteUser, createUser } from "../api/UsersApi";
import { updateUser } from "../api/UsersApi"; // <-- important!
import { User } from "../types/User";
import "../assets/ManageUsersPage.css";

export default function ManageUsersPage() {
  const [users, setUsers] = useState<User[]>([]);
  const [showModal, setShowModal] = useState(false);
  const [showEditModal, setShowEditModal] = useState(false);
  const [newUser, setNewUser] = useState({
    username: "",
    password: "",
    age: 0,
    role: "USER",
  });

  const [selectedUser, setSelectedUser] = useState<User | null>(null);

  const loadUsers = async () => {
    try {
      const data = await fetchUsers();
      setUsers(data);
    } catch (error) {
      console.error("Failed to load users", error);
    }
  };

  useEffect(() => {
    loadUsers();
  }, []);

  const handleAddUser = async (e: React.FormEvent) => {
    e.preventDefault();
    await createUser(newUser);
    setNewUser({ username: "", password: "", age: 0, role: "USER" });
    setShowModal(false);
    loadUsers();
  };

  const handleUpdateUser = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedUser) return;
    await updateUser(selectedUser);
    setShowEditModal(false);
    loadUsers();
  };

  return (
    <div className="manage-users-container">
      <div className="manage-users-card">
        <div className="manage-header">
          <h1 className="manage-users-title">Manage Users</h1>

          <button className="add-user-btn" onClick={() => setShowModal(true)}>
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none">
              <path
                d="M12 5v14M5 12h14"
                stroke="currentColor"
                strokeWidth="2"
                strokeLinecap="round"
              />
            </svg>
            <span> Add User</span>
          </button>
        </div>

        {/* ADD USER MODAL */}
        {showModal && (
          <div className="modal-overlay" onClick={() => setShowModal(false)}>
            <div className="modal-card" onClick={(e) => e.stopPropagation()}>
              <h2>Add New User</h2>
              <form className="modal-form" onSubmit={handleAddUser}>
                <input
                  type="text"
                  placeholder="Username"
                  value={newUser.username}
                  onChange={(e) =>
                    setNewUser({ ...newUser, username: e.target.value })
                  }
                  required
                />

                <input
                  type="password"
                  placeholder="Password"
                  value={newUser.password}
                  onChange={(e) =>
                    setNewUser({ ...newUser, password: e.target.value })
                  }
                  required
                />

                <input
                  type="number"
                  placeholder="Age"
                  value={newUser.age}
                  onChange={(e) =>
                    setNewUser({ ...newUser, age: Number(e.target.value) })
                  }
                  required
                />

                <select
                  value={newUser.role}
                  onChange={(e) =>
                    setNewUser({ ...newUser, role: e.target.value })
                  }
                >
                  <option value="USER">USER</option>
                  <option value="ADMIN">ADMIN</option>
                </select>

                <div className="modal-buttons">
                  <button type="submit" className="confirm-btn">
                    Add
                  </button>
                  <button
                    type="button"
                    className="cancel-btn"
                    onClick={() => setShowModal(false)}
                  >
                    Cancel
                  </button>
                </div>
              </form>
            </div>
          </div>
        )}

        {/* EDIT USER MODAL */}
        {showEditModal && selectedUser && (
          <div
            className="modal-overlay"
            onClick={() => setShowEditModal(false)}
          >
            <div className="modal-card" onClick={(e) => e.stopPropagation()}>
              <h2>Edit User</h2>
              <form className="modal-form" onSubmit={handleUpdateUser}>
                <input
                  type="text"
                  value={selectedUser.username}
                  onChange={(e) =>
                    setSelectedUser({
                      ...selectedUser,
                      username: e.target.value,
                    })
                  }
                  required
                />

                <input
                  type="number"
                  value={selectedUser.age}
                  onChange={(e) =>
                    setSelectedUser({
                      ...selectedUser,
                      age: Number(e.target.value),
                    })
                  }
                  required
                />

                <div className="modal-buttons">
                  <button type="submit" className="confirm-btn">
                    Save
                  </button>
                  <button
                    type="button"
                    className="cancel-btn"
                    onClick={() => setShowEditModal(false)}
                  >
                    Cancel
                  </button>
                </div>
              </form>
            </div>
          </div>
        )}

        <div className="users-table-wrapper">
          <div className="users-grid">
            {users.map((user: User, idx: number) => (
              <div
                className="user-card"
                key={user.id}
                onClick={() => {
                  setSelectedUser(user);
                  setShowEditModal(true);
                }}
                style={{ ["--i" as any]: idx }}
              >
                <div className="user-card-top">
                  <div className="user-name">{user.username}</div>
                  <div className="user-meta">Age: {user.age}</div>
                </div>
                <div className="user-card-bottom">
                  <div className="user-id">ID: {user.id}</div>
                  <div className="user-actions">
                    <button
                      className="delete-btn"
                      onClick={async (e) => {
                        e.stopPropagation();
                        await deleteUser(user.id);
                        loadUsers();
                      }}
                    >
                      Delete
                    </button>
                  </div>
                </div>
              </div>
            ))}

            {users.length === 0 && (
              <div className="no-users-row">No users found.</div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
