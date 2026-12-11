// Pruebas de la tarjeta de una guía del catálogo
import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
import TarjetaGuia from "./TarjetaGuia";

const GUIA = { idGuia: 1, titulo: "Hacer una llamada", categoria: "comunicación", totalPasos: 4 };

describe("TarjetaGuia", () => {
  it("muestra el título, la categoría y la cantidad de pasos", () => {
    render(<TarjetaGuia guia={GUIA} onEmpezar={() => {}} />);
    expect(screen.getByText("Hacer una llamada")).toBeInTheDocument();
    expect(screen.getByText("Comunicación · 4 pasos")).toBeInTheDocument();
  });

  it("al tocarla avisa qué guía se eligió", async () => {
    const manejarInicio = vi.fn();
    render(<TarjetaGuia guia={GUIA} onEmpezar={manejarInicio} />);
    await userEvent.click(screen.getByRole("button"));
    expect(manejarInicio).toHaveBeenCalledExactlyOnceWith(1);
  });

  it("una guía sin pasos aparece como «Próximamente» y no se puede abrir", async () => {
    const manejarInicio = vi.fn();
    render(<TarjetaGuia guia={{ ...GUIA, totalPasos: 0 }} onEmpezar={manejarInicio} />);
    await userEvent.click(screen.getByRole("button"));
    expect(screen.getByText(/Próximamente/)).toBeInTheDocument();
    expect(manejarInicio).not.toHaveBeenCalled();
  });

  it("muestra si la persona ya completó la guía o si la tiene en curso", () => {
    const { rerender } = render(<TarjetaGuia guia={GUIA} estado="completada" onEmpezar={() => {}} />);
    expect(screen.getByText("✓ Completada")).toBeInTheDocument();

    rerender(<TarjetaGuia guia={GUIA} estado="en curso" onEmpezar={() => {}} />);
    expect(screen.getByText("En curso")).toBeInTheDocument();

    rerender(<TarjetaGuia guia={GUIA} onEmpezar={() => {}} />);
    expect(screen.queryByText("En curso")).not.toBeInTheDocument();
  });
});
