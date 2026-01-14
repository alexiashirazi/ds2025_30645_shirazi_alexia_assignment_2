import { Device } from "../types/Device";
import { getToken } from "../utils/auth";

const BASE_URL = "http://localhost/devices";

export async function mapUserDevices(
  userId: string,
  deviceId: string
): Promise<void> {
  const token = getToken();

  const res = await fetch(`${BASE_URL}/${deviceId}/users/${userId}`, {
    method: "POST",
    headers: {
      Authorization: `Bearer ${token}`,
    },
  });

  if (!res.ok) throw new Error("Failed to map device to user");
}

export async function unmapUserDevice(
  userId: string,
  deviceId: string
): Promise<void> {
  const token = getToken();

  const res = await fetch(`${BASE_URL}/${deviceId}/users/${userId}`, {
    method: "DELETE",
    headers: {
      Authorization: `Bearer ${token}`,
    },
  });

  if (!res.ok) throw new Error("Failed to unmap device from user");
}

export async function getDevicesForUser(userId: string): Promise<Device[]> {
  const token = getToken();

  const res = await fetch(`http://localhost/devices/users/${userId}/devices`, {
    headers: {
      Authorization: `Bearer ${token}`,
    },
  });

  if (!res.ok) throw new Error("Failed to fetch devices for user");

  return res.json();
}
