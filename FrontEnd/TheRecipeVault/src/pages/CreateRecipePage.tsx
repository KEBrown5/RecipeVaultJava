// Will be used for both creating a recipe and editing it
// Maybe pass info into it and check if its null? If its null then
// we're creating a new recipe, and if not then auto-populate the fields with it

import { Card, CardContent } from "@/components/ui/card";
import type { CreateRecipeRequest } from "@/domain/domain";
import { useForm, type SubmitHandler } from "react-hook-form"

const CreateRecipePage: React.FC = () => {
    const {register, handleSubmit, setError, formState: {errors}} = useForm<CreateRecipeRequest>({defaultValues:{}})

    // Pass this to the api once form is finished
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

export default CreateRecipePage;