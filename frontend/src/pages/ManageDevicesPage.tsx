import React, { useEffect, useState } from "react";
import {
  fetchDevices,
  deleteDevice,
  createDevice,
  updateDevice,
} from "../api/DeviceApi";
import { Device } from "../types/Device";
import "../assets/ManageDevicesPage.css";

export default function ManageDevicesPage() {
  const [devices, setDevices] = useState<Device[]>([]);
  const [showModal, setShowModal] = useState(false);
  const [showEditModal, setShowEditModal] = useState(false);
  const [newDevice, setNewDevice] = useState({
    name: "",
    description: "",
    max_value: 0,
  });

  const [selectedDevice, setSelectedDevice] = useState<Device | null>(null);

  const loadDevices = async () => {
    try {
      const data = await fetchDevices();
      setDevices(data);
    } catch (error) {
      console.error("Failed to load devices", error);
    }
  };

  useEffect(() => {
    loadDevices();
  }, []);

  const handleAddDevice = async (e: React.FormEvent) => {
    e.preventDefault();
    await createDevice(newDevice);
    setNewDevice({ name: "", description: "", max_value: 0 });
    setShowModal(false);
    loadDevices();
  };

  const handleUpdateDevice = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedDevice) return;
    await updateDevice(selectedDevice.id, selectedDevice);
    setShowEditModal(false);
    loadDevices();
  };

  return (
    <div className="manage-devices-container">
      <div className="manage-devices-card">
        <div className="manage-header">
          <h1 className="manage-devices-title">Manage Devices</h1>

          <button className="add-device-btn" onClick={() => setShowModal(true)}>
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none">
              <path
                d="M12 5v14M5 12h14"
                stroke="currentColor"
                strokeWidth="2"
              />
            </svg>
            <span> Add Device</span>
          </button>
        </div>

        {/* ADD MODAL */}
        {showModal && (
          <div className="modal-overlay" onClick={() => setShowModal(false)}>
            <div className="modal-card" onClick={(e) => e.stopPropagation()}>
              <h2>Add New Device</h2>
              <form className="modal-form" onSubmit={handleAddDevice}>
                <input
                  type="text"
                  placeholder="Name"
                  value={newDevice.name}
                  onChange={(e) =>
                    setNewDevice({ ...newDevice, name: e.target.value })
                  }
                  required
                />
                <input
                  type="text"
                  placeholder="Description"
                  value={newDevice.description}
                  onChange={(e) =>
                    setNewDevice({ ...newDevice, description: e.target.value })
                  }
                  required
                />
                <input
                  type="number"
                  placeholder="Max value"
                  value={newDevice.max_value}
                  onChange={(e) =>
                    setNewDevice({
                      ...newDevice,
                      max_value: Number(e.target.value),
                    })
                  }
                  required
                />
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

        {/* EDIT MODAL */}
        {showEditModal && selectedDevice && (
          <div
            className="modal-overlay"
            onClick={() => setShowEditModal(false)}
          >
            <div className="modal-card" onClick={(e) => e.stopPropagation()}>
              <h2>Edit Device</h2>
              <form className="modal-form" onSubmit={handleUpdateDevice}>
                <input
                  type="text"
                  value={selectedDevice.name}
                  onChange={(e) =>
                    setSelectedDevice({
                      ...selectedDevice,
                      name: e.target.value,
                    })
                  }
                  required
                />

                <input
                  type="text"
                  value={selectedDevice.description}
                  onChange={(e) =>
                    setSelectedDevice({
                      ...selectedDevice,
                      description: e.target.value,
                    })
                  }
                  required
                />

                <input
                  type="number"
                  value={selectedDevice.max_value}
                  onChange={(e) =>
                    setSelectedDevice({
                      ...selectedDevice,
                      max_value: Number(e.target.value),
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

        <div className="devices-table-wrapper">
          <div className="devices-grid">
            {devices.map((device: Device, idx: number) => (
              <div
                className="device-card"
                key={device.id}
                onClick={() => {
                  setSelectedDevice(device);
                  setShowEditModal(true);
                }}
                style={{ ["--i" as any]: idx }}
              >
                <div className="device-card-top">
                  <div className="device-name">{device.name}</div>
                  <div className="device-meta">Max: {device.max_value}</div>
                </div>
                <div className="device-description">{device.description}</div>
                <div className="device-card-bottom">
                  <div className="device-id">ID: {device.id}</div>

                  <div className="device-actions">
                    <button
                      className="delete-btn"
                      onClick={async (e) => {
                        e.stopPropagation();
                        await deleteDevice(device.id);
                        loadDevices();
                      }}
                    >
                      Delete
                    </button>
                  </div>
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
