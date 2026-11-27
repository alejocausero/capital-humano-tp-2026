import type { ReactNode } from 'react';
import { Icon, type IconName } from './Icon';

export type Tono = 'err' | 'ok' | 'info' | 'warn';
export interface Mensaje {
  t: Tono;
  m: string;
}

const ICONO: Record<Tono, IconName> = { err: 'alert', ok: 'check', info: 'info', warn: 'alert' };

/** Mensaje en línea (error, éxito, información o advertencia). */
export function Alerta({ msg }: { msg: Mensaje | null }) {
  if (!msg) return null;
  return (
    <div className={`alert ${msg.t}`} role="alert">
      <Icon name={ICONO[msg.t]} />
      <span>{msg.m}</span>
    </div>
  );
}

/** Error de validación debajo de un campo (como en los wireframes de la Entrega 1). */
export function ErrorCampo({ texto }: { texto?: string | null }) {
  if (!texto) return null;
  return <span className="ferr" role="alert"><Icon name="alert" />{texto}</span>;
}

/** Estado del cuestionario como etiqueta de color. */
export function Pill({ estado }: { estado?: string | null }) {
  const cls = estado ? estado.replace(/\s/g, '') : 'none';
  return <span className={`pill ${cls}`}>{estado || 'Sin evaluaciones'}</span>;
}

/** Estado vacío de una grilla. */
export function Vacio({ texto, icono = 'inbox' }: { texto: string; icono?: IconName }) {
  return (
    <div className="empty">
      <Icon name={icono} />
      <span>{texto}</span>
    </div>
  );
}

/** Cargando… */
export function Cargando() {
  return (
    <div className="loading">
      <span className="spinner" />
      Cargando…
    </div>
  );
}

/** Contenedor de campo con etiqueta, control y error. */
export function Campo({ id, label, obligatorio, error, children }: { id: string; label: string; obligatorio?: boolean; error?: string | null; children: ReactNode }) {
  return (
    <div className="field">
      <label htmlFor={id}>
        {label} {obligatorio && <i>(*)</i>}
      </label>
      {children}
      <ErrorCampo texto={error} />
    </div>
  );
}
