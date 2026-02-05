import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import api from '../api';

const STATUS_LABELS = {
  PENDING: 'Aguardando pagamento',
  APPROVED: 'Pagamento aprovado',
  REJECTED: 'Pagamento rejeitado',
  CANCELLED: 'Pagamento cancelado'
};

export default function Payment() {
  const { id } = useParams();
  const [payment, setPayment] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    let interval;

    const load = async () => {
      try {
        const { data } = await api.get(`/api/payments/${id}`);
        setPayment(data);
        if (data.status === 'APPROVED' || data.status === 'REJECTED' || data.status === 'CANCELLED') {
          clearInterval(interval);
        }
      } catch (err) {
        setError(err.response?.data?.message || 'Falha ao carregar cobrança');
      }
    };

    load();
    interval = setInterval(load, 5000);

    return () => clearInterval(interval);
  }, [id]);

  if (error) {
    return <div className="p-10 text-red-500">{error}</div>;
  }

  if (!payment) {
    return <div className="p-10">Carregando...</div>;
  }

  const isPaid = payment.status === 'APPROVED';

  return (
    <div className="mx-auto max-w-4xl px-6 py-10">
      <div className="rounded-2xl bg-white p-6 shadow-sm">
        <h2 className="text-2xl font-semibold text-slate-900">Pagamento PIX</h2>
        <p className="mt-2 text-sm text-slate-500">Status: {STATUS_LABELS[payment.status] || payment.status}</p>
        <div className="mt-6 grid gap-6 md:grid-cols-2">
          <div>
            <p className="text-sm text-slate-500">Escaneie o QR Code para pagar</p>
            {payment.qrCodeBase64 && (
              <img
                src={`data:image/png;base64,${payment.qrCodeBase64}`}
                alt="QR Code PIX"
                className="mt-4 h-48 w-48"
              />
            )}
          </div>
          <div className="space-y-3">
            <div>
              <p className="text-sm text-slate-500">Copia e cola</p>
              <p className="mt-2 break-all rounded-lg bg-slate-100 p-3 text-xs text-slate-600">
                {payment.qrCode}
              </p>
            </div>
            {payment.paymentLink && (
              <a
                href={payment.paymentLink}
                target="_blank"
                rel="noreferrer"
                className="inline-flex items-center justify-center rounded-lg border border-primary-500 px-4 py-2 text-sm font-semibold text-primary-700"
              >
                Abrir link Mercado Pago
              </a>
            )}
          </div>
        </div>
        <div className={`mt-6 rounded-lg p-4 text-sm ${isPaid ? 'bg-emerald-50 text-emerald-700' : 'bg-amber-50 text-amber-700'}`}>
          {isPaid ? 'Pagamento aprovado! Acesso liberado automaticamente.' : 'Aguardando confirmação do pagamento.'}
        </div>
      </div>
    </div>
  );
}
