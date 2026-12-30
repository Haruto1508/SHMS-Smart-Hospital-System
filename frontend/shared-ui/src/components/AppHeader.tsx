import React from 'react';
import { useTranslation } from 'react-i18next';

export interface AppHeaderProps {
  /** Optional portal title badge displayed beside the hospital brand. */
  portalLabel?: string;
  /** Navigation links or controls rendered inside the fixed header. */
  navItems?: React.ReactNode;
  /** Optional right-side actions (e.g., user menu, login button). */
  rightActions?: React.ReactNode;
}

/**
 * Fixed top navigation header inspired by clean light-blue hospital UI.
 * Always remains pinned at the top while page content scrolls underneath.
 */
export const AppHeader: React.FC<AppHeaderProps> = ({ portalLabel, navItems, rightActions }) => {
  const { t, i18n } = useTranslation();

  const toggleLanguage = () => {
    const next = i18n.language === 'vi' ? 'en' : 'vi';
    void i18n.changeLanguage(next);
  };

  return (
    <header className="fixed top-0 inset-x-0 z-50 h-16 bg-white/95 backdrop-blur border-b border-sky-100 shadow-sm">
      <div className="max-w-7xl mx-auto h-full px-4 flex items-center justify-between gap-4">
        <div className="flex items-center gap-3">
          <div className="w-9 h-9 rounded-lg bg-sky-600 text-white font-bold flex items-center justify-center">
            +
          </div>
          <span className="font-semibold text-sky-900 text-lg whitespace-nowrap">
            {t('app.brand')}
          </span>
          {portalLabel && (
            <span className="text-xs font-medium px-2.5 py-0.5 rounded-full bg-sky-50 text-sky-700 border border-sky-200">
              {portalLabel}
            </span>
          )}
        </div>

        <nav className="hidden md:flex items-center gap-4 text-sm text-slate-700">
          {navItems}
        </nav>

        <div className="flex items-center gap-3">
          <button
            type="button"
            onClick={toggleLanguage}
            className="text-xs font-medium px-2.5 py-1 rounded-md border border-sky-200 text-sky-700 hover:bg-sky-50 transition"
          >
            {i18n.language === 'vi' ? 'EN' : 'VI'}
          </button>
          {rightActions}
        </div>
      </div>
    </header>
  );
};
