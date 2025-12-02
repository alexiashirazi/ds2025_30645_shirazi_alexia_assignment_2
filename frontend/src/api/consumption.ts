import { getToken } from "../utils/auth";

export interface HourlyConsumption {
  hour: number;
  valueKwh: number;
}

export async function fetchDailyConsumption(
  userId: string,
  day: string
): Promise<HourlyConsumption[]> {
  const token = getToken();

  const res = await fetch(
    `http://localhost/monitoring/users/${userId}/consumption/daily?day=${day}`,
    {
      headers: {
        Authorization: `Bearer ${token}`,
      },
    }
  );

  if (!res.ok) throw new Error("Failed to fetch daily energy consumption");

  return await res.json();
}
