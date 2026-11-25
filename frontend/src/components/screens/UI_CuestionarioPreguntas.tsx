'use client';

import { useCallback, useEffect, useRef, useState } from 'react';
import type { CandidatoCuestionarioDTO } from '@/dto';
import { ServiceFactory } from '@/services/ServiceFactory';
import { Ventana } from '@/components/ui/AppShell';
import { Alerta, type Mensaje } from '@/components/ui/Feedback';
import { Icon } from '@/components/ui/Icon';
import { useUI } from '@/components/ui/UIProvider';
import { aMensaje, mmss } from '@/components/ui/util';

interface Props {
  cuestionario: CandidatoCuestionarioDTO;
  aviso: Mensaje | null;
  onBloque: (dto: CandidatoCuestionarioDTO) => void;
  onFinalizado: (m: Mensaje) => void;
  onSalir: () => void;
}

const LETRAS = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ';

/** CU026 Pasos 4 a 9 - wizard de preguntas por bloque con tiempo restante (UI_CuestionarioPreguntas del diagrama). */
export function UI_CuestionarioPreguntas({ cuestionario: c, aviso, onBloque, onFinalizado, onSalir }: Props) {
  const evaluaciones = ServiceFactory.getEvaluacionService();
  const { abrirModal, cerrarModal } = useUI();
  const [respuestas, setRespuestas] = useState<Record<number, number>>({});
  const [faltan, setFaltan] = useState<number[]>([]);
  const [msg, setMsg] = useState<Mensaje | null>(aviso);
  const [ocupado, setOcupado] = useState(false);
  const base = c.preguntas.length ? c.preguntas[0].ordenPregunta - 1 : 0;
  const limite = useRef(Date.now() + c.tiempoRestanteSegundos * 1000);
  const [restante, setRestante] = useState(c.tiempoRestanteSegundos * 1000);
  const agotando = useRef(false);

  // Nuevo bloque: se reinician respuestas y el tiempo restante que informa el servidor.
  useEffect(() => {
    setRespuestas({}); setFaltan([]); setMsg(aviso);
    limite.current = Date.now() + c.tiempoRestanteSegundos * 1000;
    setRestante(c.tiempoRestanteSegundos * 1000);
    agotando.current = false;
  }, [c, aviso]);

  const enviar = useCallback(async (porTiempo: boolean) => {
    const sinResponder = porTiempo ? [] : c.preguntas.map((p) => p.idPregunta).filter((id) => !respuestas[id]);
    setFaltan(sinResponder);
    if (sinResponder.length) {
      // Flujo 6.A: se indica qué preguntas faltan, con la letra que tienen en pantalla.
      const letras = c.preguntas
        .map((p, i) => (sinResponder.includes(p.idPregunta) ? LETRAS[(i + base) % 26] : null))
        .filter((l): l is string => l !== null);
      setMsg({ t: 'err', m: `Debe responder todas las preguntas del bloque antes de continuar. Preguntas sin responder: ${letras.join(', ')}.` });
      return;
    }
    setOcupado(true);
    try {
      const r = await evaluaciones.responderBloque(c.idEvaluacion, c.bloqueActual,
        Object.entries(respuestas).map(([id, orden]) => ({ idPregunta: Number(id), orden })));
      if (r.estadoCuestionario === 'Completo') onFinalizado({ t: 'ok', m: 'Sus respuestas fueron registradas. Gracias por participar.' });
      else onBloque(r);
    } catch (ex) {
      const m = aMensaje(ex);
      if (/Incompleto|Sin Contestar/i.test(m.m)) onFinalizado(m);
      else setMsg(m);
    } finally {
      setOcupado(false);
    }
  }, [c, base, respuestas, evaluaciones, onBloque, onFinalizado]);

  // Reloj: al agotarse el tiempo se envía el bloque y el servidor deja el cuestionario Incompleto.
  useEffect(() => {
    const t = setInterval(() => {
      const r = limite.current - Date.now();
      setRestante(r);
      if (r <= 0 && !agotando.current) { agotando.current = true; enviar(true); }
    }, 1000);
    return () => clearInterval(t);
  }, [enviar]);

  const salir = () => abrirModal({
    tono: 'info',
    titulo: 'Salir del cuestionario',
    cuerpo: <p style={{ margin: 0 }}>Las respuestas de los bloques ya confirmados quedan guardadas. Podrá retomar el cuestionario con su clave mientras tenga tiempo y accesos disponibles.</p>,
    botones: [
      { label: 'Seguir respondiendo', onClick: cerrarModal },
      { label: 'Salir', primario: true, onClick: () => { cerrarModal(); onSalir(); } },
    ],
  });

  const avance = ((c.bloqueActual - 1) / c.totalBloques) * 100;
  const ultimo = c.bloqueActual === c.totalBloques;
  const reloj = (
    <span className={`chip${restante < 5 * 60000 ? ' low' : ''}`}>
      <Icon name="clock" /><span>Tiempo restante</span><span className="t">{mmss(restante)}</span>
    </span>
  );

  return (
    <Ventana icono="cuestionario" titulo="Cuestionario · Preguntas" subtitulo={`${c.puesto} · ${c.empresa}`} extra={reloj}>
      <div className="stack" style={{ gap: 8 }}>
        <div className="row between" style={{ fontSize: 13, color: 'var(--muted)' }}>
          <span>Bloque {c.bloqueActual} de {c.totalBloques}</span><span>{Math.round(avance)}% completado</span>
        </div>
        <div className="progress" aria-hidden="true"><i style={{ width: `${avance}%` }} /></div>
      </div>
      <Alerta msg={msg} />
      {c.preguntas.map((p, i) => (
        <div key={p.idPregunta} className={`q${faltan.includes(p.idPregunta) ? ' bad' : ''}`}>
          <div className="qh"><span className="qn">{LETRAS[(i + base) % 26]}</span><span>{p.textoPregunta}</span></div>
          <div className="opts" role="radiogroup">
            {p.opciones.map((o) => (
              <label key={o.orden}>
                <input type="radio" name={`q${p.idPregunta}`} checked={respuestas[p.idPregunta] === o.orden}
                  onChange={() => { setRespuestas((r) => ({ ...r, [p.idPregunta]: o.orden })); setFaltan((f) => f.filter((x) => x !== p.idPregunta)); }} />
                {o.descripcion}
              </label>
            ))}
          </div>
        </div>
      ))}
      <div className="row end">
        <button className="btn" onClick={salir}>Cancelar</button>
        <button className="btn pri" onClick={() => enviar(false)} disabled={ocupado}>
          {ultimo ? <><Icon name="check" />Terminar</> : <>Siguiente<Icon name="right" /></>}
        </button>
      </div>
    </Ventana>
  );
}
