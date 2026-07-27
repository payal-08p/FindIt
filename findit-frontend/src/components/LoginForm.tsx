import { useState } from "react";
import { useNavigate } from "react-router-dom";
import axios from "axios";
import { FaEnvelope, FaLock, FaEye, FaEyeSlash } from "react-icons/fa";

function LoginForm() {

    const navigate = useNavigate();

    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [showPassword, setShowPassword] = useState(false);
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);

    const handleSubmit = async (event: React.FormEvent) => {

        event.preventDefault();

        setError("");

        if (!email || !password) {
            setError("Please enter both email and password.");
            return;
        }

        try {

            setLoading(true);

            const response = await axios.post(
                "http://localhost:9090/api/auth/login",
                { email, password }
            );

            localStorage.setItem("token", response.data.token);
            localStorage.setItem("userName", response.data.name);
            localStorage.setItem("userEmail", response.data.email);

            navigate("/");

        } catch (err: any) {

            const message =
                err.response?.data?.message ||
                "Login failed. Please try again.";

            setError(message);

        } finally {

            setLoading(false);

        }

    };

    return (

        <form
            className="auth-form"
            onSubmit={handleSubmit}
        >

            {error && (
                <p className="auth-error">
                    {error}
                </p>
            )}

            <div className="input-group">

                <FaEnvelope className="input-icon" />

                <input
                    type="email"
                    placeholder="Email Address"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                />

            </div>

            <div className="input-group">

                <FaLock className="input-icon" />

                <input
                    type={showPassword ? "text" : "password"}
                    placeholder="Password"
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                />

                {showPassword ? (

                    <FaEyeSlash
                        className="password-icon"
                        onClick={() => setShowPassword(false)}
                    />

                ) : (

                    <FaEye
                        className="password-icon"
                        onClick={() => setShowPassword(true)}
                    />

                )}

            </div>

            <p className="forgot-password">
                Forgot Password?
            </p>

            <button
                className="auth-btn"
                type="submit"
                disabled={loading}
            >
                {loading ? "Signing In..." : "Sign In →"}
            </button>

        </form>

    );
}

export default LoginForm;