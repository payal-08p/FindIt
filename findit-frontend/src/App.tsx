import { Routes, Route } from "react-router-dom";

import Home from "./pages/Home";
import Auth from "./pages/AuthPage";
import ResultPage from "./pages/ResultPage";
import WishlistPage from "./pages/WishlistPage";

function App() {

    return (

        <Routes>

            <Route
                path="/"
                element={<Home />}
            />

            <Route
                path="/auth"
                element={<Auth />}
            />

            <Route path="/result" 
            element={<ResultPage />} />

            <Route path="/wishlist" 
            element={<WishlistPage />} />

        </Routes>

    );

}

export default App;