import { Link, useNavigate } from 'react-router-dom';

export default function Navbar() {
  const navigate = useNavigate();
  const isLogged = Boolean(localStorage.getItem('accessToken'));

  const handleLogout = () => {
    localStorage.clear();
    navigate('/login');
  };

  return (
    <header className="bg-white border-b border-slate-200">
      <div className="mx-auto flex max-w-6xl items-center justify-between px-6 py-4">
        <Link to="/dashboard" className="text-lg font-semibold text-primary-700">
          Autopagador
        </Link>
        <nav className="flex items-center gap-4 text-sm font-medium text-slate-600">
          <Link to="/products" className="hover:text-primary-700">Produtos</Link>
          {isLogged ? (
            <button
              onClick={handleLogout}
              className="rounded-lg border border-slate-300 px-3 py-1.5 text-slate-600 hover:border-primary-500 hover:text-primary-700"
            >
              Sair
            </button>
          ) : (
            <Link to="/login" className="rounded-lg bg-primary-500 px-3 py-1.5 text-white">
              Entrar
            </Link>
          )}
        </nav>
      </div>
    </header>
  );
}
