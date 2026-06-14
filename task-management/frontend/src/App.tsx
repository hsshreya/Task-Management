import React from 'react';
import { useAppSelector } from './hooks/useTypedRedux';
import LoginPage from './components/LoginPage';
import Dashboard from './components/Dashboard';

const App: React.FC = () => {
  const token = useAppSelector(s => s.auth.token);
  return token ? <Dashboard /> : <LoginPage />;
};

export default App;
