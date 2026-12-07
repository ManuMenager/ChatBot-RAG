import Oraculo from "./componentes/Oraculo";
import "./App.css";
import oraculoImg from "./assets/Oraculo.png";

function App() {
  return (
    <>
      <div className="background-oraculo">
        <img src={oraculoImg} alt="Oráculo" />
      </div>

      <div className="app-layer">
        <Oraculo />
      </div>
    </>
  );
}

export default App;