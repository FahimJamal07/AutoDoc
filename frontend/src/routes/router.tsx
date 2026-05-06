import { Navigate, createBrowserRouter } from 'react-router-dom';
import { DashboardPage } from '../pages/dashboard/DashboardPage';
import { GeneratorPage } from '../pages/generator/GeneratorPage';
import { EditorPage } from '../pages/editor/EditorPage';
import { TemplatesPage } from '../pages/templates/TemplatesPage';
const SettingsPage = () => <div>Settings</div>;
const NotFoundPage = () => <div>Not found</div>;

export const router = createBrowserRouter([
  {
    path: '/',
    element: <Navigate to="/dashboard" replace />,
  },
  {
    path: '/dashboard',
    element: <DashboardPage />,
  },
  {
    path: '/projects/:projectId',
    element: <DashboardPage />,
  },
  {
    path: '/generator',
    element: <GeneratorPage />,
  },
  {
    path: '/editor',
    element: <EditorPage />,
  },
  {
    path: '/templates',
    element: <TemplatesPage />,
  },
  {
    path: '/settings',
    element: <SettingsPage />,
  },
  {
    path: '*',
    element: <NotFoundPage />,
  },
]);
