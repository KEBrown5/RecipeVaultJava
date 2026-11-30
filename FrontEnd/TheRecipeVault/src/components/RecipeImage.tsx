import { useImage } from "@/hooks/useImage";
import {cn} from "@/lib/utils"

export default function RecipeImage({path, className}: {path?:string; className?: string}) {
    const {src, isLoading, isError} = useImage(path);

    if(!path || isError) {
        return (
            <div>
                <p>Image could not be loaded</p>
            </div>
        );
    }

    if (isLoading || !src) {
        return (
            <div>
                <p>Loading...</p>
            </div>
        );
    }

    return (
        <img className = {cn("w-full h-full object-cover", className)} alt = "Recipe Image" src = {src}></img>
    )
}