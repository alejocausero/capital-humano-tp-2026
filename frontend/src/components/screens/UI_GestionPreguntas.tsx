'use client';

import { useRouter } from 'next/navigation';
import { useEffect, useState, type FormEvent } from 'react';
import type { PreguntaDTO } from '@/dto';
import type { Competencia, Factor } from '@/model';
import { ServiceFactory } from '@/services/ServiceFactory';
import { Ventana } from '@/components/ui/AppShell';
import { Alerta, Campo, ErrorCampo, Vacio, type Mensaje } from '@/components/ui/Feedback';
import { Icon } from '@/components/ui/Icon';
import { useUI } from '@/components/ui/UIProvider';
import { aMensaje, enMayusculas, porNombre } from '@/components/ui/util';

/** CU020 - Gestionar Preguntas (UI_GestionPreguntas del diagrama de secuencia). */
export function UI_GestionPreguntas() {
  const catalogo = ServiceFactory.getCatalogoService();
  const preguntas = ServiceFactory.getPreguntaService();
  const router = useRouter();
  const { abrirModal, cerrarModal, toast } = useUI();

  const [competencias, setCompetencias] = useState<Competencia[]>([]);
  const [factores, setFactores] = useState<Factor[]>([]);
  const [idComp, setIdComp] = useState('');
  const [idFact, setIdFact] = useState('');
  const [nombre, setNombre] = useState('');
  const [resultados, setResultados] = useState<PreguntaDTO[] | null>(null);
  const [seleccion, setSeleccion] = useState<number | null>(null);
  const [errCriterio, setErrCriterio] = useState('');
  const [errSeleccion, setErrSeleccion] = useState('');
  const [msg, setMsg] = useState<Mensaje | null>(null);
  const [ocupado, setOcupado] = useState(false);

  useEffect(() => {
    catalogo.obtenerCompetencias().then((c) => setCompetencias(c.sort(porNombre))).catch((e) => setMsg(aMensaje(e)));
  }, [catalogo]);

  const elegirCompetencia = async (v: string) => {
    setIdComp(v);
    setIdFact('');
    setFactores(v ? await catalogo.obtenerFactoresPorCompetencia(Number(v)) : []);
  };

  const buscar = async (e?: FormEvent) => {
    e?.preventDefault();
    setSeleccion(null);
    setErrSeleccion('');
    setMsg(null);
    if (!idComp && !idFact && !nombre.trim()) {
      setResultados(null);
      setErrCriterio('Debe ingresar al menos un criterio de búsqueda (Competencia, Factor o Nombre).');
      return;
    }
    setErrCriterio('');
    setOcupado(true);
    try {
      const r = await preguntas.buscarPreguntas(idComp ? Number(idComp) : undefined, idFact ? Number(idFact) : undefined, nombre.trim());
      setResultados(r.sort(porNombre));
    } catch (ex) {
      setResultados(null);
      setMsg(aMensaje(ex));
    } finally {
      setOcupado(false);
    }
  };

  const seleccionada = resultados?.find((p) => p.idPregunta === seleccion);

  const modificar = () => {
    if (!seleccionada) return setErrSeleccion('Debe seleccionar una pregunta.');
    abrirModal({
      tono: 'info',
      titulo: 'Modificar pregunta',
      cuerpo: <p style={{ margin: 0 }}>La modificación de la pregunta <b>{seleccionada.nombre}</b> no está disponible en esta versión.</p>,
      botones: [{ label: 'Aceptar', primario: true, onClick: cerrarModal }],
    });
  };

  const eliminar = () => {
    if (!seleccionada) return setErrSeleccion('Debe seleccionar una pregunta.');
    abrirModal({
      tono: 'err',
      titulo: 'Eliminar pregunta',
      cuerpo: (
        <>
          <p style={{ margin: 0 }}>¿Desea eliminar la pregunta <b>{seleccionada.nombre}</b>?</p>
          <p style={{ margin: 0, color: 'var(--muted)' }}>Dejará de estar disponible para nuevos cuestionarios.</p>
        </>
      ),
      botones: [
        { label: 'Cancelar', onClick: cerrarModal },
        {
          label: 'Eliminar',
          primario: true,
          onClick: async () => {
            cerrarModal();
            try {
              const r = await preguntas.bajaPregunta(seleccionada.idPregunta);
              setResultados((prev) => prev?.filter((p) => p.idPregunta !== seleccionada.idPregunta) ?? null);
              setSeleccion(null);
              setMsg({ t: 'ok', m: r?.mensaje || 'La pregunta ha sido eliminada del sistema.' });
            } catch (ex) {
              setMsg(aMensaje(ex));
            }
          },
        },
      ],
    });
  };

  const salir = () => {
    setIdComp(''); setIdFact(''); setNombre(''); setFactores([]);
    setResultados(null); setSeleccion(null); setMsg(null); setErrCriterio(''); setErrSeleccion('');
    toast('Se cerró la gestión de preguntas.');
  };

  return (
    <Ventana icono="preguntas" titulo="Gestión de preguntas" subtitulo="Busque, consulte y administre las preguntas de cada competencia.">
      <form className="card soft" onSubmit={buscar}>
        <div className="fields">
          <Campo id="comp" label="Competencia">
            <select id="comp" value={idComp} onChange={(e) => elegirCompetencia(e.target.value)}>
              <option value="">Seleccione una competencia</option>
              {competencias.map((c) => <option key={c.idCompetencia} value={c.idCompetencia}>{c.nombre}</option>)}
            </select>
          </Campo>
          <Campo id="fact" label="Factor">
            <select id="fact" value={idFact} disabled={!idComp} onChange={(e) => setIdFact(e.target.value)}>
              <option value="">{idComp ? 'Seleccione un factor' : 'Primero elija una competencia'}</option>
              {factores.map((f) => <option key={f.idFactor} value={f.idFactor}>{f.nombre}</option>)}
            </select>
          </Campo>
          <Campo id="nom" label="Nombre">
            <input id="nom" type="text" className="upper" value={nombre} onChange={enMayusculas(setNombre)} placeholder="Ingrese un nombre de pregunta" />
          </Campo>
        </div>
        <div className="row between">
          <ErrorCampo texto={errCriterio} />
          <span />
          <button className="btn pri" type="submit" disabled={ocupado}><Icon name="search" />Buscar</button>
        </div>
      </form>

      <Alerta msg={msg} />

      {resultados && (
        <div className="stack">
          <h3 className="sec-title">Resultados <small>{resultados.length} pregunta{resultados.length === 1 ? '' : 's'}</small></h3>
          {resultados.length ? (
            <div className="grid-wrap">
              <table className="grid">
                <thead><tr><th className="chk" /><th>Competencia</th><th>Factor</th><th>Pregunta</th><th>Opción de respuesta</th></tr></thead>
                <tbody>
                  {resultados.map((p) => (
                    <tr key={p.idPregunta} className={`clickable${seleccion === p.idPregunta ? ' sel' : ''}`} onClick={() => { setSeleccion(p.idPregunta); setErrSeleccion(''); }}>
                      <td className="chk"><input type="radio" name="pregunta" aria-label={`Seleccionar ${p.nombre}`} checked={seleccion === p.idPregunta} onChange={() => setSeleccion(p.idPregunta)} /></td>
                      <td>{p.competencia}</td>
                      <td>{p.factor}</td>
                      <td><b>{p.nombre}</b><span className="note clamp" style={{ color: 'var(--muted)' }}>{p.textoPregunta}</span></td>
                      <td>{p.opcionRespuesta}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          ) : (
            <Vacio texto="No se encontraron preguntas para los criterios ingresados." icono="search" />
          )}
          <ErrorCampo texto={errSeleccion} />
        </div>
      )}

      <div className="row between">
        <div className="row">
          {resultados && <>
            <button className="btn danger" onClick={eliminar}><Icon name="trash" />Eliminar</button>
            <button className="btn" onClick={modificar}><Icon name="edit" />Modificar</button>
          </>}
          <button className="btn" onClick={() => router.push('/preguntas/nueva')}><Icon name="plus" />Nuevo</button>
        </div>
        <button className="btn" onClick={salir}><Icon name="exit" />Salir</button>
      </div>
    </Ventana>
  );
}
