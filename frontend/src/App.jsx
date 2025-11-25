import React, { useState } from "react";
import axios from "axios";

const BACKEND = import.meta.env.VITE_BACKEND_URL || "http://localhost:8080";

function pretty(s) {
  try {
    return new Date(s).toLocaleString();
  } catch {
    return s || "-";
  }
}

export default function App() {
  const [query, setQuery] = useState("");
  const [result, setResult] = useState(null);
  const [cityInfo, setCityInfo] = useState(null);
  const [loading, setLoading] = useState(false);
  const [err, setErr] = useState("");

  async function searchCity() {
    if (!query.trim()) {
      setErr("Enter a city name");
      return;
    }
    setErr("");
    setCityInfo(null);
    setLoading(true);
    try {
      const res = await axios.get(`${BACKEND}/api/search`, {
        params: { city: query.trim() },
      });
      setResult(res.data);
    } catch (e) {
      setErr("Search failed");
      setResult(null);
    }
    setLoading(false);
  }

  async function viewCity(name) {
    setErr("");
    setLoading(true);
    try {
      const res = await axios.get(`${BACKEND}/api/city/${encodeURIComponent(name)}`);
      setCityInfo(res.data);
    } catch (e) {
      setErr("City details failed");
      setCityInfo(null);
    }
    setLoading(false);
  }

  return (
    <div className="container">
      <h1>AQI Search</h1>
      <p>Search Air Quality by city name</p>

      <div className="search-box">
        <input
          type="text"
          value={query}
          placeholder="Enter city name..."
          onChange={(e) => setQuery(e.target.value)}
        />
        <button onClick={searchCity}>Search</button>
      </div>

      {loading && <div className="info">Loading...</div>}
      {err && <div className="error">{err}</div>}

      {/* Search Results */}
      {result && result.status === "ok" && (
        <div className="results">
          <h2>Search Results</h2>
          {result.data.map((item, idx) => {
            const name =
              item.station?.name ||
              item.city?.name ||
              item.name ||
              `Result ${idx + 1}`;
            const time = item.station?.time?.s || item.city?.time?.s;

            return (
              <div className="result-card" key={idx}>
                <div>
                  <strong>{name}</strong>
                  <div className="small">Updated: {pretty(time)}</div>
                </div>
                <button onClick={() => viewCity(name)}>View</button>
              </div>
            );
          })}
        </div>
      )}

      {/* City Details */}
      {cityInfo && cityInfo.status === "ok" && (
        <div className="city-box">
          <h2>{cityInfo.data.city?.name}</h2>
          <div className="grid">
            <div className="card">
              <h3>AQI</h3>
              <div className="aqi">{cityInfo.data.aqi}</div>
              <div className="small">Dominant: {cityInfo.data.dominentpol}</div>
            </div>

            <div className="card">
              <h3>Time</h3>
              <div>{cityInfo.data.time?.s}</div>
            </div>

            <div className="card">
              <h3>IAQI</h3>
              <pre>{JSON.stringify(cityInfo.data.iaqi, null, 2)}</pre>
            </div>

            <div className="card">
              <h3>Attributions</h3>
              <pre>{JSON.stringify(cityInfo.data.attributions, null, 2)}</pre>
            </div>
          </div>

          <h3>Raw JSON</h3>
          <pre className="raw">{JSON.stringify(cityInfo.data, null, 2)}</pre>
        </div>
      )}
    </div>
  );
}
