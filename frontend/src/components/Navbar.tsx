import { Link } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import "../assets/Navbar.css";

export default function Navbar() {
  const { user, logout } = useAuth();

  if (!user) return null;

  return (
    <nav className="navbar">
      <div className="navbar-left">
        <Link to="/dashboard" className="navbar-logo">
          DeviceLink
        </Link>
      </div>

      <div className="navbar-right">
        <span className="navbar-user">
          👤 {user.sub} ({user.role})
        </span>
        <button className="navbar-logout" onClick={logout}>
          Log Out
        </button>
      </div>
    </nav>
  );
}
