'use client';

import { useEffect, useState, type FormEvent } from 'react';
import type { EvaluacionDTO, OrdenMeritoDTO, PuestoDTO } from '@/dto';
import type { Empresa } from '@/model';
import { ServiceFactory } from '@/services/ServiceFactory';
import { Ventana } from '@/components/ui/AppShell';
import { Alerta, Campo, ErrorCampo, Pill, Vacio, type Mensaje } from '@/components/ui/Feedback';
import { Icon } from '@/components/ui/Icon';
import { useUI } from '@/components/ui/UIProvider';
import { aMensaje, enMayusculas, porNombre } from '@/components/ui/util';
import { UI_ResultadoOrdenMerito } from './UI_ResultadoOrdenMerito';

type Fase = 'buscar' | 'evaluaciones' | 'resultado';
const SUBTITULOS: Record<Fase, string> = {
  buscar: 'Busque el puesto para el que desea emitir el orden de mérito.',
  evaluaciones: 'Elija las evaluaciones a incluir en el orden de mérito.',
  resultado: 'Listado de candidatos evaluados para el puesto.',
};

/** CU028 - Emitir Orden de Mérito (UI_EmitirOrdenMerito del diagrama de secuencia). */
export function UI_EmitirOrdenMerito() {
  const catalogo = ServiceFactory.getCatalogoService();
  const ordenMerito = ServiceFactory.getOrdenMeritoService();
  const { abrirModal, cerrarModal, toast } = useUI();

  const [fase, setFase] = useState<Fase>('buscar');
  const [empresas, setEmpresas] = useState<Empresa[]>([]);
  const [idEmpresa, setIdEmpresa] = useState('');
  const [nombre, setNombre] = useState('');
  const [codigo, setCodigo] = useState('');
  const [puestos, setPuestos] = useState<PuestoDTO[] | null>(null);
  const [seleccion, setSeleccion] = useState<string | null>(null);
  const [evaluaciones, setEvaluaciones] = useState<EvaluacionDTO[]>([]);
  const [todas, setTodas] = useState(true);
  const [elegidas, setElegidas] = useState<number[]>([]);
  const [resultado, setResultado] = useState<OrdenMeritoDTO | null>(null);
  const [errCriterio, setErrCriterio] = useState('');
  const [msg, setMsg] = useState<Mensaje | null>(null);
  const [ocupado, setOcupado] = useState(false);

  useEffect(() => {
    catalogo.obtenerEmpresas().then((e) => setEmpresas(e.sort(porNombre))).catch((e) => setMsg(aMensaje(e)));
  }, [catalogo]);

  const puesto = puestos?.find((p) => p.codigo === seleccion) || null;

  const buscar = async (e: FormEvent) => {
    e.preventDefault();
    setSeleccion(null); setMsg(null);
    if (!idEmpresa && !nombre.trim() && !codigo.trim()) {
      setPuestos(null);
      return setErrCriterio('Debe completar al menos un criterio de búsqueda (Empresa, Nombre del puesto o Código).');
    }
    setErrCriterio('');
    setOcupado(true);
    try {
      setPuestos(await ordenMerito.buscarPuestosConEvaluaciones(codigo.trim(), nombre.trim(), idEmpresa ? Number(idEmpresa) : undefined));
    } catch (ex) {
      setPuestos(null); setMsg(aMensaje(ex));
    } finally {
      setOcupado(false);
    }
  };

  const verEvaluaciones = async () => {
    if (!seleccion) return setMsg({ t: 'err', m: 'Debe seleccionar un puesto de la grilla.' });
    setOcupado(true);
    try {
      setEvaluaciones(await ordenMerito.obtenerEvaluacionesDePuesto(seleccion));
      setTodas(true); setElegidas([]); setMsg(null); setFase('evaluaciones');
    } catch (ex) {
      // Flujo 6.A: el puesto no posee evaluaciones.
      abrirModal({ tono: 'err', titulo: 'Orden de mérito', cuerpo: <p style={{ margin: 0 }}>{aMensaje(ex).m}</p>, botones: [{ label: 'Aceptar', primario: true, onClick: cerrarModal }] });
    } finally {
      setOcupado(false);
    }
  };

  // "Todas" se representa con todas=true y elegidas vacía; al desmarcar una se pasa a la lista explícita.
  const alternar = (id: number) => {
    const actuales = todas ? evaluaciones.map((e) => e.idEvaluacion) : elegidas;
    const nuevas = actuales.includes(id) ? actuales.filter((x) => x !== id) : [...actuales, id];
    const completas = nuevas.length === evaluaciones.length;
    setTodas(completas);
    setElegidas(completas ? [] : nuevas);
  };

  const emitir = async () => {
    if (!todas && !elegidas.length) return setMsg({ t: 'err', m: 'Debe seleccionar al menos una evaluación.' });
    setOcupado(true);
    try {
      setResultado(await ordenMerito.emitirOrdenMerito(seleccion!, todas ? [] : elegidas, 'CONSULTOR'));
      setMsg(null); setFase('resultado');
    } catch (ex) {
      setMsg(aMensaje(ex));
    } finally {
      setOcupado(false);
    }
  };

  const cancelar = () => {
    setFase('buscar'); setIdEmpresa(''); setNombre(''); setCodigo(''); setPuestos(null); setSeleccion(null); setMsg(null); setErrCriterio('');
    toast('Se canceló la emisión del orden de mérito.');
  };

  return (
    <Ventana icono="merito" titulo="Emitir orden de mérito" subtitulo={SUBTITULOS[fase]}>
      {fase === 'resultado' && resultado && <UI_ResultadoOrdenMerito orden={resultado} onCerrar={() => { setFase('buscar'); setResultado(null); }} />}

      {fase === 'evaluaciones' && puesto && (
        <>
          <div className="summary">
            <div><span>Código</span><b className="mono">{puesto.codigo}</b></div>
            <div><span>Nombre del puesto</span><b>{puesto.nombre}</b></div>
            <div><span>Empresa</span><b>{puesto.empresa}</b></div>
            <div><span>Candidatos</span><b>{puesto.cantidadCandidatos}</b></div>
            <div><span>Evaluaciones completas</span><b>{puesto.evaluacionesCompletas}</b></div>
          </div>
          <div className="stack">
            <div className="row between">
              <h3 className="sec-title">Evaluaciones</h3>
              <label className="row" style={{ gap: 8, fontSize: 13, fontWeight: 600, cursor: 'pointer' }}>
                Seleccionar todas las opciones
                <input type="checkbox" checked={todas} onChange={(e) => { setTodas(e.target.checked); setElegidas(e.target.checked ? [] : evaluaciones.map((x) => x.idEvaluacion)); }} />
              </label>
            </div>
            <div className="grid-wrap">
              <table className="grid">
                <thead><tr><th>Candidato</th><th>Documento</th><th>Estado</th><th>Finalización</th><th className="chk">Incluir</th></tr></thead>
                <tbody>
                  {evaluaciones.map((e) => {
                    const incluida = todas || elegidas.includes(e.idEvaluacion);
                    return (
                      <tr key={e.idEvaluacion} className={`clickable${incluida ? ' sel' : ''}`} onClick={() => alternar(e.idEvaluacion)}>
                        <td><b>{e.apellidoCandidato}</b>, {e.nombreCandidato}</td>
                        <td>{e.tipoDocumento} {e.nroDocumento}</td>
                        <td><Pill estado={e.estado} /></td>
                        <td>{e.fechaFinalizacion || '—'}</td>
                        <td className="chk"><input type="checkbox" aria-label={`Incluir evaluación de ${e.apellidoCandidato}`} checked={incluida} onChange={() => alternar(e.idEvaluacion)} onClick={(ev) => ev.stopPropagation()} /></td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          </div>
          <Alerta msg={msg} />
          <div className="row end">
            <button className="btn" onClick={() => { setFase('buscar'); setMsg(null); }}><Icon name="left" />Volver</button>
            <button className="btn pri" onClick={emitir} disabled={ocupado}><Icon name="merito" />Emitir orden de mérito</button>
          </div>
        </>
      )}

      {fase === 'buscar' && (
        <>
          <form className="card soft" onSubmit={buscar}>
            <div className="fields">
              <Campo id="emp" label="Empresa">
                <select id="emp" value={idEmpresa} onChange={(e) => setIdEmpresa(e.target.value)}>
                  <option value="">Seleccione una empresa</option>
                  {empresas.map((e) => <option key={e.idEmpresa} value={e.idEmpresa}>{e.nombre}</option>)}
                </select>
              </Campo>
              <Campo id="nomp" label="Nombre del puesto">
                <input id="nomp" type="text" className="upper" value={nombre} onChange={enMayusculas(setNombre)} placeholder="Ingrese el nombre del puesto" />
              </Campo>
              <Campo id="cod" label="Código">
                <input id="cod" type="text" className="upper mono" value={codigo} onChange={enMayusculas(setCodigo)} placeholder="Código" />
              </Campo>
            </div>
            {/* El mensaje ocupa el espacio libre y el botón Buscar queda fijo a la derecha, haya o no error. */}
            <div className="row" style={{ flexWrap: 'nowrap' }}>
              <div style={{ flex: 1, minWidth: 0 }}><ErrorCampo texto={errCriterio} /></div>
              <button style={{ flexShrink: 0 }} className="btn pri" type="submit" disabled={ocupado}><Icon name="search" />Buscar</button>
            </div>
          </form>
          <Alerta msg={msg} />
          {puestos && (puestos.length ? (
            <div className="grid-wrap">
              <table className="grid">
                <thead><tr><th className="chk" /><th>Código</th><th>Nombre del puesto</th><th>Empresa</th><th className="num">Candidatos</th><th className="num">Evaluaciones completas</th></tr></thead>
                <tbody>
                  {puestos.map((p) => (
                    <tr key={p.codigo} className={`clickable${seleccion === p.codigo ? ' sel' : ''}`} onClick={() => { setSeleccion(p.codigo); setMsg(null); }}>
                      <td className="chk"><input type="radio" name="puesto" aria-label={`Seleccionar ${p.codigo}`} checked={seleccion === p.codigo} onChange={() => setSeleccion(p.codigo)} /></td>
                      <td className="mono">{p.codigo}</td>
                      <td>{p.nombre}</td>
                      <td>{p.empresa}</td>
                      <td className="num">{p.cantidadCandidatos}</td>
                      <td className="num">{p.evaluacionesCompletas}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          ) : <Vacio texto="No hay puestos que coincidan con los criterios." icono="search" />)}
          <div className="row end">
            <button className="btn" onClick={cancelar}>Cancelar</button>
            {puestos && puestos.length > 0 && <button className="btn pri" onClick={verEvaluaciones} disabled={ocupado}><Icon name="merito" />Emitir orden de mérito</button>}
          </div>
        </>
      )}
    </Ventana>
  );
}
