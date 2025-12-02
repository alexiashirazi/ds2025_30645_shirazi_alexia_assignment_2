import React from "react";
import { getUsername, getUserRole } from "../utils/auth";
import { Link } from "react-router-dom";
import "../assets/DashboardPage.css";
import { useAuth } from "../context/AuthContext";

export default function DashboardPage() {
  const username = getUsername();
  const role = getUserRole();
  const { logout } = useAuth();

  return (
    <div className="dashboard-container">
      <h1 className="dashboard-title">Welcome, {username} 👋</h1>
      <p className="dashboard-subtitle">Your role: {role}</p>

      <div className="dashboard-actions">
        {role === "ADMIN" && (
          <>
            <Link to="/admin/devices" className="dashboard-button">
              Manage All Devices
            </Link>

            <Link to="/admin/users" className="dashboard-button">
              Manage All Users
            </Link>

            <Link to="/admin/link" className="dashboard-button">
              Link a Device to User
            </Link>

            <Link to="/admin/viewlinks" className="dashboard-button">
              View User-Device Links
            </Link>
          </>
        )}

        {role === "USER" && (
          <>
            <Link to="/my-devices" className="dashboard-button">
              View My Devices
            </Link>
            <Link to="/daily-consumption" className="dashboard-button">
              Daily Energy Consumption
            </Link>
          </>
        )}

        <button className="logout-button" onClick={logout}>
          Log Out
        </button>
      </div>
    </div>
  );
}
