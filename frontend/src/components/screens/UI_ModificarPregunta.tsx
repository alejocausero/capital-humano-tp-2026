'use client';

import { useRouter } from 'next/navigation';
import { useEffect, useState } from 'react';
import type { PreguntaDTO } from '@/dto';
import type { OpcionRespuesta } from '@/model';
import { ServiceFactory } from '@/services/ServiceFactory';
import { Ventana } from '@/components/ui/AppShell';
import { Alerta, Campo, type Mensaje } from '@/components/ui/Feedback';
import { GrillaPonderaciones, errorPonderaciones } from '@/components/ui/GrillaPonderaciones';
import { Icon } from '@/components/ui/Icon';
import { useUI } from '@/components/ui/UIProvider';
import { VALIDACION, aMensaje, enMayusculas } from '@/components/ui/util';

type Errores = Partial<Record<'opc' | 'nom' | 'txt' | 'desc' | 'pond', string>>;

const LARGO = { nom: 100, txt: 500, desc: 500 };
const ETIQUETA = { nom: 'Nombre de Pregunta', txt: 'Pregunta', desc: 'Descripción', opc: 'Opción de Respuesta' };

/**
 * CU022 - Modificar Pregunta (UI_ModificarPregunta, invocada desde UI_GestionPreguntas del CU020).
 * Competencia y factor son de sólo lectura; se editan nombre, pregunta, descripción, opción de respuesta y ponderaciones.
 */
