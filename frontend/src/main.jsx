import { useState } from "react";
import { createRoot } from "react-dom/client";
import { MapContainer, TileLayer, CircleMarker, Polyline, Tooltip, useMapEvents } from "react-leaflet";
import "leaflet/dist/leaflet.css";
import "./style.css";

function ClickToAdd({ onAdd }) {
  useMapEvents({ click: (e) => onAdd({ lat: e.latlng.lat, lng: e.latlng.lng }) });
  return null;
}

const rows = [["Distance (km)", "distanceKm"], ["Time (min)", "minutes"],
  ["Fuel (L)", "fuelLitres"], ["CO₂ (kg)", "co2Kg"]];

function App() {
  const [stops, setStops] = useState([]);
  const [result, setResult] = useState(null);
  const [message, setMessage] = useState("Click the map: first the depot, then each stop.");

  const add = (s) => { setStops((old) => [...old, s]); setResult(null); };
  const clear = () => { setStops([]); setResult(null); };

  async function optimise() {
    setMessage("Optimising…");
    try {
      const res = await fetch("/api/optimise", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ stops }),
      });
      if (!res.ok) throw new Error();
      setResult(await res.json());
      setMessage("Green: optimised route. Grey: your original order.");
    } catch {
      setMessage("Could not optimise. Is the backend running?");
    }
  }

  const line = (summary) => summary.order.map((i) => [stops[i].lat, stops[i].lng]);

  return (
    <main>
      <h1>EcoRoute</h1>
      <p>{message}</p>
      <button onClick={optimise} disabled={stops.length < 2}>Optimise</button>
      <button onClick={clear}>Clear</button>
      <MapContainer center={[13.0827, 80.2707]} zoom={12} className="map">
        <TileLayer url="https://tile.openstreetmap.org/{z}/{x}/{y}.png"
          attribution="&copy; OpenStreetMap contributors" />
        <ClickToAdd onAdd={add} />
        {result && <Polyline positions={line(result.original)} pathOptions={{ color: "gray", dashArray: "6" }} />}
        {result && <Polyline positions={line(result.optimised)} pathOptions={{ color: "green", weight: 5 }} />}
        {stops.map((s, i) => (
          <CircleMarker key={i} center={[s.lat, s.lng]} radius={8}>
            <Tooltip permanent>{i === 0 ? "Depot" : i}</Tooltip>
          </CircleMarker>
        ))}
      </MapContainer>
      {result && (
        <table>
          <thead><tr><th></th><th>Original</th><th>Optimised</th><th>Saved</th></tr></thead>
          <tbody>
            {rows.map(([label, key]) => (
              <tr key={key}>
                <td>{label}</td>
                <td>{result.original[key].toFixed(2)}</td>
                <td>{result.optimised[key].toFixed(2)}</td>
                <td>{(result.original[key] - result.optimised[key]).toFixed(2)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </main>
  );
}

createRoot(document.getElementById("root")).render(<App />);
