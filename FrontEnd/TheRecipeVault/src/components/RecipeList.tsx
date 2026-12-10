import type { Recipe, RecipeScope, Tag } from "@/domain/domain";
import { useNavigate } from "react-router";
import { Card, CardContent, CardFooter, CardHeader, CardTitle } from "./ui/card";
import RecipeImage from "./RecipeImage";

// This list can be used to display a list of Recipes.
// Abstracting it like this allows for passing it different lists
// of recipes to display, such as private, public, drafts, etc...

// TODO - Add sorting
// Loading, error and empty states are handled by the parent before rendering this
interface RecipeListProps {
    recipes: Recipe[];
    // Decides which detail route a card opens: public recipes use the public endpoint, the rest the private one
    scope: RecipeScope;
}

export default function RecipeList(props: RecipeListProps) {
    const navigate = useNavigate();

    // Date object is returned in ISO 8601 format
    // This cleans it up for user presentation
    const formatDate = (date: Date) => {
        const formattedDate = new Date(date).toLocaleString();

        return formattedDate;
    }

    const navToRecipe = (recipeId: string) => {
        navigate(props.scope === "public" ? `/public/recipes/${recipeId}` : `/recipes/${recipeId}`);
    }

    return (
        <div className = "flex flex-col" id = "recipeContainer">
            {props.recipes.map((recipe) => (       
                // Phones: image on top of the text. sm: and up: image beside the text
                <Card onClick = {() => navToRecipe(recipe.id)} className = "flex flex-col sm:flex-row w-full h-full gap-0 p-2" key = {recipe.id}>
                    <div className = "h-48 w-full sm:h-75 sm:w-75 sm:shrink-0">
                        <RecipeImage path = {recipe.imageUrl}></RecipeImage>
                    </div>
                    <div className = "flex flex-1 flex-col">
                        <CardHeader className = "mt-2 sm:mt-0">
                            <CardTitle className = "text-2xl md:text-3xl">{recipe.title}</CardTitle>
                        </CardHeader>

                        <hr className = "w-full"></hr>

                        <CardContent className = "mt-3 md:mt-5">
                            <div>
                                <p className = "text-base md:text-xl">{recipe.description}</p>
                            </div>
                        </CardContent>
                        <CardFooter className = "mt-auto">
                            <div>
                                {formatDate(recipe.createdAt)}
                            </div>
                        </CardFooter>
                    </div>  
                </Card>  
            ))}   
        </div>     
    )
}
