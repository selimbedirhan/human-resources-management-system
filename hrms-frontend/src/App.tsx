import { Routes, Route, Navigate } from 'react-router-dom'
import Layout from './components/Layout'
import EmployeesList from './pages/EmployeesList'
import EmployeeForm from './pages/EmployeeForm'
import EmployeeDetail from './pages/EmployeeDetail'
import LeavesList from './pages/LeavesList'
import LeaveApplyForm from './pages/LeaveApplyForm'
import Docs from './pages/Docs'

export default function App() {
  return (
    <Layout>
      <Routes>
        <Route path="/" element={<Navigate to="/employees" replace />} />
        <Route path="/employees" element={<EmployeesList />} />
        <Route path="/employees/new" element={<EmployeeForm />} />
        <Route path="/employees/:id" element={<EmployeeDetail />} />
        <Route path="/leaves" element={<LeavesList />} />
        <Route path="/leaves/apply" element={<LeaveApplyForm />} />
        <Route path="/docs" element={<Docs />} />
      </Routes>
    </Layout>
  )
}