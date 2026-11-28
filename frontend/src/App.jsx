import { Navigate, Route, Routes } from 'react-router-dom';
import RecordatoriosPage from './pages/recordatorios/RecordatoriosPage';

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<Navigate to="/recordatorios" replace />} />
      <Route path="/recordatorios" element={<RecordatoriosPage />} />
      <Route path="*" element={<Navigate to="/recordatorios" replace />} />
    </Routes>
  );
}
