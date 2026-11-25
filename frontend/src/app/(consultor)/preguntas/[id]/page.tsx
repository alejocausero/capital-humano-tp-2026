import { UI_ModificarPregunta } from '@/components/screens/UI_ModificarPregunta';

export default async function Pagina({ params }: { params: Promise<{ id: string }> }) {
  const { id } = await params;
  return <UI_ModificarPregunta idPregunta={Number(id)} />;
}
