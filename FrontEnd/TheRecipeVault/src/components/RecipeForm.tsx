import type { CreateRecipeRequest } from "@/domain/domain";
import { Card, CardContent } from "./ui/card";
import { useForm, type SubmitHandler } from "react-hook-form";

// TODO - Decide on how to handle submissions. Ideally I want to use this form for both
// the recipe creation page and the recipe editing page. Each page will need a different submission
// endpoint
interface PostFormProps {
    onSubmit: () => void;
}

export default function RecipeForm(props: PostFormProps) {
    const {register, handleSubmit, setError, formState: {errors}} = useForm<CreateRecipeRequest>({defaultValues:{}})
    
    // Use the recipe hook here to create or update the recipe
    const onSubmit: SubmitHandler<CreateRecipeRequest> = (data) => {
        console.log(data);
        setError("root", {message: "Invalid"});
    }

    return (
        <div>
            <form onSubmit = {handleSubmit(onSubmit)}>
                <Card>
                    <CardContent>
                        {/* Title */}
                        <div>
                            <label>Title</label>
                            <input type = "text" placeholder = "title" {...register("title", {required: "Title is required"})}></input>
                            {errors.title?.message}
                        </div>
                        
                        {/* Content/description */}
                        <div>
                            <label>Description</label>
                            <input type = "text" placeholder = "description" {...register("description")}></input>
                            {errors.description?.message}
                        </div>

                        {/* Tags */}
                        <div>
                            <label>Tags</label>
                            
                        </div>

                        {/* Image */}
                        <div>

                        </div>

                        {/* Servings */}
                        <div>

                        </div>

                        {/* Prep/Cook Time */}
                        <div>

                        </div>

                        {/* Ingredients */}
                        <div>

                        </div>

                        {/* Steps */}
                        <div>

                        </div>

                        <button type = "submit" className = "mx-5">Upload</button>
                        <button>Save as draft</button>
                    </CardContent>
                </Card>
            </form>
        </div>
    );
}
