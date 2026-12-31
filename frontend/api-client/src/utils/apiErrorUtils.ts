export interface ParsedApiError {
  status?: number;
  code?: string;
  message?: string;
  isNetworkError: boolean;
}

/**
 * Extracts standardized error metadata ({@code status}, {@code code}, {@code message})
 * from an Axios or network error so UI components never swallow or hard-code backend errors.
 */
export function parseApiError(error: unknown): ParsedApiError {
  const err = error as {
    response?: {
      status?: number;
      data?: { code?: string; message?: string };
    };
    request?: unknown;
  };

  if (err?.response) {
    return {
      status: err.response.status,
      code: err.response.data?.code,
      message: err.response.data?.message,
      isNetworkError: false,
    };
  }

  return {
    isNetworkError: Boolean(err?.request) || true,
  };
}

/**
 * Resolves a user-friendly localized error message using the backend message first,
 * falling back to i18n keys mapped by HTTP status or network failure.
 */
export function resolveApiErrorMessage(
  error: unknown,
  t: (key: string) => string,
): { message: string; code?: string; status?: number } {
  const parsed = parseApiError(error);
  if (parsed.message) {
    return { message: parsed.message, code: parsed.code, status: parsed.status };
  }
  if (parsed.status === 401) {
    return { message: t('errors.unauthorized'), code: parsed.code ?? 'COMMON_UNAUTHORIZED', status: 401 };
  }
  if (parsed.status === 403) {
    return { message: t('errors.forbidden'), code: parsed.code ?? 'COMMON_FORBIDDEN', status: 403 };
  }
  if (parsed.status === 404) {
    return { message: t('errors.notFound'), code: parsed.code ?? 'COMMON_RESOURCE_NOT_FOUND', status: 404 };
  }
  if (parsed.status === 409) {
    return { message: t('errors.conflict'), code: parsed.code ?? 'COMMON_CONFLICT', status: 409 };
  }
  if (parsed.status && parsed.status >= 500) {
    return { message: t('errors.server'), code: parsed.code ?? 'COMMON_INTERNAL_ERROR', status: parsed.status };
  }
  if (parsed.isNetworkError) {
    return { message: t('errors.network'), code: 'NETWORK_ERROR' };
  }
  return { message: t('errors.unknown'), code: parsed.code };
}

/**
 * Returns true if the value is a canonical UUID string.
 */
export function isUuid(value?: string | null): value is string {
  return Boolean(value && /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i.test(value));
}
