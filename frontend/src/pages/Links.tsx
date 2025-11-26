import React, { useEffect, useState } from "react";
import { fetchDevices, getUsersForDevice } from "../api/DeviceApi";
import { unmapUserDevice } from "../api/UserDeviceApi";
import { Device } from "../types/Device";
import "../assets/Links.css";

export default function Links() {
  const [devices, setDevices] = useState<Device[]>([]);
  const [expandedDevice, setExpandedDevice] = useState<string | null>(null);
  const [deviceUsers, setDeviceUsers] = useState<
    Record<string, Array<{ id: string; username: string }>>
  >({});

  const loadDevices = async () => {
    try {
      const data = await fetchDevices();
      setDevices(data);
    } catch (err) {
      console.error("Failed to load devices", err);
    }
  };

  const toggleUsers = async (deviceId: string) => {
    if (expandedDevice === deviceId) {
      setExpandedDevice(null);
      return;
    }

    if (!deviceUsers[deviceId]) {
      const users = await getUsersForDevice(deviceId);
      setDeviceUsers((prev) => ({ ...prev, [deviceId]: users }));
    }

    setExpandedDevice(deviceId);
  };
  const handleUnmap = async (deviceId: string, userId: string) => {
    await unmapUserDevice(userId, deviceId);
    const updated = await getUsersForDevice(deviceId);
    setDeviceUsers((prev) => ({ ...prev, [deviceId]: updated }));
  };

  useEffect(() => {
    loadDevices();
  }, []);

  return (
    <div className="manage-devices-container">
      <h1 className="manage-devices-title">All Devices</h1>

      <table className="devices-table">
        <thead>
          <tr>
            <th>Name</th>
            <th>Max Value</th>
            <th>Linked Users</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          {devices.map((device) => (
            <React.Fragment key={device.id}>
              <tr>
                <td>{device.name}</td>
                <td>{device.max_value}</td>
                <td>{deviceUsers[device.id]?.length || 0}</td>
                <td>
                  <button
                    className="toggle-btn"
                    onClick={() => toggleUsers(device.id)}
                  >
                    {expandedDevice === device.id ? "Hide" : "View"}
                  </button>
                </td>
              </tr>

              {expandedDevice === device.id && (
                <tr className="user-row">
                  <td colSpan={5}>
                    <div className="users-list">
                      {deviceUsers[device.id]?.length ? (
                        deviceUsers[device.id].map((user) => (
                          <div className="user-item" key={user.id}>
                            <span>{user.username}</span>
                            <button
                              className="unmap-btn"
                              onClick={() => handleUnmap(device.id, user.id)}
                            >
                              Unlink
                            </button>
                          </div>
                        ))
                      ) : (
                        <p>No linked users.</p>
                      )}
                    </div>
                  </td>
                </tr>
              )}
            </React.Fragment>
          ))}
        </tbody>
      </table>
    </div>
  );
}
