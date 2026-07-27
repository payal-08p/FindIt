import { FaHeart, FaStar } from "react-icons/fa";

import "../styles/wishlist.css";

interface WishlistCardProps {
    image: string;
    brand: string;
    name: string;
    rating: string;
    price: string;
    source: string;
    productUrl?: string;
    onRemove: () => void;
}

function WishlistCard({
    image,
    brand,
    name,
    rating,
    price,
    source,
    productUrl,
    onRemove
}: WishlistCardProps) {

    const handleViewDetails = () => {

        if (productUrl) {
            window.open(productUrl, "_blank", "noopener,noreferrer");
        } else {
            alert("No product link available.");
        }
    };

    return (

        <div className="wishlist-card">

            <div className="wishlist-image">

                <img
                    src={image}
                    alt={name}
                />

            </div>

            <div className="wishlist-content">

                <span className="wishlist-brand">

                    {brand}

                </span>

                <h3>

                    {name}

                </h3>

                <div className="wishlist-rating">

                    <FaStar className="star-icon" />
                    {rating}

                </div>

                <div className="wishlist-price">

                    {price}

                </div>

                <div className="wishlist-source">

                    Source:
                    <span> {source}</span>

                </div>

                <span className="saved-pill">

                    <FaHeart className="heart-icon" />
                    Saved

                </span>

                <div className="wishlist-buttons">

                    <button
                        className="view-btn"
                        onClick={handleViewDetails}
                    >

                        View Details

                    </button>

                    <button
                        className="remove-btn"
                        onClick={onRemove}
                    >

                        Remove

                    </button>

                </div>

            </div>

        </div>

    );

}

export default WishlistCard;