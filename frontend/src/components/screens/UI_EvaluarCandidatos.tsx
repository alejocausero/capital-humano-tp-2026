'use client';

import { useState, type FormEvent } from 'react';
import type { CandidatoGestionDTO, PuestoDTO } from '@/dto';
import { ServiceFactory } from '@/services/ServiceFactory';
import { Ventana } from '@/components/ui/AppShell';
import { Alerta, Campo, ErrorCampo, Pill, Vacio, type Mensaje } from '@/components/ui/Feedback';
import { Icon } from '@/components/ui/Icon';
import { useUI } from '@/components/ui/UIProvider';
import { aMensaje, enMayusculas } from '@/components/ui/util';
import { UI_SeleccionFuncionEmpresa } from './UI_SeleccionFuncionEmpresa';
import { UI_ListaCandidatosParaEvaluar } from './UI_ListaCandidatosParaEvaluar';

const PASOS = ['Candidatos', 'Función y empresa', 'Candidatos a evaluar'];
const SUBTITULOS = ['Busque y seleccione los candidatos a evaluar.', 'Seleccione la función o puesto y la empresa.', 'Revise la lista y genere las claves de ingreso.'];
const tieneActivo = (c: CandidatoGestionDTO) => c.estadoCuestionario === 'Activo' || c.estadoCuestionario === 'En Proceso';

