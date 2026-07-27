import { useEffect, useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import axios from "axios";
import { FaHeart } from "react-icons/fa";
import { addToWishlist } from "../utils/wishlist";
import "../styles/result.css";

type AIRecommendationItem = {
  title: string;
  productName: string;
  platform: string;
  price: string;
  rating: string;
  imageUrl: string;
  productUrl: string;
  reason: string;
};

type AIRecommendationResponse = {
  bestOverall: AIRecommendationItem;
  bestBudget: AIRecommendationItem;
  premiumChoice: AIRecommendationItem;
};

function AIRecommendation() {
  const location = useLocation();
  const navigate = useNavigate();

  const resultData = location.state;

  const [recommendation, setRecommendation] =
    useState<AIRecommendationResponse | null>(null);

  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!resultData) return;

    const loadRecommendations = async () => {
      try {
        const response = await axios.post(
          "http://localhost:9090/api/ai/recommend",
          {
            detectedProduct: resultData.detectedProduct,
            results: resultData.results,
          }
        );
        console.log(response.data);

        setRecommendation(response.data);
      } catch (error) {
        console.error(error);
      } finally {
        setLoading(false);
      }
    };

    loadRecommendations();
  }, [resultData]);

  const handleAddToWishlist = async (item: AIRecommendationItem) => {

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

  if (loading) {
    return (
      <div className="ai-recommendation">
        <h2 className="section-title">🤖 AI Shopping Assistant</h2>
        <p>Generating AI recommendations...</p>
      </div>
    );
  }

  if (!recommendation) {
    return (
      <div className="ai-recommendation">
        <h2 className="section-title">🤖 AI Shopping Assistant</h2>
        <p>No recommendations available.</p>
      </div>
    );
  }

  const topThree: AIRecommendationItem[] = [
    recommendation.bestOverall,
    recommendation.bestBudget,
    recommendation.premiumChoice,
  ].filter(Boolean);

  return (
    <div className="ai-recommendation">

      <h2 className="section-title">
        🤖 AI Shopping Assistant
      </h2>

      <p className="ai-subtitle">
        Our AI analyzed {resultData.results.length} products and picked the
        top 3 for you.
      </p>

      <div className="top-recommend-list">

        {topThree.map((item, index) => (

          <div className="top-recommend-block" key={index}>

            <div className="top-recommend-card">

              <div className="rank-badge">
                {index + 1}
              </div>

              <img
                src={item.imageUrl}
                alt={item.productName}
                className="top-recommend-image"
              />

              <div className="top-recommend-info">

                <h3>{item.productName}</h3>

                <div className="top-recommend-meta">

                  <span>⭐ {item.rating}</span>

                  <span className="price">{item.price}</span>

                  <span className="platform">{item.platform}</span>

                </div>

              </div>

              <div style={{ display: "flex", flexDirection: "column", gap: "8px" }}>

                
                <a  href={item.productUrl}
                  target="_blank"
                  rel="noreferrer"
                >
                  <button className="buy-btn">
                    Buy Now
                  </button>
                </a>

                <button
                  className="wishlist-btn"
                  style={{ justifyContent: "center" }}
                  onClick={() => handleAddToWishlist(item)}
                >
                  <FaHeart />
                  Wishlist
                </button>

              </div>

            </div>

            <div className="top-recommend-why">

              <p className="why-title">Why recommended</p>

              <p>{item.reason}</p>

            </div>

          </div>

        ))}

      </div>

    </div>
  );
}

export default AIRecommendation;