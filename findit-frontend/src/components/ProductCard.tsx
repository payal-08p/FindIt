import "./ProductCard.css";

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
    product: Product;
}


function ProductCard({ product }: Props) {

    return (

        <div className="product-card">

            <img 
                src={product.imageUrl} 
                alt={product.name}
                className="product-image"
            />

            <h2>{product.name}</h2>

            <p><b>Brand:</b> {product.brand}</p>

            <p><b>Category:</b> {product.category}</p>

            <p>{product.description}</p>


            <h3>Compare Prices:</h3>

            {
                product.sources.map((source, index) => (

                    <div className="source-card" key={index}>

                        <h4>{source.platform}</h4>

                        <p>
                            Price: ₹{source.price}
                        </p>

                        <p>
                            Rating ⭐ {source.rating}
                        </p>

                        <a 
                            href={source.link} 
                            target="_blank"
                            rel="noopener noreferrer"
                        >
                            Visit Store
                        </a>

                    </div>

                ))
            }


            <button>
                View Details
            </button>

        </div>

    );

}


export default ProductCard;