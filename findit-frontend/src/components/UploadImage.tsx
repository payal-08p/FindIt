import { useState } from "react";

interface ProductSource {
    platform: string;
    price: number;
    rating: number;
    link: string;
}

interface Product {
    id: string;
    name: string;
    brand: string;
    category: string;
    imageUrl: string;
    description: string;
    sources: ProductSource[];
}

interface Props {
    onProductDetected: (product: Product) => void;
}

function UploadImage({ onProductDetected }: Props) {

    const [selectedFile, setSelectedFile] = useState<File | null>(null);

    const handleFileChange = (event: React.ChangeEvent<HTMLInputElement>) => {

        if (event.target.files && event.target.files.length > 0) {
            setSelectedFile(event.target.files[0]);
        }

    };

    const handleUpload = async () => {

    if (!selectedFile) {
        alert("Please select an image first.");
        return;
    }

    const formData = new FormData();
    formData.append("file", selectedFile);

    try {

        const response = await fetch("http://localhost:9090/api/image/upload", {
            method: "POST",
            body: formData,
        });

        const product = await response.json();

        onProductDetected(product);

        alert("Product detected successfully!");

    } catch (error) {

        console.error(error);
        alert("Upload failed.");

    }

};

    return (

        <div style={{ marginBottom: "30px" }}>

            <h2>Upload Product Image</h2>

            <input
                type="file"
                accept="image/*"
                onChange={handleFileChange}
            />

            <br /><br />

            <button onClick={handleUpload}>
                Upload Image
            </button>

        </div>

    );
}

export default UploadImage;