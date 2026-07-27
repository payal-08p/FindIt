import { useRef, useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import axios from "axios";
import "./../styles/heroSearch.css";

function HeroSearch() {

    const navigate = useNavigate();

    const fileInputRef = useRef<HTMLInputElement>(null);

    const [selectedFile, setSelectedFile] = useState<File | null>(null);

    const [previewUrl, setPreviewUrl] = useState<string | null>(null);

    const [loading, setLoading] = useState(false);

    const handleChooseImage = () => {
        fileInputRef.current?.click();
    };

    const handleFileChange = (
        event: React.ChangeEvent<HTMLInputElement>
    ) => {

        if (event.target.files && event.target.files.length > 0) {

            setSelectedFile(event.target.files[0]);

        }

    };

    useEffect(() => {

        if (!selectedFile) {

            setPreviewUrl(null);

            return;

        }

        const objectUrl = URL.createObjectURL(selectedFile);

        setPreviewUrl(objectUrl);

        return () => URL.revokeObjectURL(objectUrl);

    }, [selectedFile]);

    const handleUpload = async () => {

        if (!selectedFile) {

            alert("Please select an image.");

            return;

        }

        try {

            setLoading(true);

            const formData = new FormData();

            formData.append("file", selectedFile);

            const response = await axios.post(

                "http://localhost:9090/api/image/upload",

                formData,

                {
                    headers: {
                        "Content-Type": "multipart/form-data",
                    },
                }

            );

            if (
    response.data.detectedProduct ===
    "Gemini servers are busy. Please try again in a minute."
) {
    alert(response.data.detectedProduct);
    return;
}

            navigate("/result", {

                state: response.data,

            });

        }

        catch (error) {

            console.error(error);

            alert("Failed to analyze image.");

        }

        finally {

            setLoading(false);

        }

    };

    return (

        <div className="hero-search">

            <button
                className="upload-btn"
                onClick={handleChooseImage}
            >

                Upload Image

            </button>

            <input

                type="file"

                ref={fileInputRef}

                accept="image/*"

                style={{ display: "none" }}

                onChange={handleFileChange}

            />

            <div className="preview-box">

                {

                    previewUrl ? (

                        <img
                            src={previewUrl}
                            alt="Selected preview"
                            className="preview-image"
                        />

                    ) : (

                        <p className="preview-placeholder">

                            No image selected

                        </p>

                    )

                }

            </div>

            {

                selectedFile && (

                    <button

                        className="analyze-btn"

                        onClick={handleUpload}

                        disabled={loading}

                    >

                        {

                            loading

                                ? "Analyzing..."

                                : "Analyze Product"

                        }

                    </button>

                )

            }

        </div>

    );

}

export default HeroSearch;