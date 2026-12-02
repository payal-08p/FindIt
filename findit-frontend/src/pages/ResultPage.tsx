import { useLocation, useNavigate } from "react-router-dom";

import ProductHeader from "../components/ProductHeader";
import DashboardTabs from "../components/DashboardTabs";

import "../styles/result.css";

function ResultPage() {

    const navigate = useNavigate();

    const location = useLocation();

    const resultData = location.state;

    console.log("========== RESULT PAGE ==========");
    console.log(resultData);

    if (resultData) {

        console.log("Detected Product:", resultData.detectedProduct);
        console.log("Results:", resultData.results);
        console.log("Results Length:", resultData.results?.length);

    }

    if (!resultData) {

        return (

            <section className="result-page">

                <div className="hero-band">

                    <div className="hero-inner">

                        <button
                            className="back-btn"
                            onClick={() => navigate("/")}
                        >
                            ← Back to Home
                        </button>

                        <h1 className="page-title">
                            No Product Found
                        </h1>

                        <p>
                            Please upload a product image first.
                        </p>

                    </div>

                </div>

            </section>

        );

    }

    return (

        <section className="result-page">

            <div className="hero-band">

                <div className="hero-inner">

                    <button
                        className="back-btn"
                        onClick={() => navigate("/")}
                    >
                        ← Back to Home
                    </button>

                    <h1 className="page-title">
                        Product Analysis Result
                    </h1>

                </div>

            </div>

            <div className="container">

                <ProductHeader
                    detectedProduct={resultData.detectedProduct}
                    results={resultData.results}
                />

                <DashboardTabs
                    detectedProduct={resultData.detectedProduct}
                    results={resultData.results}
                />


            </div>

        </section>

    );

}

export default ResultPage;