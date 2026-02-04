import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../api';

export default function Products() {
  const [products, setProducts] = useState([]);
  const navigate = useNavigate();

  useEffect(() => {
    const load = async () => {
      const { data } = await api.get('/api/products/public');
      setProducts(data);
    };
    load();
  }, []);

  return (
    <div className="mx-auto max-w-6xl px-6 py-10">
      <h2 className="text-2xl font-semibold text-slate-900">Produtos disponíveis</h2>
      <div className="mt-6 grid gap-6 md:grid-cols-2">
        {products.map((product) => (
          <div key={product.id} className="rounded-2xl bg-white p-6 shadow-sm">
            <h3 className="text-lg font-semibold text-slate-900">{product.name}</h3>
            <p className="mt-2 text-sm text-slate-500">{product.description}</p>
            <div className="mt-4 flex items-center justify-between">
              <span className="text-xl font-semibold text-primary-700">
                R$ {Number(product.price).toFixed(2)}
              </span>
              <button
                onClick={() => navigate(`/checkout/${product.id}`)}
                className="rounded-lg bg-primary-500 px-4 py-2 text-sm font-semibold text-white"
              >
                Comprar
              </button>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
