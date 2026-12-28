
import { Link, useNavigate } from "react-router-dom";

function Navbar() {
  const navigate = useNavigate();
  const token = localStorage.getItem("token");

  const handleLogout = () => {
    localStorage.removeItem("token");
    localStorage.removeItem("user");
    navigate("/");
  };

  const logoutStyle = {
    background: "linear-gradient(135deg, #7c3aed, #4f46e5)",
    color: "#ffffff",
    padding: "10px 22px",
    border: "none",
    borderRadius: "30px",
    fontSize: "14px",
    fontWeight: "600",
    letterSpacing: "0.4px",
    cursor: "pointer",
    boxShadow: "0 4px 14px rgba(79, 70, 229, 0.35)",
    transition: "all 0.3s ease",
    marginLeft: "12px"
  };

  return (
    <nav>
      <h2>Team Expense Manager</h2>

      {token ? (
        <>
          <Link to="/dashboard">Dashboard</Link> |{" "}
          <Link to="/events">Events</Link> |{" "}
          <Link to="/expenses">Expenses</Link> |{" "}
          <Link to="/balances">Balances</Link> |{" "}
          <Link to="/settlements">Settlements</Link>

          <button
            onClick={handleLogout}
            style={logoutStyle}
            onMouseOver={(e) => {
              e.currentTarget.style.transform = "translateY(-2px)";
              e.currentTarget.style.boxShadow =
                "0 7px 20px rgba(79, 70, 229, 0.5)";
            }}
            onMouseOut={(e) => {
              e.currentTarget.style.transform = "translateY(0)";
              e.currentTarget.style.boxShadow =
                "0 4px 14px rgba(79, 70, 229, 0.35)";
            }}
          >
            ↪ Logout
          </button>
        </>
      ) : (
        <>
          <Link to="/">Login</Link> |{" "}
          <Link to="/register">Register</Link>
        </>
      )}
    </nav>
  );
}

export default Navbar;
