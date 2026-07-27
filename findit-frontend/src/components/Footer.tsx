import "../styles/footer.css";

function Footer() {

    return (

        <footer className="footer">

            <h2>FindIt</h2>

            <p>
                AI Powered Smart Shopping Assistant
            </p>

            <div className="footer-links">

                <a href="/">Home</a>

                <a href="/wishlist">Wishlist</a>

                <a href="/login">Login</a>

            </div>

            <p className="copyright">

                © 2026 FindIt. All Rights Reserved.

            </p>

        </footer>

    );

}

export default Footer;