import { createBrowserRouter, Navigate, Route, Routes } from "react-router";
import { useAuth } from "./hooks/AuthContext";
import NavMenu from "./components/NavMenu";
import HomePage from "./pages/HomePage";
import LoginPage from "./pages/LoginPage";
import ProtectedRoute from "./components/ProtectedRoute";
import RecipeEditorPage from "./pages/RecipeEditorPage";
import NotFoundPage from "./pages/NotFoundPage";
import PublicRecipesPage from "./pages/PublicRecipePage";
import RegisterPage from "./pages/RegisterPage";
import RecipePage from "./pages/RecipePage";
import ProfilePage from "./pages/ProfilePage";
import DraftPage from "./pages/DraftPage";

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
            element = {<ProtectedRoute><RecipeEditorPage /></ProtectedRoute>} 
          /> */}
          {/* Same page for both: no id = blank form, id = form filled with that recipe.
              The different keys make React start a fresh form when switching between them */}
          <Route path = "/profile" element = {<ProfilePage />} />
          <Route path = "/createRecipe" element = {<RecipeEditorPage key = "create" />} />
          <Route path = "/recipes/drafts" element = {<ProtectedRoute><DraftPage /></ProtectedRoute>} />
          <Route path = "/recipes/:id/edit" element = {<RecipeEditorPage key = "edit" />} />
          <Route path = "/recipes/:id" element = {<RecipePage />} />
          <Route path = "*" element = {<NotFoundPage />} />
        </Routes>
      </main>
    </> 
  )
}


