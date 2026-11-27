'use client';

import { useState } from 'react';
import type { CandidatoCuestionarioDTO } from '@/dto';
import { ServiceFactory } from '@/services/ServiceFactory';
import { Ventana } from '@/components/ui/AppShell';
import { Alerta, type Mensaje } from '@/components/ui/Feedback';
import { Icon } from '@/components/ui/Icon';
import { aMensaje } from '@/components/ui/util';

interface Props {
  cuestionario: CandidatoCuestionarioDTO;
  onAceptado: (dto: CandidatoCuestionarioDTO) => void;
  onCancelar: () => void;
  onFinalizado: (m: Mensaje) => void;
}

/** CU026 Pasos 1 a 3 - instrucciones y armado del cuestionario (UI_CuestionarioInstrucciones del diagrama). */
export function UI_CuestionarioInstrucciones({ cuestionario: c, onAceptado, onCancelar, onFinalizado }: Props) {
  const evaluaciones = ServiceFactory.getEvaluacionService();
  const [msg, setMsg] = useState<Mensaje | null>(null);
  const [ocupado, setOcupado] = useState(false);

  const aceptar = async () => {
    setOcupado(true);
    try {
      onAceptado(await evaluaciones.aceptarInstrucciones(c.idEvaluacion));
    } catch (ex) {
      const m = aMensaje(ex);
      if (/Incompleto|Sin Contestar/i.test(m.m)) onFinalizado(m);
      else setMsg(m);
    } finally {
      setOcupado(false);
    }
  };

  return (
    <Ventana icono="cuestionario" titulo="Cuestionario · Instrucciones" subtitulo="Lea las instrucciones antes de comenzar.">
      <div className="summary">
        <div><span>Candidato</span><b>{c.apellido}, {c.nombre}</b></div>
        <div><span>Función</span><b>{c.puesto}</b></div>
        <div><span>Empresa</span><b>{c.empresa}</b></div>
        <div><span>Tiempo límite</span><b>{c.tiempoLimite} minutos</b></div>
      </div>
      <div className="instr">{c.instrucciones}</div>
      <Alerta msg={msg} />
      <div className="row end">
        <button className="btn" onClick={onCancelar}>Cancelar</button>
        <button className="btn pri" onClick={aceptar} disabled={ocupado}>Aceptar<Icon name="right" /></button>
      </div>
    </Ventana>
  );
}
