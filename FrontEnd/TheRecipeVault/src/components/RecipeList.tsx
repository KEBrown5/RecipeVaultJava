import type { Recipe } from "@/domain/domain";
import { useRecipes } from "@/hooks/useRecipes"
import { useNavigate } from "react-router";
import { Card, CardContent, CardFooter, CardHeader, CardTitle } from "./ui/card";
import { Button } from "./ui/button";
import { useState } from "react";
import RecipeImage from "./RecipeImage";

// This list can be used to display a list of Recipes.
// Abstracting it like this allows for passing it different lists
// of recipes to display, such as private, public, drafts, etc...

// TODO - Add sorting
interface RecipeListProps {
    recipes: Recipe[] | null;
    loading: boolean;
    error: string | null;
    page: number;
}

export default function RecipeList(props: RecipeListProps) {
    const navigate = useNavigate();

    if (props.error) {
        return (
            <p>Error fetching list: {props.error}</p>
        );
    }

    if (props.loading) {
        return (
            <p>Loading...</p>
        );
    }

    // Date object is returned in ISO 8601 format
    // This cleans it up for user presentation
    const formatDate = (date: Date) => {
        const formattedDate = new Date(date).toLocaleString();

        return formattedDate;
    }

    const navToRecipe = (recipeId: string) => {
        navigate(`/recipes/${recipeId}`);
    }

    return (
        <div className = "flex flex-col" id = "recipeContainer">
            {props.recipes?.map((recipe) => (       
                <Card onClick = {() => navToRecipe(recipe.id)} className = "flex flex-row w-full h-full gap-0 p-2" key = {recipe.id}>
                    <div className = "h-75 w-75">
                        <RecipeImage path = {recipe.imageUrl}></RecipeImage>
                    </div>
                    <div className = "flex flex-1 flex-col">
                        <CardHeader>
                            <CardTitle className = "text-3xl">{recipe.title}</CardTitle>
                        </CardHeader>

                        <hr className = "w-full"></hr>

                        <CardContent className = "mt-5">
                            <div>
                                <p className = "text-xl">{recipe.description}</p>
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
