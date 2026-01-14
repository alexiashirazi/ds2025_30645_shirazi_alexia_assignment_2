export async function login(username: string, password: string) {
  const response = await fetch("http://localhost/auth/login", {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify({ username, password }),
  });

  if (!response.ok) {
    throw new Error("Invalid credentials");
  }

  const token = await response.text();
  return token;
}
