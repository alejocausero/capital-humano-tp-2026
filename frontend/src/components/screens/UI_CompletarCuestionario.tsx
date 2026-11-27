'use client';

import { useState, type FormEvent } from 'react';
import type { CandidatoCuestionarioDTO } from '@/dto';
import { ServiceFactory } from '@/services/ServiceFactory';
import { Ventana } from '@/components/ui/AppShell';
import { Alerta, Campo, type Mensaje } from '@/components/ui/Feedback';
import { Icon } from '@/components/ui/Icon';
import { aMensaje, enMayusculas } from '@/components/ui/util';
import { UI_CuestionarioInstrucciones } from './UI_CuestionarioInstrucciones';
import { UI_CuestionarioPreguntas } from './UI_CuestionarioPreguntas';

type Fase = 'login' | 'instrucciones' | 'preguntas' | 'fin';

/**
 * CU026 - Completar Cuestionario (portal del candidato).
 * Autentica al candidato y delega en UI_CuestionarioInstrucciones y UI_CuestionarioPreguntas, como en el diagrama de secuencia.
 */
export function UI_CompletarCuestionario() {
  const evaluaciones = ServiceFactory.getEvaluacionService();
  const [fase, setFase] = useState<Fase>('login');
  const [tipoDoc, setTipoDoc] = useState('DNI');
  const [nroDoc, setNroDoc] = useState('');
  const [clave, setClave] = useState('');
  const [cuestionario, setCuestionario] = useState<CandidatoCuestionarioDTO | null>(null);
  const [msg, setMsg] = useState<Mensaje | null>(null);
  const [fin, setFin] = useState<Mensaje | null>(null);
  const [ocupado, setOcupado] = useState(false);

  const entrar = (dto: CandidatoCuestionarioDTO, aviso: Mensaje | null = null) => {
    setCuestionario(dto);
    setMsg(aviso);
    setFase(dto.estadoCuestionario === 'Activo' ? 'instrucciones' : 'preguntas');
  };

  const terminar = (m: Mensaje) => { setFin(m); setFase('fin'); };

  const salir = () => {
    evaluaciones.cerrarSesionCandidato();
    setFase('login'); setNroDoc(''); setClave(''); setCuestionario(null); setMsg(null); setFin(null);
  };

  const ingresar = async (e: FormEvent) => {
    e.preventDefault();
    if (!tipoDoc || !nroDoc.trim() || !clave.trim()) return setMsg({ t: 'err', m: 'Complete tipo de documento, número de documento y clave.' });
    setOcupado(true);
    try {
      const dto = await evaluaciones.autenticarCandidato(tipoDoc, nroDoc.trim(), clave.trim());
      entrar(dto, dto.estadoCuestionario === 'En Proceso' ? { t: 'warn', m: `Retoma el cuestionario en el bloque ${dto.bloqueActual} de ${dto.totalBloques}.` } : null);
    } catch (ex) {
      setMsg(aMensaje(ex));
    } finally {
      setOcupado(false);
    }
  };

  if (fase === 'instrucciones' && cuestionario) {
    return <UI_CuestionarioInstrucciones cuestionario={cuestionario} onAceptado={(dto) => entrar(dto)} onCancelar={salir} onFinalizado={terminar} />;
  }
  if (fase === 'preguntas' && cuestionario) {
    return <UI_CuestionarioPreguntas cuestionario={cuestionario} aviso={msg} onBloque={(dto) => entrar(dto)} onFinalizado={terminar} onSalir={salir} />;
  }
  if (fase === 'fin') {
    const ok = fin?.t === 'ok';
    return (
      <Ventana icono="cuestionario" titulo="Cuestionario">
        <div className="empty" style={{ padding: '36px 20px' }}>
          <Icon name={ok ? 'check' : 'alert'} style={{ width: 48, height: 48, color: `var(--${ok ? 'ok' : 'err'})` }} />
          <b style={{ fontSize: 17, color: 'var(--ink)' }}>{ok ? 'Cuestionario completado' : 'Cuestionario finalizado'}</b>
          <span>{fin?.m}</span>
        </div>
        <div className="row end"><button className="btn pri" onClick={salir}>Salir</button></div>
      </Ventana>
    );
  }
  return (
    <Ventana icono="cuestionario" titulo="Ingreso al cuestionario" subtitulo="Ingrese los datos que recibió junto con su clave de acceso.">
      <form className="card soft" onSubmit={ingresar}>
        <div className="fields">
          <Campo id="td" label="Tipo de documento">
            <select id="td" value={tipoDoc} onChange={(e) => setTipoDoc(e.target.value)}>
              {['DNI', 'LC', 'LE', 'PASAPORTE'].map((t) => <option key={t}>{t}</option>)}
            </select>
          </Campo>
          <Campo id="doc" label="Número de documento">
            <input id="doc" type="text" inputMode="numeric" value={nroDoc} onChange={(e) => setNroDoc(e.target.value)} placeholder="Ingrese su documento" />
          </Campo>
          <Campo id="clave" label="Clave de ingreso">
            <input id="clave" type="text" maxLength={8} className="upper mono" autoComplete="off" value={clave} onChange={enMayusculas(setClave)} placeholder="8 caracteres" />
          </Campo>
        </div>
        <div className="row end"><button className="btn pri" type="submit" disabled={ocupado}><Icon name="key" />Ingresar</button></div>
      </form>
      <Alerta msg={msg} />
    </Ventana>
  );
}
