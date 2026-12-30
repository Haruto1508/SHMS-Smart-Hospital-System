import axios, { AxiosInstance } from 'axios';

/**
 * Creates a configured HTTP client targeting the SHMS API Gateway (BFF).
 * Sends HttpOnly session cookies automatically via {@code withCredentials: true}
 * so browsers never store raw JWT access or refresh tokens.
 */
export function createApiClient(baseURL: string, getToken?: () => string | null, getLang?: () => string): AxiosInstance {
  const client = axios.create({
    baseURL,
    timeout: 15000,
    withCredentials: true,
    headers: { 'Content-Type': 'application/json' },
  });

  client.interceptors.request.use((config) => {
    const token = getToken?.();
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    config.headers['Accept-Language'] = getLang?.() ?? 'vi';
    if (!config.headers['X-Correlation-Id']) {
      config.headers['X-Correlation-Id'] = crypto.randomUUID();
    }
    return config;
  });

  return client;
}
