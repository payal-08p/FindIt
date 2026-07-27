import { useNavigate } from "react-router-dom";
import { FaHeart } from "react-icons/fa";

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

type PriceComparisonProps = {
    results: ShoppingResult[];
};

function PriceComparison({ results }: PriceComparisonProps) {

    const navigate = useNavigate();

    if (!results || results.length === 0) {

        return (

            <div>

                <h2 className="section-title">

                    Search Results

                </h2>

                <p>No shopping results found.</p>

            </div>

        );

    }

    const lowestPrice = Math.min(
        ...results.map(item =>
            Number(item.price.replace(/[^\d]/g, "")) || Number.MAX_VALUE
        )
    );

    const handleAddToWishlist = async (item: ShoppingResult) => {

        const result = await addToWishlist(
            {
                productName: item.productName,
                price: item.price,
                rating: item.rating,
                imageUrl: item.imageUrl,
                productUrl: item.productUrl,
                source: item.platform,
            },
            navigate
        );

        alert(result.message);
    };

    return (

        <div>

            <h2 className="section-title">

                Search Results

            </h2>

            <div className="price-grid">

                {results.map((item, index) => {

                    const currentPrice =
                        Number(item.price.replace(/[^\d]/g, ""));

                    const isBest =
                        currentPrice === lowestPrice;

                    return (

                        <div

                            className={`price-card ${isBest ? "best-price" : ""}`}

                            key={index}

                        >

                            {

                                isBest && (

                                    <span className="best-badge">

                                        🏆 Best Price

                                    </span>

                                )

                            }

                            <div className="price-thumb">

                                <img

                                    src={
                                        item.imageUrl ||
                                        "https://via.placeholder.com/240"
                                    }

                                    alt={item.productName}

                                />

                            </div>

                            <h3 className="seller-name">

                                {item.platform}

                            </h3>

                            <p className="product-name">

                                {item.productName}

                            </p>

                            <p className="price">

                                {item.price}

                            </p>

                            <p className="rating-row">

                                ⭐ {item.rating}

                            </p>

                            

                            <a    href={item.productUrl}

                                target="_blank"

                                rel="noreferrer"

                            >

                                <button className="view-btn">

                                    View Product

                                </button>

                            </a>

                            <button
                                className="wishlist-btn"
                                style={{ marginTop: "10px", width: "100%", justifyContent: "center" }}
                                onClick={() => handleAddToWishlist(item)}
                            >
                                <FaHeart />
                                Add to Wishlist
                            </button>

                        </div>

                    );

                })}

            </div>

        </div>

    );

}

export default PriceComparison;