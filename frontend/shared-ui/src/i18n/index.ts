import i18n from 'i18next';
import { initReactI18next } from 'react-i18next';
import vi from './vi.json';
import en from './en.json';

/**
 * Initializes shared i18n instance with Vietnamese default and English fallback.
 * All UI apps must extend or consume these keys instead of hardcoding messages.
 */
export function initShmsI18n(defaultLang: 'vi' | 'en' = 'vi') {
  if (!i18n.isInitialized) {
    i18n.use(initReactI18next).init({
      resources: {
        vi: { translation: vi },
        en: { translation: en },
      },
      lng: defaultLang,
      fallbackLng: 'en',
      interpolation: { escapeValue: false },
    });
  }
  return i18n;
}

export { i18n };
