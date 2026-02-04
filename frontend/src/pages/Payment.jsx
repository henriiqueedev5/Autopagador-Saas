import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import api from '../api';

export default function Payment() {
  const { id } = useParams();
  const [payment, setPayment] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    const load = async () => {
      try {
        const { data } = await api.get(`/api/payments/${id}`);
        setPayment(data);
      } catch (err) {
        setError(err.response?.data?.message || 'Falha ao carregar cobrança');
      }
    };
    load();
  }, [id]);

  if (error) {
    return <div className="p-10 text-red-500">{error}</div>;
  }

  if (!payment) {
    return <div className="p-10">Carregando...</div>;
  }

  const isPaid = payment.status === 'PAGO';

  return (
    <div className="mx-auto max-w-4xl px-6 py-10">
      <div className="rounded-2xl bg-white p-6 shadow-sm">
        <h2 className="text-2xl font-semibold text-slate-900">Pagamento</h2>
        <p className="mt-2 text-sm text-slate-500">Status: {payment.status}</p>
        {payment.method === 'PIX' && (
          <div className="mt-6">
            <p className="text-sm text-slate-500">Escaneie o QR Code para pagar</p>
            <img
              src={`data:image/png;base64,${payment.pixQrCode}`}
              alt="QR Code PIX"
              className="mt-4 h-48 w-48"
            />
            <p className="mt-4 break-all rounded-lg bg-slate-100 p-3 text-xs text-slate-600">
              {payment.pixPayload}
            </p>
          </div>
        )}
        {payment.method === 'CARD' && (
          <div className="mt-6 rounded-lg bg-slate-100 p-4 text-sm text-slate-600">
            A cobrança em cartão foi enviada para processamento automático.
          </div>
        )}
        <div className={`mt-6 rounded-lg p-4 text-sm ${isPaid ? 'bg-emerald-50 text-emerald-700' : 'bg-amber-50 text-amber-700'}`}>
          {isPaid ? 'Pagamento aprovado! Acesso liberado automaticamente.' : 'Aguardando confirmação do pagamento.'}
        </div>
      </div>
    </div>
  );
}
