import Navbar from "../components/Navbar";
import AuthCard from "../components/AuthCard";

import "../styles/auth.css";
import heroImage from "../assets/images/hero.jpg";

function AuthPage() {
  return (
    <div
      className="auth-page"
      style={{
        backgroundImage: `url(${heroImage})`,
      }}
    >
      <Navbar />

      <div className="auth-wrapper">

        {/* RIGHT */}

        <div className="auth-right">
          <AuthCard />
        </div>

      </div>
    </div>
  );
}

export default AuthPage;