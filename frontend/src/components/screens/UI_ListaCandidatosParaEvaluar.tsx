'use client';

import { useState } from 'react';
import type { CandidatoGestionDTO, PuestoDTO } from '@/dto';
import { ServiceFactory } from '@/services/ServiceFactory';
import { Alerta, type Mensaje } from '@/components/ui/Feedback';
import { Icon } from '@/components/ui/Icon';
import { useUI } from '@/components/ui/UIProvider';
import { aMensaje } from '@/components/ui/util';

interface Props {
  candidatos: CandidatoGestionDTO[];
  puesto: PuestoDTO;
  idEmpresa: string;
  onAtras: () => void;
  onCancelar: () => void;
  onTerminar: () => void;
}

/** CU025 Pasos 11 a 18 - lista de candidatos, generación de claves y exportación a Excel (UI_ListaCandidatosParaEvaluar). */
export function UI_ListaCandidatosParaEvaluar({ candidatos, puesto, idEmpresa, onAtras, onCancelar, onTerminar }: Props) {
  const evaluaciones = ServiceFactory.getEvaluacionService();
  const { abrirModal, cerrarModal } = useUI();
  const [generados, setGenerados] = useState<CandidatoGestionDTO[] | null>(null);
  const [msg, setMsg] = useState<Mensaje | null>(null);
  const [ocupado, setOcupado] = useState(false);

  const exportar = async (lista: CandidatoGestionDTO[]) => {
    cerrarModal();
    try {
      const { archivo, nombre } = await evaluaciones.exportarCandidatosExcel(lista, puesto.nombre);
      const a = document.createElement('a');
      a.href = URL.createObjectURL(archivo);
      a.download = nombre;
      document.body.appendChild(a);
      a.click();
      a.remove();
      setTimeout(() => URL.revokeObjectURL(a.href), 4000);
      setMsg({ t: 'ok', m: `Se descargó el archivo ${nombre}.` });
    } catch (ex) {
      setMsg(aMensaje(ex));
    }
  };

  const preguntarExportar = (lista: CandidatoGestionDTO[]) =>
    abrirModal({
      tono: 'info',
      titulo: 'Exportar datos',
      cuerpo: <p style={{ margin: 0 }}>¿Desea exportar la lista de candidatos con sus claves a un archivo Excel?</p>,
      botones: [
        { label: 'No', onClick: cerrarModal },
        { label: 'Sí', primario: true, onClick: () => exportar(lista) },
      ],
    });

  // Paso 13: genera evaluaciones, cuestionarios Activos y las claves de ingreso.
  const finalizar = async () => {
    setOcupado(true);
    try {
      const r = await evaluaciones.iniciarEvaluacion(candidatos.map((c) => c.nroCandidato), puesto.codigo, Number(idEmpresa) || 0);
      setGenerados(r);
      setMsg({ t: 'ok', m: `Se generaron ${r.length} evaluaciones con su clave de ingreso.` });
      preguntarExportar(r);
    } catch (ex) {
      setMsg(aMensaje(ex));
    } finally {
      setOcupado(false);
    }
  };

  const filas = generados || candidatos;
  return (
    <>
      <div className="summary">
        <div><span>Función</span><b>{puesto.codigo} · {puesto.nombre}</b></div>
        <div><span>Empresa</span><b>{puesto.empresa}</b></div>
        <div><span>Candidatos</span><b>{candidatos.length}</b></div>
      </div>
      <Alerta msg={msg} />
      <div className="stack">
        <h3 className="sec-title">Lista de candidatos a evaluar</h3>
        <div className="grid-wrap">
          <table className="grid">
            <thead><tr><th>Apellido</th><th>Nombre</th><th>Tipo documento</th><th>N° de documento</th><th>Clave de ingreso</th></tr></thead>
            <tbody>
              {filas.map((c) => (
                <tr key={c.nroCandidato}>
                  <td>{c.apellido}</td>
                  <td>{c.nombre}</td>
                  <td>{c.tipoDocumento}</td>
                  <td className="mono">{c.nroDocumento}</td>
                  <td>{generados ? <span className="key">{c.claveIngreso}</span> : <span style={{ color: 'var(--muted)' }}>Se genera al finalizar</span>}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
      <div className="row end">
        {generados ? (
          <>
            <button className="btn" onClick={() => preguntarExportar(generados)}><Icon name="download" />Exportar a Excel</button>
            <button className="btn pri" onClick={onTerminar}><Icon name="check" />Terminar</button>
          </>
        ) : (
          <>
            <button className="btn" onClick={onAtras}><Icon name="left" />Atrás</button>
            <button className="btn" onClick={onCancelar}>Cancelar</button>
            <button className="btn pri" onClick={finalizar} disabled={ocupado}><Icon name="key" />Finalizar</button>
          </>
        )}
      </div>
    </>
  );
}
