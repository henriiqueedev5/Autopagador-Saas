import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import api from '../api';

export default function Checkout() {
  const { id } = useParams();
  const [product, setProduct] = useState(null);
  const [method, setMethod] = useState('PIX');
  const [card, setCard] = useState({ holder: '', number: '', expiry: '' });
  const [error, setError] = useState('');
  const navigate = useNavigate();

  useEffect(() => {
    const load = async () => {
      const { data } = await api.get('/api/products/public');
      setProduct(data.find((item) => String(item.id) === id));
    };
    load();
  }, [id]);

  const handleSubmit = async (event) => {
    event.preventDefault();
    setError('');
    try {
      const payload = {
        productId: Number(id),
        method,
        cardHolder: card.holder,
        cardNumber: card.number,
        cardExpiry: card.expiry
      };
      const { data } = await api.post('/api/payments', payload);
      navigate(`/payment/${data.id}`);
    } catch (err) {
      setError(err.response?.data?.message || 'Falha ao criar cobrança');
    }
  };

  if (!product) {
    return <div className="p-10">Carregando...</div>;
  }

  return (
    <div className="mx-auto max-w-4xl px-6 py-10">
      <h2 className="text-2xl font-semibold text-slate-900">Checkout</h2>
      <div className="mt-6 grid gap-6 md:grid-cols-2">
        <div className="rounded-2xl bg-white p-6 shadow-sm">
          <h3 className="text-lg font-semibold">{product.name}</h3>
          <p className="mt-2 text-sm text-slate-500">{product.description}</p>
          <p className="mt-4 text-2xl font-semibold text-primary-700">
            R$ {Number(product.price).toFixed(2)}
          </p>
        </div>
        <form onSubmit={handleSubmit} className="rounded-2xl bg-white p-6 shadow-sm">
          <h3 className="text-lg font-semibold">Forma de pagamento</h3>
          <div className="mt-4 flex gap-4">
            <button
              type="button"
              onClick={() => setMethod('PIX')}
              className={`rounded-lg px-4 py-2 text-sm font-semibold ${
                method === 'PIX' ? 'bg-primary-500 text-white' : 'border border-slate-300 text-slate-600'
              }`}
            >
              PIX
            </button>
            <button
              type="button"
              onClick={() => setMethod('CARD')}
              className={`rounded-lg px-4 py-2 text-sm font-semibold ${
                method === 'CARD' ? 'bg-primary-500 text-white' : 'border border-slate-300 text-slate-600'
              }`}
            >
              Cartão
            </button>
          </div>
          {method === 'CARD' && (
            <div className="mt-4 space-y-3">
              <input
                placeholder="Nome no cartão"
                className="w-full rounded-lg border border-slate-300 px-3 py-2"
                value={card.holder}
                onChange={(event) => setCard({ ...card, holder: event.target.value })}
              />
              <input
                placeholder="Número do cartão"
                className="w-full rounded-lg border border-slate-300 px-3 py-2"
                value={card.number}
                onChange={(event) => setCard({ ...card, number: event.target.value })}
              />
              <input
                placeholder="Validade"
                className="w-full rounded-lg border border-slate-300 px-3 py-2"
                value={card.expiry}
                onChange={(event) => setCard({ ...card, expiry: event.target.value })}
              />
            </div>
          )}
          {error && <p className="mt-3 text-sm text-red-500">{error}</p>}
          <button
            type="submit"
            className="mt-6 w-full rounded-lg bg-primary-500 px-4 py-2 font-semibold text-white"
          >
            Gerar cobrança
          </button>
        </form>
      </div>
    </div>
  );
}
