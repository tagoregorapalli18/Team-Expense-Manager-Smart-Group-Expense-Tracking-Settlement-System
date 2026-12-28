
import { useEffect, useState } from "react";
import api from "../services/api";

function Dashboard() {
  const [events, setEvents] = useState([]);
  const [expenses, setExpenses] = useState([]);
  const [settlementCount, setSettlementCount] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const fetchDashboard = async () => {
      try {
        const [eventResponse, expenseResponse] = await Promise.all([
          api.get("/events"),
          api.get("/expenses")
        ]);

        const eventData = eventResponse.data || [];
        const expenseData = expenseResponse.data || [];

        setEvents(eventData);
        setExpenses(expenseData);

        const settlementResponses = await Promise.all(
          eventData.map(event =>
            api.get(`/settlements/event/${event.eventId}`)
          )
        );

        const totalSettlements = settlementResponses.reduce(
          (total, response) =>
            total + (response.data?.length || 0),
          0
        );

        setSettlementCount(totalSettlements);
      } catch (err) {
        console.error("Dashboard error:", err);
        setError("Unable to load dashboard data.");
      } finally {
        setLoading(false);
      }
    };

    fetchDashboard();
  }, []);

  const totalExpense = expenses.reduce(
    (total, expense) => total + Number(expense.amount || 0),
    0
  );

  if (loading) {
    return <h2>Loading dashboard...</h2>;
  }

  if (error) {
    return <p>{error}</p>;
  }

  return (
    <div>
      <h1>Team Expense Manager</h1>
      <h2>Dashboard</h2>

      <h3>Welcome!</h3>

      <div>
        <h3>Total Events</h3>
        <p>{events.length}</p>
      </div>

      <div>
        <h3>Total Expenses</h3>
        <p>₹{totalExpense.toFixed(2)}</p>
      </div>

      <div>
        <h3>Total Settlements</h3>
        <p>{settlementCount}</p>
      </div>
    </div>
  );
}

export default Dashboard;
