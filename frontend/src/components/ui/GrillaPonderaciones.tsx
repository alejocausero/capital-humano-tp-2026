'use client';

import type { OpcionRespuesta } from '@/model';
import { ErrorCampo } from './Feedback';

/**
 * Grilla de ponderaciones de una opción de respuesta (CU021 y CU022): Orden y Descripción de sólo lectura,
 * Ponderación editable, ordenada por orden, con la suma que tiene que dar 10.
 */
export function GrillaPonderaciones({ opcion, ponderaciones, onCambio, error }: {
  opcion: OpcionRespuesta;
  ponderaciones: string[];
  onCambio: (valores: string[]) => void;
  error?: string;
}) {
  const suma = ponderaciones.reduce((a, b) => a + (parseFloat(b) || 0), 0);
  const sumaOk = Math.abs(suma - 10) < 0.001;
  return (
    <>
      <div className="grid-wrap">
        <table className="grid">
          <thead><tr><th className="num">Orden</th><th>Descripción</th><th className="num">Ponderación</th></tr></thead>
          <tbody>
            {opcion.items.map((it, i) => (
              <tr key={it.orden}>
                <td className="num">{it.orden}</td>
                <td>{it.descripcion}</td>
                <td className="num" style={{ width: 120 }}>
                  <input type="number" step="0.5" min="0" className={error ? 'bad' : ''} style={{ textAlign: 'right' }} aria-label={`Ponderación de ${it.descripcion}`}
                    value={ponderaciones[i] ?? ''} onChange={(e) => onCambio(ponderaciones.map((v, j) => (j === i ? e.target.value : v)))} />
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      <div className="row between">
        <ErrorCampo texto={error} />
        <span className="row" style={{ gap: 8, fontSize: 13, color: 'var(--muted)' }}>Suma <span className={`sum ${sumaOk ? 'okv' : 'badv'}`}>{+suma.toFixed(2)} / 10</span></span>
      </div>
    </>
  );
}

/** Valida las ponderaciones igual que el servidor: todas cargadas, ninguna negativa y suma 10. */
export function errorPonderaciones(ponderaciones: string[]): string | undefined {
  if (ponderaciones.some((v) => v === '' || isNaN(parseFloat(v)))) return 'Debe asignar la ponderación de todos los ítems.';
  if (ponderaciones.some((v) => parseFloat(v) < 0)) return 'Las ponderaciones deben ser mayores o iguales a 0.';
  const suma = ponderaciones.reduce((a, b) => a + parseFloat(b), 0);
  if (Math.abs(suma - 10) > 0.001) return `La suma de las ponderaciones debe ser 10 (suma actual: ${+suma.toFixed(2)}).`;
  return undefined;
}
