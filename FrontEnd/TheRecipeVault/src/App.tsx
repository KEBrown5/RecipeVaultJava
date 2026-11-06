import { createBrowserRouter, Navigate, Route, Routes } from "react-router";
import { useAuth } from "./hooks/AuthContext";
import NavMenu from "./components/NavMenu";
import HomePage from "./pages/HomePage";
import LoginPage from "./pages/LoginPage";
import ProtectedRoute from "./components/ProtectedRoute";
import CreateRecipePage from "./pages/CreateRecipePage";
import NotFoundPage from "./pages/NotFoundPage";
import PublicRecipesPage from "./pages/PublicRecipesPage";
import RegisterPage from "./pages/RegisterPage";

export default function App() {
  const {isAuthenticated} = useAuth();

  return (
    <>
      <NavMenu isAuthenticated = {isAuthenticated} />
      <main>
        <Routes>
          {/* Maps browser paths to the pages */}
          <Route path = "/" element = {<HomePage />} />
          <Route path = "/login" element = {<LoginPage />} />
          <Route path = "/register" element = {<RegisterPage />} />
          <Route path = "/public" element = {<PublicRecipesPage />} />
          {/* Nesting a page in <ProtectedRoute> enforces authorization, redirects to login page if auth fails */}
          {/* AUTH IS TURNED OFF FOR TESTING RIGHT NOW. RE-ENABLE LATER */}
          {/* <Route 
            path = "/createRecipe" 
            element = {<ProtectedRoute><CreateRecipePage /></ProtectedRoute>} 
          /> */}
          <Route path = "/createRecipe" element = {<CreateRecipePage />} />
          <Route path = "*" element = {<NotFoundPage />} />
        </Routes>
      </main>
    </>

    // <div className = "bg-rose-100">
    //     <NavMenu isAuthenticated = {isAuthenticated}></NavMenu>
    // </div>   
  )
}


