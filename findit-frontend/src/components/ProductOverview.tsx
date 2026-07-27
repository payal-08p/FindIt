import "../styles/productOverview.css";

interface Product {

    productName: string;
    brand: string;
    category: string;
    image: string;
    confidence: string;

}

interface Props {

    product: Product;

}

function ProductOverview({ product }: Props) {

    return (

        <section className="overview">

            <div className="overview-image">

                <img
                    src={product.image}
                    alt={product.productName}
                />

            </div>

            <div className="overview-details">

                <h1>{product.productName}</h1>

                <p>
                    <strong>Brand:</strong> {product.brand}
                </p>

                <p>
                    <strong>Category:</strong> {product.category}
                </p>

                <p>
                    <strong>AI Confidence:</strong> {product.confidence}
                </p>

                <button className="wishlist-btn">

                    ♡ Add to Wishlist

                </button>

            </div>

        </section>

    );

}

export default ProductOverview;