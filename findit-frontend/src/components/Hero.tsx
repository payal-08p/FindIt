import Navbar from "./Navbar";
import "./../styles/hero.css";
import heroImage from "../assets/images/hero.jpg";

function Hero() {
  return (
    <section
      className="hero"
      style={{
        backgroundImage: `linear-gradient(
          rgba(28,26,24,0.25),
          rgba(28,26,24,0.15)
        ), url(${heroImage})`,
      }}
    >

      <Navbar />

      <div className="container">

        <div className="hero-content">

          <p className="hero-subtitle">
            AI Powered Shopping Assistant
          </p>

          <h1>
            Find Products <br />
            Smarter with AI
          </h1>

          <p className="hero-description">
            Compare prices from multiple shopping platforms,
            discover AI recommendations, and shop with confidence.
          </p>

        </div>

      </div>

    </section>
  );
}

export default Hero;