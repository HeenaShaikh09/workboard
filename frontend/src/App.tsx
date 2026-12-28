import { AuthProvider, useAuth } from './context/AuthContext';
import AuthPage from './pages/AuthPage';

function Screen() {
  const { token, logout } = useAuth();
  if (!token) return <AuthPage />;
  return (
    <div className="auth">
      <div className="panel">
        <h1>You're logged in 🎉</h1>
        <button onClick={logout}>Log out</button>
      </div>
    </div>
  );
}

export default function App() {
  return (
    <AuthProvider>
      <Screen />
    </AuthProvider>
  );
}