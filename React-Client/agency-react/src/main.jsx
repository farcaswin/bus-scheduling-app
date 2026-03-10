import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import './index.css'
import Agency from "./Agency.jsx";

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <Agency/>
  </StrictMode>,
)
