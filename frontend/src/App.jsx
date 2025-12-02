import { BrowserRouter, Routes, Route } from "react-router-dom";
import HomePage from "./pages/HomePage";
import LoginPage from "./pages/LoginPage";
import DashboardPage from "./pages/DashboardPage";
import ManageUsersPage from "./pages/ManageUsersPage";
import ProtectedRoute from "./components/ProtectedRoute";
import AdminRoute from "./components/AdminRoute";
import Navbar from "./components/Navbar";
import ManageDevicePage from "./pages/ManageDevicesPage";
import ManageLinks from "./pages/ManageLinks";
import MyDevices from "./pages/MyDevices";
import Links from "./pages/Links";
import DailyConsumptionPage from "./pages/DailyConsumptionPage";

export default function App() {
  return (
    <BrowserRouter>
      <Navbar />
      <Routes>
        <Route path="/" element={<HomePage />} />
        <Route path="/login" element={<LoginPage />} />

        <Route
          path="/dashboard"
          element={
            <ProtectedRoute>
              <DashboardPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="/my-devices"
          element={
            <ProtectedRoute>
              <MyDevices />
            </ProtectedRoute>
          }
        />
        <Route
          path="/daily-consumption"
          element={
            <ProtectedRoute>
              <DailyConsumptionPage />
            </ProtectedRoute>
          }
        />

        <Route
          path="/admin/users"
          element={
            <AdminRoute>
              <ManageUsersPage />
            </AdminRoute>
          }
        />
        <Route
          path="/admin/devices"
          element={
            <AdminRoute>
              <ManageDevicePage />
            </AdminRoute>
          }
        />
        <Route
          path="/admin/link"
          element={
            <AdminRoute>
              <ManageLinks />
            </AdminRoute>
          }
        />
        <Route
          path="/admin/viewlinks"
          element={
            <AdminRoute>
              <Links />
            </AdminRoute>
          }
        />
      </Routes>
    </BrowserRouter>
  );
}
