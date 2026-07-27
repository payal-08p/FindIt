import axios from "axios";

export type WishlistPayload = {
    productName: string;
    brand?: string;
    price: string;
    rating?: string;
    imageUrl: string;
    productUrl?: string;
    source: string;
};

export async function addToWishlist(
    payload: WishlistPayload,
    navigate: (path: string) => void
): Promise<{ success: boolean; message: string }> {

    const token = localStorage.getItem("token");

    if (!token) {
        navigate("/auth");
        return { success: false, message: "Please log in first." };
    }

    try {

        await axios.post(
            "http://localhost:9090/api/wishlist",
            payload,
            {
                headers: {
                    Authorization: `Bearer ${token}`,
                },
            }
        );

        return { success: true, message: "Added to wishlist!" };

    } catch (error: any) {

        if (error.response?.status === 401) {
            navigate("/auth");
            return { success: false, message: "Please log in first." };
        }

        const message =
            error.response?.data?.message || "Failed to add to wishlist.";

        return { success: false, message };
    }
}