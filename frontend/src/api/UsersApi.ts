import { User } from "../types/User";
import { getToken } from "../utils/auth";

const BASE_URL = "http://localhost/users";

export async function fetchUsers(): Promise<User[]> {
  const token = getToken();

  const res = await fetch(BASE_URL, {
    headers: {
      Authorization: `Bearer ${token}`,
    },
  });

  if (!res.ok) throw new Error("Failed to fetch users");

  return await res.json();
}

export async function deleteUser(id: string): Promise<void> {
  const token = getToken();

  await fetch(`${BASE_URL}/${id}`, {
    method: "DELETE",
    headers: {
      Authorization: `Bearer ${token}`,
    },
  });
}

export async function createUser(userData: {
  username: string;
  password: string;
  age: number;
  role: string;
}): Promise<void> {
  const token = getToken();
  await fetch("http://localhost/auth/register", {
    method: "POST",
    headers: {
      Authorization: `Bearer ${token}`,
      "Content-Type": "application/json",
    },
    body: JSON.stringify(userData),
  });
}

export async function updateUser(userData: {
  id: string;
  username: string;
  age: number;
}): Promise<void> {
  const token = getToken();
  await fetch(`http://localhost/users/${userData.id}`, {
    method: "PUT",
    headers: {
      Authorization: `Bearer ${token}`,
      "Content-Type": "application/json",
    },
    body: JSON.stringify(userData),
  });
}
