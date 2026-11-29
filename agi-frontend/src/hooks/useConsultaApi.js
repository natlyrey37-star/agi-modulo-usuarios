// Hook personalizado para consultar la API desde una página
import { useEffect, useEffectEvent, useState } from "react";

/**
 * Ejecuta una consulta a la API cada vez que cambian las dependencias.
 *
 * @param {() => Promise<any>} funcionConsulta función que devuelve la promesa de la API
 * @param {Array} dependencias valores que, al cambiar, repiten la consulta
 * @returns {{ datos: any, cargando: boolean, error: string }}
 */
export function useConsultaApi(funcionConsulta, dependencias) {
  // La clave identifica la consulta actual (por ejemplo, la categoría elegida)
  const clave = JSON.stringify(dependencias);
  const [resultado, setResultado] = useState({ clave: null, datos: null, error: "" });

  // useEffectEvent usa siempre la versión más reciente de la función sin repetir el efecto
  const ejecutarConsulta = useEffectEvent(() => funcionConsulta());

  useEffect(() => {
    // Evita guardar la respuesta si la persona ya cambió de pantalla o de filtro
    let activo = true;
    ejecutarConsulta()
      .then((datos) => {
        if (activo) setResultado({ clave, datos, error: "" });
      })
      .catch((error) => {
        if (activo) setResultado({ clave, datos: null, error: error.message });
      });
    return () => {
      activo = false;
    };
  }, [clave]);

  // Mientras la respuesta guardada no corresponda a la consulta actual, se está cargando
  const cargando = resultado.clave !== clave;
  return {
    datos: cargando ? null : resultado.datos,
    cargando,
    error: cargando ? "" : resultado.error,
  };
}
