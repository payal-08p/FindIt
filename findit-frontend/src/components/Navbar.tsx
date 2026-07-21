import { useState } from "react";


interface NavbarProps {
    onSearch: (value: string) => void;
}


function Navbar({ onSearch }: NavbarProps) {

    const [search, setSearch] = useState("");


    const handleSearch = (e: React.ChangeEvent<HTMLInputElement>) => {
        setSearch(e.target.value);
        onSearch(e.target.value);
    };


    return (

        <nav className="navbar">

            <h1>
                FindIt 🛒
            </h1>


            <input
                type="text"
                placeholder="Search products..."
                value={search}
                onChange={handleSearch}
            />


        </nav>

    );
}


export default Navbar;