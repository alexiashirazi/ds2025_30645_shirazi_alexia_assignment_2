import { useEffect, useState } from "react";
import { fetchDailyConsumption, HourlyConsumption } from "../api/consumption";
import { getUserId } from "../utils/auth";
import {
  LineChart,
  Line,
  XAxis,
  YAxis,
  Tooltip,
  CartesianGrid,
  BarChart,
  Bar,
} from "recharts";
import "../assets/DailyConsumption.css";

export default function DailyConsumptionPage() {
  const userId = getUserId();
  const [selectedDay, setSelectedDay] = useState("2025-11-28");
  const [data, setData] = useState<HourlyConsumption[]>([]);
  const [chartType, setChartType] = useState<"line" | "bar">("line");

  const [showDatePicker, setShowDatePicker] = useState(false);

  useEffect(() => {
    if (!userId) return;
    fetchDailyConsumption(userId, selectedDay).then(setData);
  }, [selectedDay, userId]);

  const handleDateChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    setSelectedDay(e.target.value);
    setShowDatePicker(false);
  };

  if (!userId) return <p>Error: User ID missing in token.</p>;

  return (
    <div className="consumption-container">
      <h1>Daily Energy Consumption</h1>

      <div className="controls">
        <button
          className="date-btn"
          onClick={() => setShowDatePicker(!showDatePicker)}
        >
          Alege ziua
        </button>

        {showDatePicker && (
          <input
            type="date"
            className="date-picker-popup"
            value={selectedDay}
            onChange={handleDateChange}
          />
        )}

        <select
          value={chartType}
          onChange={(e) => setChartType(e.target.value as any)}
        >
          <option value="line">Line Chart</option>
          <option value="bar">Bar Chart</option>
        </select>
      </div>

      <p className="selected-day">Ziua selectată: {selectedDay}</p>

      <div className="chart-box">
        {chartType === "line" ? (
          <LineChart width={900} height={400} data={data}>
            <CartesianGrid strokeDasharray="3 3" />
            <XAxis dataKey="hour" />
            <YAxis />
            <Tooltip />
            <Line dataKey="valueKwh" stroke="#4a90e2" strokeWidth={2} />
          </LineChart>
        ) : (
          <BarChart width={900} height={400} data={data}>
            <CartesianGrid strokeDasharray="3 3" />
            <XAxis dataKey="hour" />
            <YAxis />
            <Tooltip />
            <Bar dataKey="valueKwh" fill="#4a90e2" />
          </BarChart>
        )}
      </div>
    </div>
  );
}
