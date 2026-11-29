// Componente raíz: mapa de navegación de AGI, una ruta por cada pantalla del diseño
import { BrowserRouter, Navigate, Route, Routes } from "react-router";
import RutaProtegida from "./componentes/RutaProtegida";
import ProveedorSesion from "./contexto/ProveedorSesion";
import PaginaErrorAcceso from "./paginas/PaginaErrorAcceso";
import PaginaGuia from "./paginas/PaginaGuia";
import PaginaLogin from "./paginas/PaginaLogin";
import PaginaNoEncontrada from "./paginas/PaginaNoEncontrada";
import PaginaPanel from "./paginas/PaginaPanel";
import PaginaRegistro from "./paginas/PaginaRegistro";

function App() {
  return (
    <ProveedorSesion>
      {/* basename: la app vive en /agi/app dentro del servidor de Spring Boot */}
      <BrowserRouter basename="/agi/app">
        <Routes>
          <Route path="/login" element={<PaginaLogin />} />
          <Route path="/registro" element={<PaginaRegistro />} />
          <Route path="/error-acceso" element={<PaginaErrorAcceso />} />
          <Route
            path="/"
            element={
              <RutaProtegida>
                <PaginaPanel />
              </RutaProtegida>
            }
          />
          <Route
            path="/guias/:idGuia"
            element={
              <RutaProtegida>
                <PaginaGuia />
              </RutaProtegida>
            }
          />
          {/* Enlace del cliente móvil anterior (versión 3.0): lleva al panel */}
          <Route path="/index.html" element={<Navigate to="/" replace />} />
          <Route path="*" element={<PaginaNoEncontrada />} />
        </Routes>
      </BrowserRouter>
    </ProveedorSesion>
  );
}

export default App;
