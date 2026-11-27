import type { ReactNode } from 'react';
import { AppShell } from '@/components/ui/AppShell';

/** Portal del candidato: sin el menú del consultor. */
export default function LayoutCandidato({ children }: { children: ReactNode }) {
  return <AppShell portal>{children}</AppShell>;
}
