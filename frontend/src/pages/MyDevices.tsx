import React, { useEffect, useState } from "react";
import { getDevicesForUser } from "../api/UserDeviceApi";
import { Device } from "../types/Device";
import { getUserId } from "../utils/auth";
import "../assets/ManageDevicesPage.css";

export default function MyDevices() {
  const [devices, setDevices] = useState<Device[]>([]);
  const userId = getUserId();

  const loadDevices = async () => {
    if (!userId) {
      console.log("No user logged in.");
      return;
    }
    try {
      const data = await getDevicesForUser(userId);
      setDevices(data);
    } catch (error) {
      console.error("Failed to load devices", error);
    }
  };

  useEffect(() => {
    loadDevices();
  }, []);

  return (
    <div className="manage-devices-container">
      <div className="manage-devices-card">
        <div className="manage-header">
          <h1 className="manage-devices-title">My Devices</h1>
        </div>
        <div className="devices-table-wrapper">
          <div className="devices-grid">
            {devices.map((device: Device, idx: number) => (
              <div className="device-card" key={device.id}>
                <div className="device-card-top">
                  <div className="device-name">{device.name}</div>
                  <div className="device-meta">Max: {device.max_value}</div>
                </div>
                <div className="device-card-bottom">
                  <div className="device-id">ID: {device.id}</div>
                </div>
              </div>
            ))}
            {devices.length === 0 && (
              <div className="no-devices-row">No devices found.</div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
