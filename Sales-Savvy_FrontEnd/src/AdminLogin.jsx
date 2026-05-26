import React,  {useState } from 'react';
import { useNavigate } from 'react-router-dom';
import './style.css';

export default function LoginPage() {
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');
    const [error, setError] = useState(null);
    const navigate = useNavigate();

    const handleSignIn = async (e) => {
        e.preventDefault();
        setError(null);

        if(!username.trim() || !password.trim()) {
            setError("Username and password are required");
        }

    try {
        const response = await fetch('http://localhost:8080/api/auth/login', {
        method : 'POST',
        headers : {
            'Content-Type': 'application/json',
        },
        credentials: 'include',
        body: JSON.stringify({username, password}),
        });

        const data = await response.json();

        if(response.ok) {
           // console.log('User login successfully:', data);

        if(data.role === 'CUSTOMER') {
            navigate('/customerhome');
        }
        else if(data.role === 'ADMIN') {
            navigate('/admindashboard');
        } else {
            //throw new Error('Invalid user role');
            navigate("/admin"); // redirected to a default page if role is unknown
        }
    } else {
        //throw new Error(data.error || 'Login failed');
        const errorMessage = 
        data.error || "Something went wrong. Please try again.";
        throw new Error(errorMessage);
        
      }

    } catch(err) {
        setError(err.message || "Unexpected error occurred");
    }
    };

    return (
        <div className="page-container1">
          <div className="form-container">
            <h1 className="form-title">🔐 Admin Login</h1>
            {error && <p className="error-message">{error}</p>}

        <form onSubmit={handleSignIn} className="form-content">
                <div className="form-group">
                    <label htmlFor="username" className="form-label">Username</label>
                    <input id="username" type="text" placeholder="Enter the Username" value={username}
                    onChange={(e) => setUsername(e.target.value)} required className="form-input" />
                </div>
                <div className="form-group">
                    <label htmlFor="password" className="form-label">Password</label>
                    <input id="password" type="password" placeholder="Enter the Password" value={password}
                    onChange={(e) => setPassword(e.target.value)} required className="form-input"/>
                </div>
                <button type="submit" className="form-button">Enter AS Admin</button>
            </form>
            <div className="form-footer">
                <a href="/" className="form-link">Not Admin? Login As User</a>
            </div>
          </div>
        </div>
    );
} 