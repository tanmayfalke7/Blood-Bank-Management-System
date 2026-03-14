import { useState } from 'react'
import reactLogo from './assets/react.svg'
import viteLogo from './assets/vite.svg'
import heroImg from './assets/hero.png'
import './App.css'

function App() {
  const [count, setCount] = useState(0)

  return (
    <>
      
       <div className="min-h-screen flex flex-col items-center justify-center bg-red-50 text-center p-6">

      <h1 className="text-3xl font-bold text-red-700 mb-4">
        🩸 Blood Bank Management System
      </h1>

      <p className="text-gray-700 mb-6">
        Manage donors, blood inventory, and hospital blood requests.
      </p>

      <button className="bg-red-600 text-white px-6 py-2 rounded hover:bg-red-700">
        Login
      </button>

      <div className="mt-10">
        <h2 className="text-xl font-semibold mb-3">Features</h2>
        <ul className="space-y-1 text-gray-700">
          <li>Donor Management</li>
          <li>Blood Inventory</li>
          <li>Hospital Requests</li>
        </ul>
      </div>

      <p className="mt-10 text-sm text-gray-500">
        © 2026 Blood Bank System
      </p>

    </div>
     
    </>
  )
}

export default App
