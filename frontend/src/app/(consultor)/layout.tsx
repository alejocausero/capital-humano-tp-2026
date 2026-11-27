import type { ReactNode } from 'react';
import { AppShell } from '@/components/ui/AppShell';

/** Pantallas del consultor: con menú lateral. */
export default function LayoutConsultor({ children }: { children: ReactNode }) {
  return <AppShell>{children}</AppShell>;
}
