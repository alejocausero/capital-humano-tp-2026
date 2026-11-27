'use client';

import Link from 'next/link';
import { usePathname } from 'next/navigation';
import type { ReactNode } from 'react';
import { Icon, type IconName } from './Icon';

interface ItemMenu { href: string; label: string; icon: IconName }

const MENU: { grupo: string; items: ItemMenu[] }[] = [
  { grupo: 'Gestión', items: [
    // El alta (CU021) y la modificación (CU022) se abren desde Preguntas (CU020) con los botones Nuevo y Modificar.
    { href: '/preguntas', label: 'Preguntas', icon: 'preguntas' },
  ] },
  { grupo: 'Evaluaciones', items: [
    { href: '/evaluar', label: 'Evaluar candidatos', icon: 'evaluar' },
    { href: '/orden-merito', label: 'Orden de mérito', icon: 'merito' },
  ] },
  { grupo: 'Candidatos', items: [
    { href: '/cuestionario', label: 'Portal del candidato', icon: 'cuestionario' },
  ] },
];

/** Marco de la aplicación de escritorio: barra de título, menú lateral y área de contenido. */
export function AppShell({ children, portal = false }: { children: ReactNode; portal?: boolean }) {
  const ruta = usePathname();
  // Las pantallas hijas (/preguntas/nueva, /preguntas/{id}) dejan marcado el ítem del que se abrieron.
  const esActual = (href: string) => ruta === href || ruta.startsWith(`${href}/`);
  const actual = MENU.flatMap((g) => g.items).find((it) => esActual(it.href));
  return (
    <div className={`app${portal ? ' portal' : ''}`}>
      <header className="titlebar">
        <div className="logo"><span className="mark" aria-hidden="true">@</span><span>Capit<b>@</b>l Humano</span></div>
        <div className="wintitle" aria-hidden="true">{actual ? `${actual.label} — Capit@l Humano` : 'Capit@l Humano'}</div>
        <div className="user">
          <span>{portal ? 'Candidato' : 'Consultor'}</span>
          <span className="avatar">{portal ? 'CA' : 'CO'}</span>
          <span className="winctl" aria-hidden="true"><i /><i /><i /></span>
        </div>
      </header>
      <aside className="side" aria-label="Menú principal">
        {MENU.map((g) => (
          <div key={g.grupo} style={{ display: 'contents' }}>
            <div className="group">{g.grupo}</div>
            {g.items.map((it) => (
              <Link key={it.href} href={it.href} aria-current={esActual(it.href) ? 'page' : undefined}>
                <Icon name={it.icon} />
                <span>{it.label}</span>
              </Link>
            ))}
          </div>
        ))}
        <div className="foot">Capit@l Humano · v1.0</div>
      </aside>
      <main className="content">{children}</main>
    </div>
  );
}

/** Ventana de una pantalla: encabezado con ícono, título y subtítulo, y cuerpo. */
export function Ventana({ icono, titulo, subtitulo, extra, children }: { icono: IconName; titulo: string; subtitulo?: string; extra?: ReactNode; children: ReactNode }) {
  return (
    <section className="win" aria-live="polite">
      <div className="win-head">
        <div className="win-title">
          <span className="win-ico"><Icon name={icono} /></span>
          <div>
            <h1>{titulo}</h1>
            {subtitulo && <p>{subtitulo}</p>}
          </div>
        </div>
        {extra}
      </div>
      <div className="win-body">{children}</div>
    </section>
  );
}
