
import { useEffect, useState } from "react";
import api from "../services/api";

function Balances() {
  const [events, setEvents] = useState([]);
  const [members, setMembers] = useState([]);

  const [selectedEvent, setSelectedEvent] = useState("");
  const [selectedUser, setSelectedUser] = useState("");

  const [balances, setBalances] = useState([]);
  const [userBalance, setUserBalance] = useState(null);
  const [suggestions, setSuggestions] = useState([]);

  const [message, setMessage] = useState("");
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    const fetchEvents = async () => {
      try {
        const response = await api.get("/events");
        setEvents(response.data);
      } catch (error) {
        setMessage(
          error.response?.data?.message || "Failed to load events."
        );
      }
    };

    fetchEvents();
  }, []);

  // Load Event Members
  const handleEventChange = async (eventId) => {
    setSelectedEvent(eventId);
    setSelectedUser("");
    setMembers([]);
    setBalances([]);
    setUserBalance(null);
    setSuggestions([]);
    setMessage("");

    if (!eventId) return;

    try {
      const response = await api.get(`/events/${eventId}/members`);
      setMembers(response.data);
    } catch (error) {
      setMessage(
        error.response?.data?.message ||
        "Failed to load event members."
      );
    }
  };

  // Event Balances
  const handleFetchBalances = async () => {
    if (!selectedEvent) {
      setMessage("Please select an event.");
      return;
    }

    setLoading(true);
    setMessage("");
    setBalances([]);
    setUserBalance(null);

    try {
      const response = await api.get(
        `/expenses/events/${selectedEvent}/balances`
      );

      setBalances(response.data);
      setMessage("Event balances loaded successfully!");
    } catch (error) {
      setMessage(
        error.response?.data?.message ||
        "Failed to load event balances."
      );
    } finally {
      setLoading(false);
    }
  };

  // Individual User Balance
  const handleFetchUserBalance = async () => {
    if (!selectedEvent || !selectedUser) {
      setMessage("Please select an event and member.");
      return;
    }

    setLoading(true);
    setMessage("");
    setUserBalance(null);

    try {
      const response = await api.get(
        `/expenses/events/${selectedEvent}/users/${selectedUser}/balance`
      );

      setUserBalance(response.data);
      setMessage("Individual user balance loaded successfully!");
    } catch (error) {
      setMessage(
        error.response?.data?.message ||
        "Failed to load individual balance."
      );
    } finally {
      setLoading(false);
    }
  };

  // Settlement Suggestions
  const handleSettlementSuggestions = async () => {
    if (!selectedEvent) {
      setMessage("Please select an event.");
      return;
    }

    setLoading(true);
    setMessage("");
    setSuggestions([]);

    try {
      const response = await api.get(
        `/expenses/events/${selectedEvent}/settlements/suggestions`
      );

      setSuggestions(response.data);
      setMessage("Settlement suggestions loaded successfully!");
    } catch (error) {
      setMessage(
        error.response?.data?.message ||
        "Failed to load settlement suggestions."
      );
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{ padding: "30px" }}>

      <h1>Balance & Settlement Management</h1>

      <h2>Select Event</h2>

      <select
        value={selectedEvent}
        onChange={(e) => handleEventChange(e.target.value)}
      >
        <option value="">Select Event</option>

        {events.map((event) => (
          <option key={event.eventId} value={event.eventId}>
            {event.eventName}
          </option>
        ))}
      </select>

      <hr />

      <h2>Event Member Balances</h2>

      <button onClick={handleFetchBalances}>
        View Event Balances
      </button>

      {balances.length > 0 && (
        <table
          border="1"
          cellPadding="10"
          style={{ borderCollapse: "collapse", width: "100%" }}
        >
          <thead>
            <tr>
              <th>User ID</th>
              <th>Member Name</th>
              <th>Total Paid</th>
              <th>Total Share</th>
              <th>Balance</th>
              <th>Status</th>
            </tr>
          </thead>

          <tbody>
            {balances.map((item) => (
              <tr key={item.userId}>
                <td>{item.userId}</td>
                <td>{item.userName}</td>
                <td>₹{item.totalPaid}</td>
                <td>₹{item.totalShare}</td>
                <td>₹{item.balance}</td>
                <td>{item.balanceStatus}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}

      <hr />

      <h2>Individual User Balance</h2>

      <select
        value={selectedUser}
        onChange={(e) => setSelectedUser(e.target.value)}
        disabled={!selectedEvent}
      >
        <option value="">Select Member</option>

        {members.map((member) => (
          <option key={member.userId} value={member.userId}>
            {member.fullName} (ID: {member.userId})
          </option>
        ))}
      </select>

      <button
        onClick={handleFetchUserBalance}
        disabled={!selectedEvent || !selectedUser}
        style={{ marginLeft: "10px" }}
      >
        View Individual Balance
      </button>

      {userBalance && (
        <table
          border="1"
          cellPadding="10"
          style={{
            borderCollapse: "collapse",
            width: "100%",
            marginTop: "15px"
          }}
        >
          <thead>
            <tr>
              <th>User ID</th>
              <th>Name</th>
              <th>Event ID</th>
              <th>Total Paid</th>
              <th>Total Share</th>
              <th>Balance</th>
              <th>Status</th>
            </tr>
          </thead>

          <tbody>
            <tr>
              <td>{userBalance.userId}</td>
              <td>{userBalance.userName}</td>
              <td>{userBalance.eventId}</td>
              <td>₹{userBalance.totalPaid}</td>
              <td>₹{userBalance.totalShare}</td>
              <td>₹{userBalance.balance}</td>
              <td>{userBalance.balanceStatus}</td>
            </tr>
          </tbody>
        </table>
      )}

      <hr />

      <h2>Settlement Suggestions</h2>

      <button
        onClick={handleSettlementSuggestions}
        disabled={!selectedEvent}
      >
        Generate Settlement Suggestions
      </button>

      {suggestions.length > 0 && (
        <table
          border="1"
          cellPadding="10"
          style={{
            borderCollapse: "collapse",
            width: "100%",
            marginTop: "15px"
          }}
        >
          <thead>
            <tr>
              <th>From User</th>
              <th>From User ID</th>
              <th>To User</th>
              <th>To User ID</th>
              <th>Amount</th>
            </tr>
          </thead>

          <tbody>
            {suggestions.map((item, index) => (
              <tr key={index}>
                <td>{item.fromUserName}</td>
                <td>{item.fromUserId}</td>
                <td>{item.toUserName}</td>
                <td>{item.toUserId}</td>
                <td>₹{item.amount}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}

      {loading && <p>Loading...</p>}

      {message && <p>{message}</p>}

      {!loading &&
        suggestions.length === 0 &&
        message === "Settlement suggestions loaded successfully!" && (
          <p>No settlements required. Everyone is balanced!</p>
        )}

    </div>
  );
}

export default Balances;
