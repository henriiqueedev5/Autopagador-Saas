import { useEffect, useState } from 'react';
import api from '../api';

export default function Dashboard() {
  const [metrics, setMetrics] = useState({ products: 0 });
  const user = JSON.parse(localStorage.getItem('user') || '{}');

  useEffect(() => {
    const load = async () => {
      const { data } = await api.get('/api/products/public');
      setMetrics({ products: data.length });
    };
    load();
  }, []);

  return (
    <div className="mx-auto max-w-6xl px-6 py-10">
      <h2 className="text-2xl font-semibold text-slate-900">Olá, {user.name || 'Cliente'}!</h2>
      <p className="mt-2 text-slate-500">
        Acompanhe seus produtos disponíveis e pagamentos em um só lugar.
      </p>
      <div className="mt-8 grid gap-6 md:grid-cols-3">
        <div className="rounded-2xl bg-white p-6 shadow-sm">
          <p className="text-sm text-slate-500">Produtos ativos</p>
          <p className="mt-2 text-3xl font-semibold text-slate-900">{metrics.products}</p>
        </div>
        <div className="rounded-2xl bg-white p-6 shadow-sm">
          <p className="text-sm text-slate-500">Pagamentos 24/7</p>
          <p className="mt-2 text-3xl font-semibold text-slate-900">Online</p>
        </div>
        <div className="rounded-2xl bg-white p-6 shadow-sm">
          <p className="text-sm text-slate-500">Segurança</p>
          <p className="mt-2 text-3xl font-semibold text-slate-900">JWT + HMAC</p>
        </div>
      </div>
    </div>
  );
}
