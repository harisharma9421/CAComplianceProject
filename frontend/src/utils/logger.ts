const isDev = import.meta.env.DEV;

type LogPayload = Record<string, unknown> | unknown;

const stamp = () => new Date().toISOString();

export const logger = {
  info(msg: string, payload?: LogPayload) {
    if (!isDev) return;
    // eslint-disable-next-line no-console
    console.info(`%c[SmartCA ${stamp()}] ${msg}`, 'color:#4f46e5;font-weight:600', payload ?? '');
  },
  warn(msg: string, payload?: LogPayload) {
    // eslint-disable-next-line no-console
    console.warn(`[SmartCA ${stamp()}] ${msg}`, payload ?? '');
  },
  error(msg: string, payload?: LogPayload) {
    // eslint-disable-next-line no-console
    console.error(`[SmartCA ${stamp()}] ${msg}`, payload ?? '');
  },
  api: {
    request(method: string, url: string, payload?: LogPayload) {
      if (!isDev) return;
      // eslint-disable-next-line no-console
      console.debug(
        `%c→ ${method.toUpperCase()} ${url}`,
        'color:#0d9488;font-weight:600',
        payload ?? '',
      );
    },
    response(method: string, url: string, status: number, data?: LogPayload) {
      if (!isDev) return;
      // eslint-disable-next-line no-console
      console.debug(
        `%c← ${method.toUpperCase()} ${url} (${status})`,
        'color:#16a34a;font-weight:600',
        data ?? '',
      );
    },
    error(method: string, url: string, status: number | undefined, message: string, details?: LogPayload) {
      // eslint-disable-next-line no-console
      console.error(
        `✗ ${method.toUpperCase()} ${url} ${status ? `(${status})` : ''} — ${message}`,
        details ?? '',
      );
    },
  },
};
