import {
  NavigationMenu,
  NavigationMenuContent,
  NavigationMenuItem,
  NavigationMenuLink,
  NavigationMenuList,
  NavigationMenuTrigger,
} from "@/components/ui/navigation-menu"
import { Avatar, AvatarFallback, AvatarImage } from "./ui/avatar"
import { Link } from "react-router";

interface NavBarProps {
    isAuthenticated: boolean;
}

export default function NavMenu({isAuthenticated}: NavBarProps) {
    return (
        <NavigationMenu className = "max-w-none w-full">
            <NavigationMenuList className = "justify-between">
                <div className = "flex">
                    {/* Render is used in place of href to create Link components that are attatched
                        to the react-router setup

                        Assigns paths to the nav items that users can click */}
                    <NavigationMenuItem>
                        <NavigationMenuLink render={<Link to="/"/>}>Home</NavigationMenuLink>
                    </NavigationMenuItem>
                    <NavigationMenuItem>
                        <NavigationMenuLink render={<Link to="/createRecipe"/>}>Create</NavigationMenuLink>
                    </NavigationMenuItem>
                    <NavigationMenuItem>
                        <NavigationMenuLink render={<Link to="/public"/>}>Public</NavigationMenuLink>
                    </NavigationMenuItem>
                </div>

                <div>
                    {isAuthenticated ? (
                    <Avatar>
                        <AvatarImage src = ""/>
                        <AvatarFallback>U</AvatarFallback>
                    </Avatar>
                    ) : (
                        <NavigationMenuItem>
                            <NavigationMenuTrigger>Account</NavigationMenuTrigger>
                            <NavigationMenuContent>
                                <NavigationMenuLink render = {<Link to="/register"/>}>Register</NavigationMenuLink>
                                <NavigationMenuLink render = {<Link to="/login"/>}>Login</NavigationMenuLink>
                            </NavigationMenuContent>
                        </NavigationMenuItem>
                    )}   
                </div>
            </NavigationMenuList>
        </NavigationMenu>
    )
}