import React from 'react';
import { Link } from 'react-router-dom';
import { useTranslation } from 'react-i18next';

/**
 * Clean light-blue Vinmec-inspired public homepage.
 */
export const HomePage: React.FC = () => {
  const { t } = useTranslation();

  return (
    <div className="max-w-7xl mx-auto px-4 py-12 space-y-12">
      <section className="rounded-2xl bg-gradient-to-r from-sky-50 via-white to-sky-100 border border-sky-200 p-8 md:p-14">
        <span className="inline-block px-3 py-1 rounded-full text-xs font-semibold bg-sky-100 text-sky-800 border border-sky-200">
          {t('home.badge')}
        </span>
        <h1 className="mt-4 text-3xl md:text-5xl font-bold text-slate-900 max-w-2xl leading-tight">
          {t('home.title')}
        </h1>
        <p className="mt-4 text-slate-600 max-w-xl text-base md:text-lg">
          {t('home.subtitle')}
        </p>
        <div className="mt-8 flex flex-wrap gap-3">
          <Link
            to="/patient/booking"
            className="px-6 py-3 rounded-lg bg-sky-600 text-white font-medium hover:bg-sky-700 transition shadow-sm"
          >
            {t('home.ctaBook')}
          </Link>
          <Link
            to="/services"
            className="px-6 py-3 rounded-lg bg-white text-sky-700 font-medium border border-sky-200 hover:bg-sky-50 transition"
          >
            {t('home.ctaCatalog')}
          </Link>
        </div>
      </section>

      <section className="grid md:grid-cols-3 gap-6">
        {[
          { title: t('home.card1Title'), desc: t('home.card1Desc') },
          { title: t('home.card2Title'), desc: t('home.card2Desc') },
          { title: t('home.card3Title'), desc: t('home.card3Desc') },
        ].map((item) => (
          <div
            key={item.title}
            className="rounded-xl bg-white border border-sky-100 p-6 shadow-sm hover:border-sky-300 transition"
          >
            <h2 className="text-lg font-semibold text-sky-900">{item.title}</h2>
            <p className="mt-2 text-sm text-slate-600 leading-relaxed">{item.desc}</p>
          </div>
        ))}
      </section>
    </div>
  );
};
