import "../assets/HomePage.css";
import { Link } from "react-router-dom";

export default function HomePage() {
  return (
    <div className="homepage-container">
      <div className="homepage-card">
        <h1 className="homepage-title">DeviceLink</h1>
        <p className="homepage-subtitle">
          Manage and connect users with their devices easily. Update.
        </p>
        <Link to="/login">
          <button className="login-button">Log In</button>
        </Link>
      </div>
    </div>
  );
}
