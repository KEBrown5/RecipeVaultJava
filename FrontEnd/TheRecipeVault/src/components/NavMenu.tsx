import {
  NavigationMenu,
  NavigationMenuContent,
  NavigationMenuItem,
  NavigationMenuLink,
  NavigationMenuList,
  NavigationMenuTrigger,
} from "@/components/ui/navigation-menu"
import { Avatar, AvatarFallback, AvatarImage } from "./ui/avatar"
import { Link, useNavigate } from "react-router";
import { DropdownMenu, DropdownMenuContent, DropdownMenuGroup, DropdownMenuItem, DropdownMenuSeparator, DropdownMenuTrigger } from "./ui/dropdown-menu";
import { Button } from "./ui/button";
import { useAuth } from "@/hooks/AuthContext";
import { useState } from "react";

interface NavBarProps {
    isAuthenticated: boolean;
}

export default function NavMenu({isAuthenticated}: NavBarProps) {
    const navigate = useNavigate();
    const {logoutUser} = useAuth();

    const handleLogout = () => {
        try {
            logoutUser();
            navigate('/');
        } catch (err) {
            console.log(err);
        } finally {
            
        }
    }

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
                    <DropdownMenu>
                        <DropdownMenuTrigger render={<Button variant="ghost" size="icon" className="rounded-full"><Avatar>
                                <AvatarImage src="" alt="User Image" />
                                <AvatarFallback>U</AvatarFallback>
                            </Avatar></Button>} />
                        <DropdownMenuContent className="w-32">
                            <DropdownMenuGroup>
                                <DropdownMenuItem onClick = {() => navigate('/profile')}>Profile</DropdownMenuItem>
                            </DropdownMenuGroup>
                            <DropdownMenuSeparator />
                            <DropdownMenuGroup>
                                <DropdownMenuItem onClick = {handleLogout} variant="destructive">Log out</DropdownMenuItem>
                            </DropdownMenuGroup>
                        </DropdownMenuContent>
                    </DropdownMenu>
                    // <Avatar>
                    //     {/* <AvatarImage src = ""/> */}
                    //     <AvatarImage />
                    //     <AvatarFallback>U</AvatarFallback>
                    // </Avatar>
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