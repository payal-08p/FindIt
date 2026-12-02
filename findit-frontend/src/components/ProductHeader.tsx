import {
    FaStar,
    FaHeart
} from "react-icons/fa";
import { useNavigate, useLocation } from "react-router-dom";

import { addToWishlist } from "../utils/wishlist";

import "../styles/result.css";

type ShoppingResult = {
    platform: string;
    productName: string;
    price: string;
    rating: string;
    productUrl: string;
    imageUrl: string;
};

type ProductHeaderProps = {
    detectedProduct?: string;
    results?: ShoppingResult[];
};

function ProductHeader({
    detectedProduct,
    results,
}: ProductHeaderProps) {

    const navigate = useNavigate();
    const location = useLocation();
    const resultData = location.state as ProductHeaderProps | undefined;

    const firstResult = results?.[0] || resultData?.results?.[0];

    const productName =
        detectedProduct || resultData?.detectedProduct || firstResult?.productName || "Product";

    // Naive brand extraction: Gemini's detection prompt returns names like
    // "Apple iPhone 15" or "Samsung Galaxy S25", so the first word is
    // usually the brand.
    const brand = productName.split(" ")[0] || "Unknown";

    const imageUrl = firstResult?.imageUrl || "https://via.placeholder.com/280";

    const ratingValue = firstResult?.rating
        ? parseFloat(firstResult.rating)
        : null;

    const price = firstResult?.price || null;

    const roundedRating = ratingValue ? Math.round(ratingValue) : 0;

    const handleAddToWishlist = async () => {

        const result = await addToWishlist(
            {
                productName,
                brand,
                price: price || "N/A",
                rating: ratingValue ? String(ratingValue) : "N/A",
                imageUrl,
                productUrl: firstResult?.productUrl,
                source: firstResult?.platform || "FindIt",
            },
            navigate
        );

        alert(result.message);
    };

    return (

        <div className="product-overview-card">

            <div className="product-header">

                <div className="product-image-box">

                    <img
                        src={imageUrl}
                        alt="Product"
                    />

                </div>

                <div className="product-info">

                    <h1>{productName}</h1>

                    <div className="brand-row">

                        <span>{brand}</span>

                    </div>

                    {ratingValue !== null && (

                        <div className="stars-row">

                            {[1, 2, 3, 4, 5].map((i) => (

                                <FaStar
                                    key={i}
                                    className="star"
                                    style={{
                                        opacity: i <= roundedRating ? 1 : 0.3
                                    }}
                                />

                            ))}

                            <span className="rating-pill">{ratingValue}</span>

                        </div>

                    )}

                    <div className="badge-row">

                        {price && (

                            <span className="badge-pill">
                                {price}
                            </span>

                        )}

                        {firstResult?.platform && (

                            <span className="badge-pill">
                                From {firstResult.platform}
                            </span>

                        )}

                    </div>

                    <button
                        className="wishlist-btn"
                        onClick={handleAddToWishlist}
                    >

                        <FaHeart />
                        Add to Wishlist

                    </button>

                </div>

            </div>

        </div>

    );

}

export default ProductHeader;