/** CU025 - Evaluar a Candidatos (UI_EvaluarCandidatos del diagrama de secuencia). Pasos 1 a 6. */
export function UI_EvaluarCandidatos() {
  const evaluaciones = ServiceFactory.getEvaluacionService();
  const { toast } = useUI();

  const [paso, setPaso] = useState(1);
  const [apellido, setApellido] = useState('');
  const [nombre, setNombre] = useState('');
  const [nro, setNro] = useState('');
  const [resultados, setResultados] = useState<CandidatoGestionDTO[] | null>(null);
  const [marcados, setMarcados] = useState<number[]>([]);
  const [lista, setLista] = useState<CandidatoGestionDTO[]>([]);
  const [marcadosLista, setMarcadosLista] = useState<number[]>([]);
  const [conflictos, setConflictos] = useState<number[]>([]);
  const [errSeleccion, setErrSeleccion] = useState('');
  const [msg, setMsg] = useState<Mensaje | null>(null);
  const [ocupado, setOcupado] = useState(false);
  const [puesto, setPuesto] = useState<PuestoDTO | null>(null);
  const [idEmpresa, setIdEmpresa] = useState('');

  const reiniciar = (aviso?: string) => {
    setPaso(1); setApellido(''); setNombre(''); setNro(''); setResultados(null); setMarcados([]); setLista([]);
    setMarcadosLista([]); setConflictos([]); setErrSeleccion(''); setMsg(null); setPuesto(null); setIdEmpresa('');
    if (aviso) toast(aviso);
  };

  const buscar = async (e: FormEvent) => {
    e.preventDefault();
    setMsg(null); setMarcados([]); setErrSeleccion('');
    if (nro.trim() && !/^\d+$/.test(nro.trim())) return setMsg({ t: 'err', m: 'El número de candidato debe ser numérico.' });
    setOcupado(true);
    try {
      const r = await evaluaciones.buscarCandidatos(apellido.trim(), nombre.trim(), nro.trim() ? Number(nro) : undefined);
      setResultados(r.sort((a, b) => a.apellido.localeCompare(b.apellido)));
    } catch (ex) {
      setResultados(null); setMsg(aMensaje(ex));
    } finally {
      setOcupado(false);
    }
  };

  const alternar = (set: (f: (prev: number[]) => number[]) => void, n: number) => {
    set((prev) => (prev.includes(n) ? prev.filter((x) => x !== n) : [...prev, n]));
    setErrSeleccion('');
  };

  const agregar = () => {
    if (!marcados.length) return setErrSeleccion('Se deben seleccionar uno o más candidatos.');
    const nuevos = (resultados || []).filter((c) => marcados.includes(c.nroCandidato) && !lista.some((x) => x.nroCandidato === c.nroCandidato));
    setLista([...lista, ...nuevos]); setMarcados([]); setMsg(null);
  };

  const quitar = () => {
    if (!marcadosLista.length) return setErrSeleccion('Marque en «Candidatos a evaluar» los candidatos a quitar.');
    setLista(lista.filter((c) => !marcadosLista.includes(c.nroCandidato)));
    setConflictos(conflictos.filter((n) => !marcadosLista.includes(n)));
    setMarcadosLista([]); setMsg(null);
  };

  const siguiente = () => {
    if (!lista.length) return setErrSeleccion('Se deben seleccionar uno o más candidatos.');
    const c = lista.filter(tieneActivo).map((x) => x.nroCandidato);
    setConflictos(c);
    if (c.length) return setMsg({ t: 'err', m: 'Hay candidatos con un cuestionario activo o en proceso. Quítelos de la lista para continuar.' });
    setMsg(null); setPaso(2);
  };

  const fila = (c: CandidatoGestionDTO, marcado: boolean, onToggle: () => void, conflicto: boolean) => (
    <tr key={c.nroCandidato} className={`clickable${conflicto ? ' conflict' : marcado ? ' sel' : ''}`} onClick={onToggle}>
      <td className="chk"><input type="checkbox" aria-label={`Seleccionar ${c.apellido}`} checked={marcado} onChange={onToggle} onClick={(e) => e.stopPropagation()} /></td>
      <td className="num mono">{c.nroCandidato}</td>
      <td>{c.nombre}</td>
      <td>{c.apellido}{conflicto && <span className="note">Posee un cuestionario activo o en proceso</span>}</td>
      <td>{c.tipoDocumento} {c.nroDocumento}</td>
      <td><Pill estado={c.estadoCuestionario} /></td>
    </tr>
  );
  const cabecera = <thead><tr><th className="chk" /><th className="num">N° de candidato</th><th>Nombre</th><th>Apellido</th><th>Documento</th><th>Cuestionario</th></tr></thead>;

  const stepper = (
    <ol className="steps">
      {PASOS.map((p, i) => (
        <li key={p} className={i + 1 === paso ? 'on' : i + 1 < paso ? 'done' : ''}><span className="n">{i + 1 < paso ? '✓' : i + 1}</span>{p}</li>
      ))}
    </ol>
  );

  return (
    <Ventana icono="evaluar" titulo="Evaluación de candidatos" subtitulo={SUBTITULOS[paso - 1]}>
      {stepper}
      {paso === 1 && (
        <>
          <form className="card soft" onSubmit={buscar}>
            <div className="fields">
              <Campo id="ape" label="Apellido"><input id="ape" type="text" className="upper" value={apellido} onChange={enMayusculas(setApellido)} placeholder="Ingrese apellido" /></Campo>
              <Campo id="nomc" label="Nombre"><input id="nomc" type="text" className="upper" value={nombre} onChange={enMayusculas(setNombre)} placeholder="Ingrese nombre" /></Campo>
              <Campo id="nro" label="Número de candidato"><input id="nro" type="text" inputMode="numeric" value={nro} onChange={(e) => setNro(e.target.value)} placeholder="Ingrese número" /></Campo>
            </div>
            <div className="row end"><button className="btn pri" type="submit" disabled={ocupado}><Icon name="search" />Buscar</button></div>
          </form>
          <Alerta msg={msg} />
          <div className="stack">
            <h3 className="sec-title">Resultados de búsqueda</h3>
            {resultados === null ? <Vacio texto="Ingrese los criterios y presione Buscar." icono="search" />
              : resultados.length ? (
                <div className="grid-wrap"><table className="grid">{cabecera}<tbody>
                  {resultados.map((c) => fila(c, marcados.includes(c.nroCandidato), () => alternar(setMarcados, c.nroCandidato), false))}
                </tbody></table></div>
              ) : <Vacio texto="No se encontraron candidatos." icono="search" />}
            <ErrorCampo texto={errSeleccion} />
          </div>
          <div className="row end">
            <button className="btn" onClick={quitar}>Quitar</button>
            <button className="btn pri" onClick={agregar}><Icon name="down" />Agregar</button>
          </div>
          <div className="stack">
            <h3 className="sec-title">Candidatos a evaluar <small>{lista.length}</small></h3>
            {lista.length ? (
              <div className="grid-wrap"><table className="grid">{cabecera}<tbody>
                {lista.map((c) => fila(c, marcadosLista.includes(c.nroCandidato), () => alternar(setMarcadosLista, c.nroCandidato), conflictos.includes(c.nroCandidato)))}
              </tbody></table></div>
            ) : <Vacio texto="Todavía no se agregaron candidatos." icono="evaluar" />}
          </div>
          <div className="row end">
            <button className="btn" onClick={() => reiniciar('Se canceló la evaluación de candidatos.')}>Cancelar</button>
            <button className="btn pri" onClick={siguiente}>Siguiente<Icon name="right" /></button>
          </div>
        </>
      )}
      {paso === 2 && (
        <UI_SeleccionFuncionEmpresa
          puesto={puesto}
          idEmpresa={idEmpresa}
          onCambiar={(p, e) => { setPuesto(p); setIdEmpresa(e); }}
          onAtras={() => setPaso(1)}
          onCancelar={(aviso) => reiniciar(aviso)}
          onSiguiente={() => setPaso(3)}
        />
      )}
      {paso === 3 && puesto && (
        <UI_ListaCandidatosParaEvaluar
          candidatos={lista}
          puesto={puesto}
          idEmpresa={idEmpresa}
          onAtras={() => setPaso(2)}
          onCancelar={() => reiniciar('Se canceló la evaluación de candidatos.')}
          onTerminar={() => reiniciar('Evaluación de candidatos finalizada.')}
        />
      )}
    </Ventana>
  );
}
