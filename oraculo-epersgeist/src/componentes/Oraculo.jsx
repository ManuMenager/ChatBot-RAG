import { useState, useRef, useEffect } from "react";

const API_URL = "http://localhost:8080/ai/preguntar";

export default function Oraculo() {
  const [mensaje, setMensaje] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [typed, setTyped] = useState("");

  const timer = useRef(null);

  useEffect(() => () => clearTimeout(timer.current), []);


  const typeText = (text) => {
    clearTimeout(timer.current);
    setTyped("");

    let i = 0;

    const write = () => {
      setTyped(text.slice(0, ++i));
      if (i < text.length) {
        timer.current = setTimeout(write, 25);
      }
    };

    write();
  };

  const preguntar = async () => {
    if (!mensaje.trim() || loading) return;

    clearTimeout(timer.current);

    setLoading(true);
    setError("");
    setTyped("");

    try {
      const res = await fetch(
        `${API_URL}?mensaje=${encodeURIComponent(mensaje)}`
      );

      if (!res.ok) throw new Error();

      const texto = await res.text();
      typeText(texto);
    } catch {
      setError("El Oráculo no responde…");
    } finally {
      setLoading(false);
    }
  };


  return (
    <div className="shell">
      <p className="titulo">El Oráculo de Epersgeist</p>

      <div className="inputRow">
        <input
          value={mensaje}
          onChange={(e) => setMensaje(e.target.value)}
          onKeyDown={(e) => e.key === "Enter" && preguntar()}
          placeholder="Formula tu pregunta..."
          className="input"
        />

        <button onClick={preguntar} className="btn" disabled={loading}>
          {loading ? "Consultando..." : "Consultar"}
        </button>
      </div>

      <div className="responseArea">

        {!loading && !typed && !error && (
          <p className="placeholder">El Oráculo espera…</p>
        )}

        {typed && <p className="response">{typed}</p>}

        {error && <p className="error">{error}</p>}
      </div>
    </div>
  );
}