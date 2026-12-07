// Contexto de React que comparte la sesión con toda la aplicación.
// Va en un archivo aparte para que ProveedorSesion.jsx solo exporte el componente.
import { createContext } from "react";

export const ContextoSesion = createContext(null);
