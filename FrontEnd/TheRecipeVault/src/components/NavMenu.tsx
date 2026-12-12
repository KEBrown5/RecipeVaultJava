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

interface NavBarProps {
    isAuthenticated: boolean;
}

export default function NavMenu({isAuthenticated}: NavBarProps) {
    const navigate = useNavigate();
    const {user, logoutUser} = useAuth();

    // Same initial as the profile page: username, then email, then "U"
    const initial = (user?.username || user?.email || "U").charAt(0).toUpperCase();

    const handleLogout = () => {
        try {
            logoutUser();
            navigate('/');
        } catch (err) {
            console.log(err);
        } finally {
            
        }
    }

    // Sizing for every link and the Account trigger lives here, targeted by their
    // data-slot attributes, so the shared ui/ primitives stay untouched.
    // Slightly smaller on phones (base) and larger from md: up.
    const navSizing = [
        "max-w-none w-full",
        "**:data-[slot=navigation-menu-link]:text-base",
        "**:data-[slot=navigation-menu-link]:px-3",
        "**:data-[slot=navigation-menu-link]:py-2",
        "md:**:data-[slot=navigation-menu-link]:text-xl",
        "md:**:data-[slot=navigation-menu-link]:px-4",
        "md:**:data-[slot=navigation-menu-link]:py-2.5",
        "**:data-[slot=navigation-menu-trigger]:h-10",
        "**:data-[slot=navigation-menu-trigger]:text-base",
        "md:**:data-[slot=navigation-menu-trigger]:h-12",
        "md:**:data-[slot=navigation-menu-trigger]:px-4",
        "md:**:data-[slot=navigation-menu-trigger]:text-xl",
    ].join(" ");

    return (
        <NavigationMenu className = {navSizing}>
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
                    <NavigationMenuItem>
                        <NavigationMenuLink render={<Link to="/drafts"/>}>Drafts</NavigationMenuLink>
                    </NavigationMenuItem>
                    <NavigationMenuItem>
                        <NavigationMenuLink render={<Link to="/tags"/>}>Tags</NavigationMenuLink>
                    </NavigationMenuItem>
                </div>

                <div>
                    {isAuthenticated ? (                       
                    <DropdownMenu>
                        <DropdownMenuTrigger render={<Button variant="ghost" size="icon" className="rounded-full size-10 md:size-12"><Avatar className="size-10 md:size-12">
                                <AvatarImage src="" alt="User Image" />
                                <AvatarFallback>{initial}</AvatarFallback>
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