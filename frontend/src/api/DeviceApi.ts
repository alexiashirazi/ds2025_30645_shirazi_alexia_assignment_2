import { Device } from "../types/Device";
import { getToken } from "../utils/auth";

const BASE_URL = "http://localhost/devices";

export async function fetchDevices(): Promise<Device[]> {
  const token = getToken();

  const res = await fetch(BASE_URL, {
    headers: {
      Authorization: `Bearer ${token}`,
    },
  });

  if (!res.ok) throw new Error("Failed to fetch devices");

  return await res.json();
}

export async function deleteDevice(id: string): Promise<void> {
  const token = getToken();

  await fetch(`${BASE_URL}/${id}`, {
    method: "DELETE",
    headers: {
      Authorization: `Bearer ${token}`,
    },
  });
}

export async function updateDevice(
  id: string,
  deviceData: Partial<Device>
): Promise<void> {
  const token = getToken();

  await fetch(`${BASE_URL}/${id}`, {
    method: "PUT",
    headers: {
      Authorization: `Bearer ${token}`,
      "Content-Type": "application/json",
    },
    body: JSON.stringify(deviceData),
  });
}

export async function createDevice(deviceData: {
  name: string;
  description: string;
  max_value: number;
}): Promise<void> {
  const token = getToken();
  await fetch("http://localhost/devices", {
    method: "POST",
    headers: {
      Authorization: `Bearer ${token}`,
      "Content-Type": "application/json",
    },
    body: JSON.stringify(deviceData),
  });
}

export async function getUsersForDevice(
  deviceId: string
): Promise<Array<{ id: string; username: string }>> {
  const token = getToken();

  const res = await fetch(`${BASE_URL}/${deviceId}/users`, {
    headers: {
      Authorization: `Bearer ${token}`,
    },
  });

  if (!res.ok) throw new Error("Failed to fetch users for device");

  return await res.json();
}
