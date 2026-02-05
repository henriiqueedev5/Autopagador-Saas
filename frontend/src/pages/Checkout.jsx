import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import api from '../api';

export default function Checkout() {
  const { id } = useParams();
  const [product, setProduct] = useState(null);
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
      const payload = { productId: Number(id) };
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
      <h2 className="text-2xl font-semibold text-slate-900">Checkout PIX</h2>
      <div className="mt-6 grid gap-6 md:grid-cols-2">
        <div className="rounded-2xl bg-white p-6 shadow-sm">
          <h3 className="text-lg font-semibold">{product.name}</h3>
          <p className="mt-2 text-sm text-slate-500">{product.description}</p>
          <p className="mt-4 text-2xl font-semibold text-primary-700">
            R$ {Number(product.price).toFixed(2)}
          </p>
        </div>
        <form onSubmit={handleSubmit} className="rounded-2xl bg-white p-6 shadow-sm">
          <h3 className="text-lg font-semibold">Pagamento via Mercado Pago (PIX)</h3>
          <p className="mt-2 text-sm text-slate-500">
            Gere sua cobrança automática com QR Code PIX e acompanhe o status em tempo real.
          </p>
          {error && <p className="mt-3 text-sm text-red-500">{error}</p>}
          <button
            type="submit"
            className="mt-6 w-full rounded-lg bg-primary-500 px-4 py-2 font-semibold text-white"
          >
            Gerar QR Code PIX
          </button>
        </form>
      </div>
    </div>
  );
}
