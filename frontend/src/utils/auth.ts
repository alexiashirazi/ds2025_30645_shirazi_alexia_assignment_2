import { jwtDecode } from "jwt-decode";

export function getToken() {
  return localStorage.getItem("token");
}

export function getDecodedToken() {
  const token = getToken();
  if (!token) return null;

  try {
    return jwtDecode(token);
  } catch (err) {
    console.error("Invalid token", err);
    return null;
  }
}

export function getUserId() {
  const decoded: any = getDecodedToken();
  return decoded?.id || null;
}

export function getUserRole() {
  const decoded: any = getDecodedToken();
  return decoded?.role || null;
}

export function getUsername() {
  const decoded: any = getDecodedToken();
  return decoded?.sub || null;
}
