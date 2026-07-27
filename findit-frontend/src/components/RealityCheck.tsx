import { useEffect, useState } from "react";
import { useLocation } from "react-router-dom";
import axios from "axios";
import "../styles/result.css";

type RealityCheckResult = {
    available: boolean;
    message: string;
    customerImageUrl: string | null;
    visualAccuracyScore: number;
    verdict: string;
    differences: string[];
};

function RealityCheck() {

    const location = useLocation();
    const resultData = location.state;

    const [result, setResult] = useState<RealityCheckResult | null>(null);
    const [loading, setLoading] = useState(true);

    const firstResult = resultData?.results?.[0];
    const sellerImageUrl = firstResult?.imageUrl || "";
    const pageToken = firstResult?.immersiveProductPageToken || "";

    useEffect(() => {

        if (!pageToken || !sellerImageUrl) {
            setLoading(false);
            return;
        }

        const runCheck = async () => {

            try {

                const response = await axios.get(
                    "http://localhost:9090/api/reality/check",
                    {
                        params: {
                            pageToken,
                            sellerImageUrl,
                        },
                    }
                );

                setResult(response.data);

            } catch (error) {

                console.error(error);

            } finally {

                setLoading(false);

            }
        };

        runCheck();

    }, [pageToken, sellerImageUrl]);

    if (loading) {

        return (
            <div>
                <h2 className="section-title">Visual Reality Check</h2>
                <p>Looking for customer review photos...</p>
            </div>
        );
    }

    return (

        <div>

            <h2 className="section-title">
                Visual Reality Check
            </h2>

            <div className="reality-images">

                <div className="reality-image-box">

                    {sellerImageUrl ? (

                        <img
                            src={sellerImageUrl}
                            alt="Seller"
                            style={{ maxWidth: "100%", maxHeight: "160px", objectFit: "contain" }}
                        />

                    ) : (

                        <span className="icon">📷</span>

                    )}

                    <span className="label">Seller Image</span>

                </div>

                <div className="reality-image-box">

                    {result?.available && result.customerImageUrl ? (

                        <img
                            src={result.customerImageUrl}
                            alt="Customer review"
                            style={{ maxWidth: "100%", maxHeight: "160px", objectFit: "contain" }}
                        />

                    ) : (

                        <span className="icon">📷</span>

                    )}

                    <span className="label">Customer Image</span>

                </div>

            </div>

            {!result?.available ? (

                <div className="differences-card">

                    <p>Not available — no customer review photos found for this product.</p>

                </div>

            ) : result.verdict === "Unknown" ? (

                <div className="differences-card">

                    <p>{result.message || "AI comparison is temporarily unavailable. Please try again shortly."}</p>

                </div>

            ) : (

                <>

                    <div className="reality-score-card">

    <h2>AI Analysis</h2>

    <p>Visual Accuracy Score</p>

    <div
        className="score-circle"
        style={{
            background: `conic-gradient(
                #4CAF50 0deg,
                #4CAF50 ${(result.visualAccuracyScore / 100) * 360}deg,
                #e6e6e6 ${(result.visualAccuracyScore / 100) * 360}deg
            )`,
        }}
    >

        <span>{result.visualAccuracyScore}%</span>

    </div>

    <p><strong>{result.verdict}</strong></p>

</div>

                    <div className="differences-card">

                        <h3>Detected Differences</h3>

                        {result.differences.length === 0 ? (

                            <p>No significant differences found.</p>

                        ) : (

                            <ul>

                                {result.differences.map((diff, index) => (

                                    <li key={index}>✓ {diff}</li>

                                ))}

                            </ul>

                        )}

                    </div>

                </>

            )}

        </div>

    );
}

export default RealityCheck;