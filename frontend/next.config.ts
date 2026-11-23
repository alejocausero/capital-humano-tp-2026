import type { NextConfig } from 'next';

/**
 * Configuracion del frontend de Capit@l Humano.
 * La URL de la API se toma de NEXT_PUBLIC_API_URL (ver .env.example); por defecto http://localhost:8080/api.
 */
const nextConfig: NextConfig = {
  reactStrictMode: true,
};

export default nextConfig;
