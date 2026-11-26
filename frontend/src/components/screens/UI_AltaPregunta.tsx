'use client';

import { useRouter } from 'next/navigation';
import { useEffect, useState } from 'react';
import type { Competencia, Factor, OpcionRespuesta } from '@/model';
import { ServiceFactory } from '@/services/ServiceFactory';
import { Ventana } from '@/components/ui/AppShell';
import { Alerta, Campo, type Mensaje } from '@/components/ui/Feedback';
import { GrillaPonderaciones, errorPonderaciones } from '@/components/ui/GrillaPonderaciones';
import { Icon } from '@/components/ui/Icon';
import { useUI } from '@/components/ui/UIProvider';
import { VALIDACION, aMensaje, enMayusculas, porNombre } from '@/components/ui/util';

type Errores = Partial<Record<'comp' | 'fact' | 'opc' | 'nom' | 'txt' | 'desc' | 'pond', string>>;

/** CU021 - Dar de Alta Pregunta (UI_AltaPregunta del diagrama de secuencia), con CU033 Generar con IA. */
export function UI_AltaPregunta() {
  const catalogo = ServiceFactory.getCatalogoService();
  const preguntas = ServiceFactory.getPreguntaService();
  const router = useRouter();
  const { abrirModal, cerrarModal } = useUI();

  const [competencias, setCompetencias] = useState<Competencia[]>([]);
  const [opciones, setOpciones] = useState<OpcionRespuesta[]>([]);
  const [factores, setFactores] = useState<Factor[]>([]);
  const [idComp, setIdComp] = useState('');
  const [idFact, setIdFact] = useState('');
  const [idOpc, setIdOpc] = useState('');
  const [nombre, setNombre] = useState('');
  const [texto, setTexto] = useState('');
  const [descripcion, setDescripcion] = useState('');
  const [ponderaciones, setPonderaciones] = useState<string[]>([]);
  const [errores, setErrores] = useState<Errores>({});
  const [msg, setMsg] = useState<Mensaje | null>(null);
  const [ocupado, setOcupado] = useState(false);

  // Paso 1: al abrir la pantalla se cargan los combos de competencias y opciones de respuesta.
  useEffect(() => {
    Promise.all([catalogo.obtenerCompetencias(), catalogo.obtenerOpcionesRespuesta()])
      .then(([c, o]) => { setCompetencias(c.sort(porNombre)); setOpciones(o.sort((a, b) => a.idOpcion - b.idOpcion)); })
      .catch((e) => setMsg(aMensaje(e)));
  }, [catalogo]);

  const opcion = opciones.find((o) => String(o.idOpcion) === idOpc);

  const limpiar = () => {
    setIdComp(''); setIdFact(''); setIdOpc(''); setFactores([]); setNombre(''); setTexto(''); setDescripcion('');
    setPonderaciones([]); setErrores({}); setMsg(null);
  };

  const elegirCompetencia = async (v: string) => {
    setIdComp(v); setIdFact(''); setErrores((e) => ({ ...e, comp: undefined }));
    setFactores(v ? await catalogo.obtenerFactoresPorCompetencia(Number(v)) : []);
  };

  const elegirOpcion = (v: string) => {
    setIdOpc(v); setErrores((e) => ({ ...e, opc: undefined, pond: undefined }));
    const o = opciones.find((x) => String(x.idOpcion) === v);
    setPonderaciones(o ? o.items.map(() => '') : []);
  };

  const generarConIA = async () => {
    if (!idComp || !idFact) {
      setErrores({ comp: idComp ? undefined : VALIDACION.sinSeleccion, fact: idFact ? undefined : VALIDACION.sinSeleccion });
      setMsg({ t: 'info', m: 'Seleccione competencia y factor para generar la pregunta con IA.' });
      return;
    }
    setOcupado(true);
    try {
      const p = await preguntas.generarPreguntaConIA(Number(idComp), Number(idFact));
      setNombre(p.nombre || ''); setTexto(p.textoPregunta || ''); setDescripcion(p.descripcion || '');
      const o = opciones.find((x) => x.idOpcion === p.idOpcionRespuesta);
      setIdOpc(o ? String(o.idOpcion) : '');
      setPonderaciones(o ? o.items.map((it) => String(p.items?.find((x) => x.orden === it.orden)?.ponderacion ?? it.ponderacion)) : []);
      setErrores({});
      setMsg({ t: 'info', m: 'Se generó una propuesta con IA. Revísela antes de aceptar.' });
    } catch {
      abrirModal({
        tono: 'err',
        titulo: 'Generación con IA',
        cuerpo: <><p style={{ margin: 0 }}>Ocurrió un error al comunicarse con el servicio de IA.</p><p style={{ margin: 0, color: 'var(--muted)' }}>Intente más tarde.</p></>,
        botones: [{ label: 'Volver', primario: true, onClick: cerrarModal }],
      });
    } finally {
      setOcupado(false);
    }
  };

  const validar = (): Errores => {
    const e: Errores = {};
    if (!idComp) e.comp = VALIDACION.sinSeleccion;
    if (!idFact) e.fact = VALIDACION.sinSeleccion;
    if (!idOpc) e.opc = VALIDACION.sinSeleccion;
    if (!nombre.trim()) e.nom = VALIDACION.vacio; else if (nombre.trim().length > 100) e.nom = VALIDACION.largo;
    if (!texto.trim()) e.txt = VALIDACION.vacio; else if (texto.trim().length > 500) e.txt = VALIDACION.largo;
    if (descripcion.trim().length > 500) e.desc = VALIDACION.largo;
    if (idOpc) e.pond = errorPonderaciones(ponderaciones);
    if (!e.pond) delete e.pond;
    return e;
  };

  const aceptar = async () => {
    const e = validar();
    setErrores(e); setMsg(null);
    if (Object.keys(e).length || !opcion) return;
    setOcupado(true);
    try {
      const creada = await preguntas.altaPregunta({
        idCompetencia: Number(idComp), idFactor: Number(idFact), nombre: nombre.trim(), textoPregunta: texto.trim(),
        descripcion: descripcion.trim(), idOpcionRespuesta: opcion.idOpcion,
        items: opcion.items.map((it, i) => ({ orden: it.orden, descripcion: it.descripcion, ponderacion: parseFloat(ponderaciones[i]) })),
      });
      abrirModal({
        tono: 'ok',
        titulo: 'Pregunta creada',
        cuerpo: <><p style={{ margin: 0 }}>La pregunta <i>{creada.nombre}</i> se ha creado correctamente.</p><p style={{ margin: 0, fontWeight: 600, color: 'var(--ink)' }}>¿Desea cargar otra?</p></>,
        botones: [
          { label: 'No', onClick: () => { cerrarModal(); router.push('/preguntas'); } },
          { label: 'Sí', primario: true, onClick: () => { cerrarModal(); limpiar(); } },
        ],
      });
    } catch (ex) {
      const m = aMensaje(ex);
      if (/mismo nombre o enunciado/i.test(m.m)) setErrores({ nom: 'Ya existe una pregunta con este nombre o enunciado', txt: 'Ya existe una pregunta con este nombre o enunciado' });
      setMsg(m);
    } finally {
      setOcupado(false);
    }
  };

  const cls = (k: keyof Errores) => (errores[k] ? 'bad' : '');

  return (
    <Ventana icono="nueva" titulo="Dar de alta pregunta" subtitulo="Los campos marcados con (*) son obligatorios.">
      <Alerta msg={msg} />
      <div className="cols2">
        <div className="stack">
          <Campo id="comp" label="Competencia" obligatorio error={errores.comp}>
            <select id="comp" className={cls('comp')} value={idComp} onChange={(e) => elegirCompetencia(e.target.value)}>
              <option value="">Seleccione una competencia</option>
              {competencias.map((c) => <option key={c.idCompetencia} value={c.idCompetencia}>{c.nombre}</option>)}
            </select>
          </Campo>
          <Campo id="fact" label="Factor" obligatorio error={errores.fact}>
            <select id="fact" className={cls('fact')} value={idFact} disabled={!idComp} onChange={(e) => { setIdFact(e.target.value); setErrores((x) => ({ ...x, fact: undefined })); }}>
              <option value="">{idComp ? 'Seleccione un factor' : 'Primero elija una competencia'}</option>
              {factores.map((f) => <option key={f.idFactor} value={f.idFactor}>{f.nombre}</option>)}
            </select>
          </Campo>
          <Campo id="opc" label="Opción de respuesta" obligatorio error={errores.opc}>
            <select id="opc" className={cls('opc')} value={idOpc} onChange={(e) => elegirOpcion(e.target.value)}>
              <option value="">Seleccione una opción</option>
              {opciones.map((o) => <option key={o.idOpcion} value={o.idOpcion}>{o.nombre}</option>)}
            </select>
          </Campo>
          {opcion && <GrillaPonderaciones opcion={opcion} ponderaciones={ponderaciones} onCambio={setPonderaciones} error={errores.pond} />}
        </div>
        <div className="stack">
          <button className="btn ia" onClick={generarConIA} disabled={ocupado}><Icon name="sparkles" />Generar pregunta con IA</button>
          <Campo id="nom" label="Nombre" obligatorio error={errores.nom}>
            <input id="nom" type="text" className={`upper ${cls('nom')}`} value={nombre} onChange={enMayusculas(setNombre)} placeholder="Ingrese un nombre" />
          </Campo>
          <Campo id="txt" label="Pregunta" obligatorio error={errores.txt}>
            <textarea id="txt" className={`upper ${cls('txt')}`} style={{ minHeight: 72 }} value={texto} onChange={enMayusculas(setTexto)} placeholder="Ingrese su pregunta" />
          </Campo>
          <Campo id="desc" label="Descripción" error={errores.desc}>
            <textarea id="desc" className={`upper ${cls('desc')}`} value={descripcion} onChange={enMayusculas(setDescripcion)} placeholder="Opcional" />
          </Campo>
        </div>
      </div>
      <div className="row end">
        <button className="btn" onClick={() => router.push('/preguntas')}>Cancelar</button>
        <button className="btn pri" onClick={aceptar} disabled={ocupado}><Icon name="check" />Aceptar</button>
      </div>
    </Ventana>
  );
}
