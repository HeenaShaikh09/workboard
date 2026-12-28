import { AuthProvider, useAuth } from './context/AuthContext';
import AuthPage from './pages/AuthPage';
import BoardPage from './pages/BoardPage';

function Screen() {
  const { token } = useAuth();
  return token ? <BoardPage /> : <AuthPage />;
}

export default function App() {
  return (
    <AuthProvider>
      <Screen />
    </AuthProvider>
  );
}