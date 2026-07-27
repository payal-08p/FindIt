import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import axios from "axios";
import Navbar from "../components/Navbar";
import WishlistCard from "../components/WishlistCard";

import "../styles/wishlist.css";

type WishlistItem = {
    id: string;
    productName: string;
    brand: string;
    price: string;
    rating: string;
    imageUrl: string;
    productUrl: string;
    source: string;
};

function WishlistPage() {

    const navigate = useNavigate();

    const [items, setItems] = useState<WishlistItem[]>([]);
    const [loading, setLoading] = useState(true);

    const fetchWishlist = async () => {

        const token = localStorage.getItem("token");

        if (!token) {
            navigate("/auth");
            return;
        }

        try {

            const response = await axios.get(
                "http://localhost:9090/api/wishlist",
                {
                    headers: {
                        Authorization: `Bearer ${token}`,
                    },
                }
            );

            setItems(response.data);

        } catch (error: any) {

            if (error.response?.status === 401) {
                navigate("/auth");
            }

            console.error(error);

        } finally {

            setLoading(false);

        }
    };

    useEffect(() => {
        fetchWishlist();
    }, []);

    const handleRemove = async (id: string) => {

        const token = localStorage.getItem("token");

        try {

            await axios.delete(
                `http://localhost:9090/api/wishlist/${id}`,
                {
                    headers: {
                        Authorization: `Bearer ${token}`,
                    },
                }
            );

            setItems((prev) => prev.filter((item) => item.id !== id));

        } catch (error) {

            console.error(error);
            alert("Failed to remove item.");

        }
    };

    return (

        <>

            <Navbar variant="light" />

            <section className="wishlist-page">

                <div className="wishlist-container">

                    <div className="wishlist-header">

                        <h1>
                            ❤️ My Wishlist
                        </h1>

                        <p>
                            All your saved products in one place.
                        </p>

                    </div>

                    {loading ? (

                        <p>Loading your wishlist...</p>

                    ) : items.length === 0 ? (

                        <p>You haven't saved any products yet.</p>

                    ) : (

                        <div className="wishlist-grid">

                            {items.map((item) => (

                                <WishlistCard
                                    key={item.id}
                                    image={item.imageUrl}
                                    brand={item.brand}
                                    name={item.productName}
                                    rating={item.rating}
                                    price={item.price}
                                    source={item.source}
                                    productUrl={item.productUrl}
                                    onRemove={() => handleRemove(item.id)}
                                />

                            ))}

                        </div>

                    )}

                </div>

            </section>

        </>

    );

}

export default WishlistPage;