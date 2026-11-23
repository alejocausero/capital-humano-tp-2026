import { redirect } from 'next/navigation';

/** Pantalla principal del consultor: la gestión de preguntas. */
export default function Inicio() {
  redirect('/preguntas');
}
