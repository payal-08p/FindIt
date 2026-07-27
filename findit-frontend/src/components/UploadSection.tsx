import HeroSearch from "./HeroSearch";
import "./../styles/uploadSection.css";

function UploadSection() {
  return (
    <section className="upload-section">

      <div className="container">

        <div className="upload-card">

          <h2 className="upload-title">
            Upload Product Image
          </h2>

          <p className="upload-subtitle">
            Upload a photo and let AI find the best matches and prices for you.
          </p>

          <HeroSearch />

        </div>

      </div>

    </section>
  );
}

export default UploadSection;