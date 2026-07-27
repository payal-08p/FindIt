import { useState } from "react";

import LoginForm from "./LoginForm";
import SignupForm from "./SignupForm";

function AuthCard() {

    const [isLogin, setIsLogin] = useState(true);

    return (

        <div className="auth-card">

            <div className="auth-logo">
                Find<span>It</span>
            </div>

            <h2>

                {isLogin
                    ? "Welcome Back 👋"
                    : "Create Account"}

            </h2>

            <p className="auth-subtitle">

                {isLogin
                    ? "Sign in to continue your smart shopping journey."
                    : "Join FindIt and start shopping smarter."}

            </p>

            {isLogin
                ? <LoginForm />
                : <SignupForm />}

            <div className="auth-switch">

                {isLogin ? (

                    <>

                        <span>Don't have an account?</span>

                        <button
                            onClick={() => setIsLogin(false)}
                        >
                            Create one →
                        </button>

                    </>

                ) : (

                    <>

                        <span>Already have an account?</span>

                        <button
                            onClick={() => setIsLogin(true)}
                        >
                            Login →
                        </button>

                    </>

                )}

            </div>

        </div>

    );

}

export default AuthCard;