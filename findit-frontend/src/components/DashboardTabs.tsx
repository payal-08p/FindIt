
import { useState } from "react";

import {
    FaTag,
    FaMagic,
    FaShieldAlt,
    FaChartLine
} from "react-icons/fa";

import PriceComparison from "./PriceComparison";
import AIRecommendation from "./AIRecommendation";
import RealityCheck from "./RealityCheck";

type ShoppingResult = {
    platform: string;
    productName: string;
    price: string;
    rating: string;
    productUrl: string;
    imageUrl: string;
    productId?: string;
    immersiveProductPageToken?: string;
};

type DashboardTabsProps = {
    detectedProduct: string;
    results: ShoppingResult[];
};

function DashboardTabs({
    detectedProduct,
    results,
}: DashboardTabsProps) {

    const [activeTab, setActiveTab] = useState("price");

    const selectedProduct = results[0];

    return (
        <>
            <hr className="nav-divider" />

            <h2 className="section-title">
                <FaMagic />
                Navigation Menu
            </h2>

            <div className="dashboard-tabs">

                <button
                    className={activeTab === "price" ? "active" : ""}
                    onClick={() => setActiveTab("price")}
                >
                    <FaTag />
                    Price Results
                </button>

                <button
                    className={activeTab === "ai" ? "active" : ""}
                    onClick={() => setActiveTab("ai")}
                >
                    <FaMagic />
                    AI Best Picks
                </button>

                <button
                    className={activeTab === "reality" ? "active" : ""}
                    onClick={() => setActiveTab("reality")}
                >
                    <FaShieldAlt />
                    Reality Check
                </button>

            </div>

            <div className="dashboard-content">

                {activeTab === "price" && (
                    <PriceComparison results={results} />
                )}

                {activeTab === "ai" && (
                    <AIRecommendation />
                )}

                {activeTab === "reality" && (
                    <RealityCheck />
                )}

            </div>
        </>
    );
}

export default DashboardTabs;