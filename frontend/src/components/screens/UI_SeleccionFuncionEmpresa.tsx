'use client';

import { useEffect, useState } from 'react';
import type { PuestoDTO } from '@/dto';
import type { Empresa } from '@/model';
import { ServiceFactory } from '@/services/ServiceFactory';
import { Alerta, Campo, Vacio, type Mensaje } from '@/components/ui/Feedback';
import { Icon } from '@/components/ui/Icon';
import { useUI } from '@/components/ui/UIProvider';
import { aMensaje, porNombre } from '@/components/ui/util';

interface Props {
  puesto: PuestoDTO | null;
  idEmpresa: string;
  onCambiar: (puesto: PuestoDTO | null, idEmpresa: string) => void;
  onAtras: () => void;
  onCancelar: (aviso: string) => void;
  onSiguiente: () => void;
}

/** CU025 Pasos 7 a 10 - selección de función/puesto y empresa (UI_SeleccionFuncionEmpresa del diagrama). */
export function UI_SeleccionFuncionEmpresa({ puesto, idEmpresa, onCambiar, onAtras, onCancelar, onSiguiente }: Props) {
  const catalogo = ServiceFactory.getCatalogoService();
  const evaluaciones = ServiceFactory.getEvaluacionService();
  const { abrirModal, cerrarModal } = useUI();

  const [puestos, setPuestos] = useState<PuestoDTO[]>([]);
  const [empresas, setEmpresas] = useState<Empresa[]>([]);
  const [errFuncion, setErrFuncion] = useState('');
  const [msg, setMsg] = useState<Mensaje | null>(null);

  // Al abrir la pantalla se carga la lista de puestos y de empresas.
  useEffect(() => {
    Promise.all([catalogo.obtenerPuestos(), catalogo.obtenerEmpresas()])
      .then(([p, e]) => { setPuestos(p.sort((a, b) => a.codigo.localeCompare(b.codigo))); setEmpresas(e.sort(porNombre)); })
      .catch((e) => setMsg(aMensaje(e)));
  }, [catalogo]);

  const elegirPuesto = async (codigo: string) => {
    const p = puestos.find((x) => x.codigo === codigo) || null;
    setErrFuncion('');
    onCambiar(p, p ? String(p.idEmpresa) : idEmpresa);
    if (!p) return;
    // Paso 9: validar que las competencias del puesto puedan evaluarse (accede a datos en el backend).
    try {
      await evaluaciones.validarCompetenciasEvaluables(p.codigo);
    } catch (ex) {
      const m = /evaluadas:\s*(.*)$/i.exec(aMensaje(ex).m);
      const invalidas = m ? m[1].split(';').map((x) => x.trim()).filter(Boolean) : [];
      abrirModal({
        tono: 'err',
        titulo: 'Error de validación',
        cuerpo: invalidas.length ? (
          <>
            <p style={{ margin: 0 }}>La función seleccionada posee competencias que no pueden ser evaluadas por falta de factores o preguntas:</p>
            <ul>{invalidas.map((x) => <li key={x}>{x}</li>)}</ul>
          </>
        ) : <p style={{ margin: 0 }}>{aMensaje(ex).m}</p>,
        botones: [{ label: 'Aceptar', primario: true, onClick: () => { cerrarModal(); onCancelar('No es posible evaluar candidatos para la función seleccionada.'); } }],
      });
    }
  };

  const siguiente = () => {
    if (!puesto) return setErrFuncion('No se ha seleccionado ninguna función');
    onSiguiente();
  };

  return (
    <>
      <div className="card soft">
        <div className="fields">
          <Campo id="puesto" label="Función o puesto" obligatorio error={errFuncion}>
            <select id="puesto" className={errFuncion ? 'bad' : ''} value={puesto?.codigo || ''} onChange={(e) => elegirPuesto(e.target.value)}>
              <option value="">Seleccione función o puesto</option>
              {puestos.map((p) => <option key={p.codigo} value={p.codigo}>{p.codigo} · {p.nombre}</option>)}
            </select>
          </Campo>
          <Campo id="emp" label="Empresa">
            <select id="emp" value={idEmpresa} onChange={(e) => onCambiar(puesto, e.target.value)}>
              <option value="">Seleccione una empresa</option>
              {empresas.map((e) => <option key={e.idEmpresa} value={e.idEmpresa}>{e.nombre}</option>)}
            </select>
          </Campo>
        </div>
      </div>
      <Alerta msg={msg} />
      <div className="stack">
        <h3 className="sec-title">Competencias asociadas a <em>{puesto ? puesto.nombre : 'la función'}</em></h3>
        {puesto ? (
          <div className="grid-wrap">
            <table className="grid">
              <thead><tr><th>Competencia</th><th className="num">Ponderación</th></tr></thead>
              <tbody>
                {puesto.competencias.map((c) => (
                  <tr key={c.idCompetencia}><td>{c.nombreCompetencia}</td><td className="num score">{Number(c.ponderacionRequerida).toFixed(2)}</td></tr>
                ))}
              </tbody>
            </table>
          </div>
        ) : <Vacio texto="Seleccione una función para ver sus competencias." icono="merito" />}
      </div>
      <div className="row between">
        <button className="btn" onClick={onAtras}><Icon name="left" />Atrás</button>
        <div className="row">
          <button className="btn" onClick={() => onCancelar('Se canceló la evaluación de candidatos.')}>Cancelar</button>
          <button className="btn pri" onClick={siguiente}>Siguiente<Icon name="right" /></button>
        </div>
      </div>
    </>
  );
}