export function UI_ModificarPregunta({ idPregunta }: { idPregunta: number }) {
  const catalogo = ServiceFactory.getCatalogoService();
  const preguntas = ServiceFactory.getPreguntaService();
  const router = useRouter();
  const { abrirModal, cerrarModal } = useUI();

  const [original, setOriginal] = useState<PreguntaDTO | null>(null);
  const [opciones, setOpciones] = useState<OpcionRespuesta[]>([]);
  const [idOpc, setIdOpc] = useState('');
  const [nombre, setNombre] = useState('');
  const [texto, setTexto] = useState('');
  const [descripcion, setDescripcion] = useState('');
  const [ponderaciones, setPonderaciones] = useState<string[]>([]);
  const [errores, setErrores] = useState<Errores>({});
  const [msg, setMsg] = useState<Mensaje | null>(null);
  const [cargando, setCargando] = useState(true);
  const [ocupado, setOcupado] = useState(false);

  /** Ponderaciones guardadas de la pregunta, en el orden de los ítems de la opción. */
  const ponderacionesDe = (p: PreguntaDTO, o: OpcionRespuesta) =>
    o.items.map((it) => String(p.items?.find((x) => x.orden === it.orden)?.ponderacion ?? ''));

  // Paso 1: se presenta la pantalla con los datos de la pregunta que se desea modificar.
  useEffect(() => {
    Promise.all([preguntas.obtenerPregunta(idPregunta), catalogo.obtenerOpcionesRespuesta()])
      .then(([p, o]) => {
        const ordenadas = o.sort((a, b) => a.idOpcion - b.idOpcion);
        setOriginal(p); setOpciones(ordenadas);
        setNombre(p.nombre); setTexto(p.textoPregunta); setDescripcion(p.descripcion ?? '');
        setIdOpc(String(p.idOpcionRespuesta));
        const opc = ordenadas.find((x) => x.idOpcion === p.idOpcionRespuesta);
        setPonderaciones(opc ? ponderacionesDe(p, opc) : []);
      })
      .catch((e) => setMsg(aMensaje(e)))
      .finally(() => setCargando(false));
  }, [preguntas, catalogo, idPregunta]);

  const opcion = opciones.find((o) => String(o.idOpcion) === idOpc);

  // Al cambiar la opción se muestra su grilla; si se vuelve a la original, se recuperan sus ponderaciones.
  const elegirOpcion = (v: string) => {
    setIdOpc(v); setErrores((e) => ({ ...e, opc: undefined, pond: undefined }));
    const o = opciones.find((x) => String(x.idOpcion) === v);
    if (!o) return setPonderaciones([]);
    setPonderaciones(original && o.idOpcion === original.idOpcionRespuesta ? ponderacionesDe(original, o) : o.items.map(() => ''));
  };

  // Flujos 2.A y 2.B: se marcan TODOS los campos y el mensaje detalla todas las omisiones y longitudes excedidas.
  const validar = (): { e: Errores; resumen: string | null } => {
    const e: Errores = {};
    const omitidos: string[] = [];
    const largos: string[] = [];
    const revisar = (k: 'nom' | 'txt' | 'desc', valor: string, obligatorio: boolean) => {
      if (!valor.trim()) { if (obligatorio) { e[k] = VALIDACION.vacio; omitidos.push(ETIQUETA[k]); } }
      else if (valor.trim().length > LARGO[k]) { e[k] = VALIDACION.largo; largos.push(`${ETIQUETA[k]} (máximo ${LARGO[k]} caracteres)`); }
    };
    revisar('nom', nombre, true);
    revisar('txt', texto, true);
    revisar('desc', descripcion, false);
    if (!idOpc) { e.opc = VALIDACION.sinSeleccion; omitidos.push(ETIQUETA.opc); }
    else { const p = errorPonderaciones(ponderaciones); if (p) e.pond = p; }

    const partes: string[] = [];
    if (omitidos.length) partes.push(`Faltan completar los siguientes campos obligatorios: ${omitidos.join(', ')}.`);
    if (largos.length) partes.push(`Los siguientes campos exceden su longitud máxima: ${largos.join(', ')}.`);
    return { e, resumen: partes.length ? partes.join(' ') : null };
  };

  // Paso 2: el actor modifica los datos y presiona Aceptar. Paso 3: se actualiza y se informa el éxito.
  const aceptar = async () => {
    const { e, resumen } = validar();
    setErrores(e); setMsg(resumen ? { t: 'err', m: resumen } : null);
    if (Object.keys(e).length || !opcion) return;
    setOcupado(true);
    try {
      const r = await preguntas.modificarPregunta(idPregunta, {
        nombre: nombre.trim(), textoPregunta: texto.trim(), descripcion: descripcion.trim(), idOpcionRespuesta: opcion.idOpcion,
        items: opcion.items.map((it, i) => ({ orden: it.orden, descripcion: it.descripcion, ponderacion: parseFloat(ponderaciones[i]) })),
      });
      abrirModal({
        tono: 'ok',
        titulo: 'Modificar pregunta',
        cuerpo: <p style={{ margin: 0 }}>{r?.mensaje || 'La operación ha culminado con éxito'}</p>,
        botones: [{ label: 'Aceptar', primario: true, onClick: () => { cerrarModal(); router.push('/preguntas'); } }],
      });
    } catch (ex) {
      const m = aMensaje(ex);
      // Flujo 2.C: se aclara qué validación no se superó y se vuelve con foco en el campo Nombre.
      if (/^Ya existe una pregunta con/i.test(m.m)) {
        const dup = 'Ya existe otra pregunta del factor con este valor';
        setErrores({ nom: /mismo nombre/i.test(m.m) ? dup : undefined, txt: /misma pregunta/i.test(m.m) ? dup : undefined });
        document.getElementById('nom')?.focus();
      }
      setMsg(m);
    } finally {
      setOcupado(false);
    }
  };

  const cls = (k: keyof Errores) => (errores[k] ? 'bad' : '');
  const volver = () => router.push('/preguntas');

  if (!original) {
    return (
      <Ventana icono="edit" titulo="Modificar pregunta">
        {cargando ? <p style={{ margin: 0, color: 'var(--muted)' }}>Cargando la pregunta…</p> : <Alerta msg={msg} />}
        <div className="row end"><button className="btn" onClick={volver}><Icon name="left" />Volver</button></div>
      </Ventana>
    );
  }

  return (
    <Ventana icono="edit" titulo="Modificar pregunta" subtitulo="Los campos marcados con (*) son obligatorios. La competencia y el factor no se pueden cambiar.">
      <Alerta msg={msg} />
      <div className="cols2">
        <div className="stack">
          <Campo id="comp" label="Competencia">
            <input id="comp" type="text" value={original.competencia ?? ''} readOnly disabled />
          </Campo>
          <Campo id="fact" label="Factor">
            <input id="fact" type="text" value={original.factor ?? ''} readOnly disabled />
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
          <Campo id="nom" label="Nombre" obligatorio error={errores.nom}>
            <input id="nom" type="text" className={`upper ${cls('nom')}`} value={nombre} onChange={enMayusculas(setNombre)} />
          </Campo>
          <Campo id="txt" label="Pregunta" obligatorio error={errores.txt}>
            <textarea id="txt" className={`upper ${cls('txt')}`} style={{ minHeight: 72 }} value={texto} onChange={enMayusculas(setTexto)} />
          </Campo>
          <Campo id="desc" label="Descripción" error={errores.desc}>
            <textarea id="desc" className={`upper ${cls('desc')}`} value={descripcion} onChange={enMayusculas(setDescripcion)} placeholder="Opcional" />
          </Campo>
        </div>
      </div>
      <div className="row end">
        <button className="btn" onClick={volver}>Cancelar</button>
        <button className="btn pri" onClick={aceptar} disabled={ocupado}><Icon name="check" />Aceptar</button>
      </div>
    </Ventana>
  );
}
