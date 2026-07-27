import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { FaUserCircle } from "react-icons/fa";
import "../styles/navbar.css";

type NavbarProps = {
    variant?: "home" | "auth" | "light";
};

function Navbar({ variant = "home" }: NavbarProps) {

    const navigate = useNavigate();

    const [userName, setUserName] = useState<string | null>(null);

    useEffect(() => {

        const storedName = localStorage.getItem("userName");
        setUserName(storedName);

    }, []);

    const handleLogout = () => {

        localStorage.removeItem("token");
        localStorage.removeItem("userName");
        localStorage.removeItem("userEmail");

        setUserName(null);

        navigate("/");

    };

    return (

        <nav className={`navbar ${variant === "auth" ? "auth-navbar" : ""} ${variant === "light" ? "light-navbar" : ""}`}>

            <div className="container navbar-content">

                <div className="logo">

                    <Link to="/" className="logo-link">
                        Find<span>It</span>
                    </Link>

                </div>

                <div className="nav-links">

                    <Link to="/">Home</Link>

                    <Link to="/wishlist">Wishlist</Link>

                </div>

                <div className="nav-buttons">

                    {variant === "auth" ? (

                        <Link to="/" className="nav-action-btn">
                            Back Home
                        </Link>

                    ) : userName ? (

                        <div className="user-menu">

                            <span className="user-chip">

                                <FaUserCircle />
                                {userName}

                            </span>

                            <button
                                className="logout-btn"
                                onClick={handleLogout}
                            >
                                Logout
                            </button>

                        </div>

                    ) : (

                        <Link to="/auth" className="nav-action-btn">
                            Get Started
                        </Link>

                    )}

                </div>

            </div>

        </nav>

    );

}

export default Navbar;