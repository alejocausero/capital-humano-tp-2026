'use client';

import { createContext, useCallback, useContext, useEffect, useRef, useState, type ReactNode } from 'react';
import { Icon } from './Icon';

export interface BotonModal {
  label: string;
  onClick: () => void | Promise<void>;
  primario?: boolean;
}
export interface DatosModal {
  tono?: 'err' | 'ok' | 'info';
  titulo: string;
  cuerpo: ReactNode;
  botones: BotonModal[];
}

interface UIContexto {
  abrirModal: (m: DatosModal) => void;
  cerrarModal: () => void;
  toast: (texto: string) => void;
}

const Ctx = createContext<UIContexto | null>(null);

/** Hook para mostrar mensajes emergentes (diálogos modales) y avisos breves desde cualquier pantalla. */
export function useUI(): UIContexto {
  const c = useContext(Ctx);
  if (!c) throw new Error('useUI debe usarse dentro de UIProvider');
  return c;
}

export function UIProvider({ children }: { children: ReactNode }) {
  const [modal, setModal] = useState<DatosModal | null>(null);
  const [aviso, setAviso] = useState<string | null>(null);
  const [ocupado, setOcupado] = useState(false);
  const timer = useRef<ReturnType<typeof setTimeout> | null>(null);
  const primario = useRef<HTMLButtonElement | null>(null);

  const cerrarModal = useCallback(() => setModal(null), []);
  const abrirModal = useCallback((m: DatosModal) => setModal(m), []);
  const toast = useCallback((texto: string) => {
    setAviso(texto);
    if (timer.current) clearTimeout(timer.current);
    timer.current = setTimeout(() => setAviso(null), 3400);
  }, []);

  useEffect(() => {
    if (modal) primario.current?.focus();
  }, [modal]);

  const tono = modal?.tono || 'info';
  return (
    <Ctx.Provider value={{ abrirModal, cerrarModal, toast }}>
      {children}
      {modal && (
        <div className="overlay">
          <div className={`dialog ${tono}`} role="alertdialog" aria-modal="true" aria-labelledby="dlgTitulo">
            <div className="dh">
              <span className="ic"><Icon name={tono === 'err' ? 'alert' : tono === 'ok' ? 'check' : 'info'} /></span>
              <span id="dlgTitulo">{modal.titulo}</span>
            </div>
            <div className="db">{modal.cuerpo}</div>
            <div className="df">
              {modal.botones.map((b) => (
                <button
                  key={b.label}
                  ref={b.primario ? primario : undefined}
                  className={`btn${b.primario ? ' pri' : ''}`}
                  disabled={ocupado}
                  onClick={async () => {
                    setOcupado(true);
                    try { await b.onClick(); } finally { setOcupado(false); }
                  }}
                >
                  {b.label}
                </button>
              ))}
            </div>
          </div>
        </div>
      )}
      {aviso && <div className="toast" role="status">{aviso}</div>}
    </Ctx.Provider>
  );
}
