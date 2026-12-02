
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

    const [manualSearchRequired, setManualSearchRequired] = useState(false);
    const [manualQuery, setManualQuery] = useState("");

    // IMAGE COMPRESSION
    const compressImage = async (file: File): Promise<Blob> => {

        const imageUrl = URL.createObjectURL(file);

        try {

            const image = new Image();

            image.src = imageUrl;

            await new Promise<void>((resolve, reject) => {
                image.onload = () => resolve();
                image.onerror = () => reject(
                    new Error("Unable to load image.")
                );
            });

            const MAX_SIZE = 1200;

            let width = image.width;
            let height = image.height;

            const scale = Math.min(
                1,
                MAX_SIZE / Math.max(width, height)
            );

            width = Math.round(width * scale);
            height = Math.round(height * scale);

            const canvas = document.createElement("canvas");

            canvas.width = width;
            canvas.height = height;

            const context = canvas.getContext("2d");

            if (!context) {
                throw new Error("Image compression failed.");
            }

            // White background for JPEG output
            context.fillStyle = "#ffffff";
            context.fillRect(0, 0, width, height);

            context.drawImage(image, 0, 0, width, height);

            const compressedBlob = await new Promise<Blob>(
                (resolve, reject) => {

                    canvas.toBlob(
                        (blob) => {
                            if (blob) {
                                resolve(blob);
                            } else {
                                reject(
                                    new Error("Image compression failed.")
                                );
                            }
                        },
                        "image/jpeg",
                        0.75
                    );

                }
            );

            console.log(
                "Original image size:",
                (file.size / 1024).toFixed(2),
                "KB"
            );

            console.log(
                "Compressed image size:",
                (compressedBlob.size / 1024).toFixed(2),
                "KB"
            );

            // Use original if compression makes the file larger
            return compressedBlob.size < file.size
                ? compressedBlob
                : file;

        } finally {
            URL.revokeObjectURL(imageUrl);
        }

    };

    const handleChooseImage = () => {
        fileInputRef.current?.click();
    };

    const handleFileChange = (
        event: React.ChangeEvent<HTMLInputElement>
    ) => {

        if (event.target.files && event.target.files.length > 0) {

            setSelectedFile(event.target.files[0]);
            setManualSearchRequired(false);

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

            // Compress image before uploading
            const compressedImage = await compressImage(selectedFile);

            const formData = new FormData();

            formData.append(
                "file",
                compressedImage,
                "product-image.jpg"
            );

            const response = await axios.post(
                "http://localhost:9090/api/image/upload",
                formData,
                {
                    headers: {
                        "Content-Type": "multipart/form-data",
                    },
                }
            );

            if (response.data.manualSearchRequired === true) {

                setManualSearchRequired(true);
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

    const handleManualSearch = async () => {

        if (!manualQuery.trim()) {
            alert("Please enter a product name.");
            return;
        }

        try {

            setLoading(true);

            const response = await axios.get(
                "http://localhost:9090/api/shopping/search",
                {
                    params: {
                        query: manualQuery.trim(),
                    },
                }
            );

            navigate("/result", {
                state: {
                    detectedProduct: manualQuery.trim(),
                    results: response.data,
                    manualSearchRequired: false,
                },
            });

        }

        catch (error) {

            console.error(error);
            alert("Manual product search failed. Please try again.");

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

            {
                manualSearchRequired && (

                    <div className="manual-search-box">

                        <h3>AI services are currently unavailable</h3>

                        <p>
                            You can still find products by searching manually.
                        </p>

                        <input
                            type="text"
                            placeholder="Enter product name..."
                            value={manualQuery}
                            onChange={(event) =>
                                setManualQuery(event.target.value)
                            }
                        />

                        <button
                            className="analyze-btn"
                            onClick={handleManualSearch}
                            disabled={loading}
                        >
                            {
                                loading
                                    ? "Searching..."
                                    : "Search Products"
                            }
                        </button>

                    </div>

                )
            }

        </div>

    );

}

export default HeroSearch;