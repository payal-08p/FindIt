import { useEffect, useState } from "react";
import API from "../services/api";
import ProductCard from "../components/ProductCard";
import "./Home.css";
import Navbar from "../components/Navbar";
import UploadImage from "../components/UploadImage";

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

function Home() {

    const [products, setProducts] = useState<Product[]>([]);
    const [loading, setLoading] = useState(true);

    useEffect(() => {

        API.get("/api/products")
            .then((response) => {

                console.log(response.data);

                setProducts(response.data);
                setLoading(false);

            })
            .catch((error) => {

                console.log("Error fetching products:", error);
                setLoading(false);

            });

    }, []);

    const handleSearch = (value: string) => {

        if (value.trim() === "") {

            API.get("/api/products")
                .then((response) => {
                    setProducts(response.data);
                });

        } else {

            API.get(`/api/products/search/name?name=${value}`)
                .then((response) => {
                    setProducts(response.data);
                });

        }

    };

    const handleDetectedProduct = (product: Product) => {

        setProducts([product]);

    };

    if (loading) {
        return <h2>Loading products...</h2>;
    }

    return (

        <div>

            <Navbar onSearch={handleSearch} />

            <h1>FindIt</h1>

            <UploadImage onProductDetected={handleDetectedProduct} />

            <h2>Available Products</h2>

            <div className="product-grid">

                {
                    products.map((product) => (

                        <ProductCard
                            key={product.id}
                            product={product}
                        />

                    ))
                }

            </div>

        </div>

    );
}

export default Home;