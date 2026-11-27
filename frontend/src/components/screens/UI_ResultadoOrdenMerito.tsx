'use client';

import type { OrdenMeritoDTO, OrdenMeritoItemDTO } from '@/dto';
import { Pill, Vacio } from '@/components/ui/Feedback';
import { Icon, type IconName } from '@/components/ui/Icon';

interface Props {
  orden: OrdenMeritoDTO;
  onCerrar: () => void;
}

function DatosAdicionales({ e }: { e: OrdenMeritoItemDTO }) {
  return (
    <div className="datos">
      Inicio {e.fechaInicio || '—'}<br />
      {e.estado === 'Completo' ? `Fin ${e.fechaFin || '—'}` : `Último ingreso ${e.ultimoIngreso || '—'}`}<br />
      Accesos {e.cantidadAccesos ?? 0}
    </div>
  );
}

function Tabla({ filas, conPosicion, conPuntaje, conEstado }: { filas: OrdenMeritoItemDTO[]; conPosicion?: boolean; conPuntaje?: boolean; conEstado?: boolean }) {
  if (!filas.length) return <Vacio texto="Sin candidatos en este grupo." />;
  return (
    <div className="grid-wrap">
      <table className="grid">
        <thead>
          <tr>
            {conPosicion && <th className="num">N°</th>}
            <th>Tipo de documento</th><th>Número de documento</th><th>Apellido</th><th>Nombre</th>
            {conEstado && <th>Estado</th>}
            {conPuntaje && <th className="num">Puntaje obtenido</th>}
            <th>Datos adicionales</th>
          </tr>
        </thead>
        <tbody>
          {filas.map((e) => (
            <tr key={e.nroCandidato}>
              {conPosicion && <td className="num"><span className="rank">{e.posicion}</span></td>}
              <td>{e.tipoDocumento}</td>
              <td className="mono">{e.nroDocumento}</td>
              <td><b>{e.apellido}</b></td>
              <td>{e.nombre}</td>
              {conEstado && <td><Pill estado={e.estado} /></td>}
              {conPuntaje && <td className="num score">{e.puntajeTotal != null ? Number(e.puntajeTotal).toFixed(2) : '—'}</td>}
              <td><DatosAdicionales e={e} /></td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

function Grupo({ tono, icono, titulo, cantidad, children }: { tono: string; icono: IconName; titulo: string; cantidad: number; children: React.ReactNode }) {
  return (
    <div className="stack">
      <h3 className={`group-h ${tono}`}><Icon name={icono} />{titulo} <span className="count">{cantidad}</span></h3>
      {children}
    </div>
  );
}

/** CU028 Pasos 7 a 10 - listado del orden de mérito e impresión (UI_ResultadoOrdenMerito del diagrama). */
export function UI_ResultadoOrdenMerito({ orden: r, onCerrar }: Props) {
  const resto = [...(r.restoPorEstado || [])].sort((a, b) => (a.estado || '').localeCompare(b.estado || ''));
  return (
    <>
      <div className="summary">
        <div><span>Puesto</span><b>{r.codigoPuesto} · {r.puesto}</b></div>
        <div><span>Empresa</span><b>{r.empresa}</b></div>
        <div><span>Emisión</span><b>{r.fechaEmision} {(r.horaEmision || '').slice(0, 5)}</b></div>
        <div><span>Emisor</span><b>{r.emisor}</b></div>
      </div>
      <Grupo tono="ok" icono="check" titulo="Candidatos aprobados" cantidad={r.aprobados.length}>
        <Tabla filas={r.aprobados} conPosicion conPuntaje />
      </Grupo>
      <Grupo tono="err" icono="x" titulo="Candidatos que no alcanzaron las ponderaciones mínimas" cantidad={r.noAlcanzaron.length}>
        <Tabla filas={r.noAlcanzaron} conPuntaje />
      </Grupo>
      <Grupo tono="warn" icono="alert" titulo="Candidatos con cuestionarios incompletos" cantidad={resto.length}>
        <Tabla filas={resto} conEstado />
      </Grupo>
      <div className="row end noprint">
        <button className="btn" onClick={onCerrar}>Cancelar</button>
        <button className="btn pri" onClick={() => window.print()}><Icon name="printer" />Imprimir</button>
      </div>
    </>
  );
}
