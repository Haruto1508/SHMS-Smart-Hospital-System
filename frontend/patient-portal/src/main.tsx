import React from 'react';
import ReactDOM from 'react-dom/client';
import './index.css';
import { setupPatientPortalI18n } from './i18n/portalLocales';
import { App } from './App';

setupPatientPortalI18n();

ReactDOM.createRoot(document.getElementById('root')!).render(
  <React.StrictMode>
    <App />
  </React.StrictMode>,
);
