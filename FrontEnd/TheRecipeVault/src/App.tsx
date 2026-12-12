import { Route, Routes } from "react-router";
import { useAuth } from "./hooks/AuthContext";
import NavMenu from "./components/NavMenu";
import LoginPage from "./pages/LoginPage";
import ProtectedRoute from "./components/ProtectedRoute";
import RecipeEditorPage from "./pages/RecipeEditorPage";
import NotFoundPage from "./pages/NotFoundPage";
import RecipeListPage from "./pages/RecipeListPage";
import RegisterPage from "./pages/RegisterPage";
import RecipePage from "./pages/RecipePage";
import ProfilePage from "./pages/ProfilePage";
import TagManagerPage from "./pages/TagManagerPage";

export default function App() {
  const {isAuthenticated} = useAuth();

  return (
    <>
      <NavMenu isAuthenticated = {isAuthenticated} />
      <main>
        <Routes>
          {/* Maps browser paths to the pages */}
          {/* All three lists share one page; scope picks which recipes the backend returns */}
          <Route path = "/login" element = {<LoginPage />} />
          <Route path = "/register" element = {<RegisterPage />} />
          <Route path = "/public/recipes/:id" element = {<RecipePage scope = "public"/>} />
          <Route path = "/public" element = {<RecipeListPage scope = "public" emptyText = "No Public Recipes" />} />

          {/* Nesting a page in <ProtectedRoute> enforces authorization, redirects to login page if auth fails */}    
          {/* Same page for both: no id = blank form, id = form filled with that recipe.
              The different keys make React start a fresh form when switching between them */}
          <Route path = "/" element = {<ProtectedRoute><RecipeListPage scope = "private" emptyText = "You have no recipes" /></ProtectedRoute>} />
          <Route path = "/profile" element = {<ProtectedRoute><ProfilePage /></ProtectedRoute>} />
          <Route path = "/createRecipe" element = {<ProtectedRoute><RecipeEditorPage key = "create" /></ProtectedRoute>} />
          <Route path = "/drafts" element = {<ProtectedRoute><RecipeListPage scope = "drafts" emptyText = "You have no drafts" /></ProtectedRoute>} />
          <Route path = "/recipes/:id/edit" element = {<ProtectedRoute><RecipeEditorPage key = "edit" /></ProtectedRoute>} />
          <Route path = "/recipes/:id" element = {<ProtectedRoute><RecipePage scope = "private" /></ProtectedRoute>} />
          <Route path = "/tags" element = {<ProtectedRoute><TagManagerPage /></ProtectedRoute>} />
          {/* Unknown paths show a not-found page rather than silently redirecting to login,
              so a broken link is obvious */}
          <Route path = "*" element = {<NotFoundPage />} />
        </Routes>
      </main>
    </> 
  )
}


