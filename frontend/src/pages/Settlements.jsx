
import { useEffect, useState } from "react";
import api from "../services/api";

function Settlements() {
  const [events, setEvents] = useState([]);
  const [eventId, setEventId] = useState("");

  const [suggestions, setSuggestions] = useState([]);
  const [settlements, setSettlements] = useState([]);

  const [loading, setLoading] = useState(false);
  const [eventsLoading, setEventsLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);

  const [error, setError] = useState("");
  const [message, setMessage] = useState("");

  const [fromUserId, setFromUserId] = useState("");
  const [toUserId, setToUserId] = useState("");
  const [amount, setAmount] = useState("");

  const [editingId, setEditingId] = useState(null);
  const [editAmount, setEditAmount] = useState("");
  const [editStatus, setEditStatus] = useState("PENDING");

  const buttonStyle = {
    padding: "10px 18px",
    border: "none",
    borderRadius: "6px",
    color: "white",
    cursor: "pointer",
    margin: "5px"
  };

  // LOAD EVENTS
  useEffect(() => {
    const fetchEvents = async () => {
      try {
        const response = await api.get("/events");
        setEvents(response.data || []);
      } catch (err) {
        setError(
          err.response?.data?.message ||
          "Unable to load events."
        );
      } finally {
        setEventsLoading(false);
      }
    };

    fetchEvents();
  }, []);

  // RESET DISPLAY DATA WHEN EVENT CHANGES
  const handleEventChange = (value) => {
    setEventId(value);

    setSuggestions([]);
    setSettlements([]);

    setEditingId(null);

    setError("");
    setMessage("");
  };

  // LOAD SETTLEMENT HISTORY
  const loadSettlements = async () => {
    if (!eventId) {
      setError("Please select an event.");
      return;
    }

    setLoading(true);
    setError("");
    setMessage("");

    try {
      const response = await api.get(
        `/settlements/event/${eventId}`
      );

      setSettlements(response.data || []);
    } catch (err) {
      setError(
        err.response?.data?.message ||
        "Unable to load settlement history."
      );
    } finally {
      setLoading(false);
    }
  };

  // LOAD SETTLEMENT SUGGESTIONS
  const loadSuggestions = async () => {
    if (!eventId) {
      setError("Please select an event.");
      return;
    }

    setLoading(true);
    setError("");
    setMessage("");

    try {
      const [suggestionResponse, settlementResponse] =
        await Promise.all([
          api.get(
            `/expenses/events/${eventId}/settlements/suggestions`
          ),
          api.get(`/settlements/event/${eventId}`)
        ]);

      setSuggestions(suggestionResponse.data || []);
      setSettlements(settlementResponse.data || []);

      setMessage("Settlement suggestions loaded successfully.");
    } catch (err) {
      setError(
        err.response?.data?.message ||
        "Unable to load settlement suggestions."
      );
    } finally {
      setLoading(false);
    }
  };

  // CREATE SETTLEMENT
  const createSettlement = async (e) => {
    e.preventDefault();

    setError("");
    setMessage("");

    if (!eventId) {
      setError("Please select an event.");
      return;
    }

    if (Number(fromUserId) === Number(toUserId)) {
      setError("From User and To User must be different.");
      return;
    }

    if (
      !Number.isFinite(Number(amount)) ||
      Number(amount) <= 0
    ) {
      setError("Please enter a valid settlement amount.");
      return;
    }

    if (!/^\d+(\.\d{1,2})?$/.test(amount)) {
      setError("Amount must have a maximum of two decimal places.");
      return;
    }

    setSubmitting(true);

    try {
      await api.post("/settlements", {
        eventId: Number(eventId),
        fromUserId: Number(fromUserId),
        toUserId: Number(toUserId),
        amount: Number(amount)
      });

      setMessage("Settlement created successfully.");

      setFromUserId("");
      setToUserId("");
      setAmount("");

      const response = await api.get(
        `/settlements/event/${eventId}`
      );

      setSettlements(response.data || []);
    } catch (err) {
      setError(
        err.response?.data?.message ||
        "Unable to create settlement."
      );
    } finally {
      setSubmitting(false);
    }
  };

  // START EDIT
  const startEdit = (settlement) => {
    setEditingId(settlement.settlementId);
    setEditAmount(String(settlement.amount));
    setEditStatus(settlement.status || "PENDING");

    setError("");
    setMessage("");
  };

  // CANCEL EDIT
  const cancelEdit = () => {
    setEditingId(null);
    setEditAmount("");
    setEditStatus("PENDING");
  };

  // UPDATE SETTLEMENT
  const updateSettlement = async (settlementId) => {
    setError("");
    setMessage("");

    if (
      !Number.isFinite(Number(editAmount)) ||
      Number(editAmount) <= 0
    ) {
      setError("Please enter a valid settlement amount.");
      return;
    }

    if (!/^\d+(\.\d{1,2})?$/.test(editAmount)) {
      setError("Amount must have a maximum of two decimal places.");
      return;
    }

    setSubmitting(true);

    try {
      await api.put(`/settlements/${settlementId}`, {
        amount: Number(editAmount),
        status: editStatus
      });

      setMessage("Settlement updated successfully.");

      cancelEdit();

      const response = await api.get(
        `/settlements/event/${eventId}`
      );

      setSettlements(response.data || []);
    } catch (err) {
      setError(
        err.response?.data?.message ||
        "Unable to update settlement."
      );
    } finally {
      setSubmitting(false);
    }
  };

  // DELETE SETTLEMENT
  const deleteSettlement = async (settlementId) => {
    const confirmed = window.confirm(
      "Are you sure you want to delete this settlement?"
    );

    if (!confirmed) return;

    setError("");
    setMessage("");
    setSubmitting(true);

    try {
      await api.delete(`/settlements/${settlementId}`);

      setMessage("Settlement deleted successfully.");

      if (editingId === settlementId) {
        cancelEdit();
      }

      const response = await api.get(
        `/settlements/event/${eventId}`
      );

      setSettlements(response.data || []);
    } catch (err) {
      setError(
        err.response?.data?.message ||
        "Unable to delete settlement."
      );
    } finally {
      setSubmitting(false);
    }
  };

  // USE SETTLEMENT SUGGESTION
  const useSuggestion = (suggestion) => {
    setFromUserId(
      String(
        suggestion.fromUserId ??
        suggestion.fromUser?.userId ??
        ""
      )
    );

    setToUserId(
      String(
        suggestion.toUserId ??
        suggestion.toUser?.userId ??
        ""
      )
    );

    setAmount(String(suggestion.amount ?? ""));

    setMessage("Suggestion added to the settlement form.");
    setError("");

    window.scrollTo({
      top: document.body.scrollHeight,
      behavior: "smooth"
    });
  };

  return (
    <div style={{ padding: "25px" }}>

      <h1>Settlement Management</h1>

      {/* EVENT SELECTION */}
      <div style={{ marginBottom: "20px" }}>

        <label>Select Event: </label>

        <select
          value={eventId}
          onChange={(e) => handleEventChange(e.target.value)}
          disabled={eventsLoading || loading || submitting}
          style={{
            padding: "10px",
            width: "250px",
            marginLeft: "10px"
          }}
        >
          <option value="">Select Event</option>

          {events.map((event) => (
            <option
              key={event.eventId}
              value={event.eventId}
            >
              {event.eventName}
            </option>
          ))}
        </select>

        {eventsLoading && <p>Loading events...</p>}

        {events.length === 0 && !eventsLoading && (
          <p>No events available. Please create an event first.</p>
        )}

        <br />

        <button
          type="button"
          onClick={loadSuggestions}
          disabled={!eventId || loading || submitting}
          style={{
            ...buttonStyle,
            backgroundColor: "#2563eb"
          }}
        >
          View Settlement Suggestions
        </button>

        <button
          type="button"
          onClick={loadSettlements}
          disabled={!eventId || loading || submitting}
          style={{
            ...buttonStyle,
            backgroundColor: "#16a34a"
          }}
        >
          View Settlement History
        </button>

      </div>

      {/* LOADING */}
      {loading && <p>Loading...</p>}

      {/* ERROR */}
      {error && (
        <p style={{ color: "red" }}>
          {error}
        </p>
      )}

      {/* SUCCESS MESSAGE */}
      {message && (
        <p style={{ color: "green" }}>
          {message}
        </p>
      )}

      <hr />

      {/* SETTLEMENT SUGGESTIONS */}
      <h2>Settlement Suggestions</h2>

      {suggestions.length === 0 ? (
        <p>No settlement suggestions available.</p>
      ) : (
        <table
          border="1"
          cellPadding="10"
          style={{
            borderCollapse: "collapse",
            width: "100%",
            marginBottom: "25px"
          }}
        >
          <thead>
            <tr>
              <th>From User</th>
              <th>To User</th>
              <th>Amount</th>
              <th>Action</th>
            </tr>
          </thead>

          <tbody>
            {suggestions.map((item, index) => (
              <tr
                key={`${item.fromUserId}-${item.toUserId}-${index}`}
              >
                <td>
                  {item.fromUserName ||
                    item.fromUser?.fullName ||
                    item.fromUserId ||
                    "N/A"}
                </td>

                <td>
                  {item.toUserName ||
                    item.toUser?.fullName ||
                    item.toUserId ||
                    "N/A"}
                </td>

                <td>
                  ₹{Number(item.amount || 0).toFixed(2)}
                </td>

                <td>
                  <button
                    type="button"
                    onClick={() => useSuggestion(item)}
                    disabled={submitting}
                    style={{
                      ...buttonStyle,
                      backgroundColor: "#9333ea"
                    }}
                  >
                    Use Suggestion
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}

      <hr />

      {/* CREATE SETTLEMENT */}
      <h2>Create Settlement</h2>

      <form
        onSubmit={createSettlement}
        style={{
          display: "flex",
          flexWrap: "wrap",
          gap: "10px",
          marginBottom: "25px"
        }}
      >

        <input
          type="number"
          placeholder="From User ID"
          value={fromUserId}
          onChange={(e) => setFromUserId(e.target.value)}
          min="1"
          required
          style={{ padding: "10px" }}
        />

        <input
          type="number"
          placeholder="To User ID"
          value={toUserId}
          onChange={(e) => setToUserId(e.target.value)}
          min="1"
          required
          style={{ padding: "10px" }}
        />

        <input
          type="number"
          step="0.01"
          min="0.01"
          placeholder="Amount"
          value={amount}
          onChange={(e) => setAmount(e.target.value)}
          required
          style={{ padding: "10px" }}
        />

        <button
          type="submit"
          disabled={!eventId || submitting}
          style={{
            ...buttonStyle,
            backgroundColor: "#16a34a",
            opacity: submitting ? 0.6 : 1
          }}
        >
          {submitting ? "Processing..." : "Create Settlement"}
        </button>

      </form>

      <hr />

      {/* SETTLEMENT HISTORY */}
      <h2>Settlement History</h2>

      {settlements.length === 0 ? (
        <p>No settlements found for this event.</p>
      ) : (
        <table
          border="1"
          cellPadding="10"
          style={{
            borderCollapse: "collapse",
            width: "100%"
          }}
        >
          <thead>
            <tr>
              <th>ID</th>
              <th>From User</th>
              <th>To User</th>
              <th>Amount</th>
              <th>Status</th>
              <th>Actions</th>
            </tr>
          </thead>

          <tbody>
            {settlements.map((settlement) => (
              <tr key={settlement.settlementId}>

                <td>{settlement.settlementId}</td>

                <td>
                  {settlement.fromUserName ||
                    settlement.fromUserId}
                </td>

                <td>
                  {settlement.toUserName ||
                    settlement.toUserId}
                </td>

                {/* AMOUNT */}
                <td>
                  {editingId === settlement.settlementId ? (
                    <input
                      type="number"
                      min="0.01"
                      step="0.01"
                      value={editAmount}
                      onChange={(e) =>
                        setEditAmount(e.target.value)
                      }
                    />
                  ) : (
                    `₹${Number(settlement.amount || 0).toFixed(2)}`
                  )}
                </td>

                {/* STATUS */}
                <td>
                  {editingId === settlement.settlementId ? (
                    <select
                      value={editStatus}
                      onChange={(e) =>
                        setEditStatus(e.target.value)
                      }
                    >
                      <option value="PENDING">
                        PENDING
                      </option>

                      <option value="COMPLETED">
                        COMPLETED
                      </option>
                    </select>
                  ) : (
                    settlement.status
                  )}
                </td>

                {/* ACTIONS */}
                <td>
                  {editingId === settlement.settlementId ? (
                    <>
                      <button
                        type="button"
                        onClick={() =>
                          updateSettlement(
                            settlement.settlementId
                          )
                        }
                        disabled={submitting}
                        style={{
                          ...buttonStyle,
                          backgroundColor: "#16a34a"
                        }}
                      >
                        Save
                      </button>

                      <button
                        type="button"
                        onClick={cancelEdit}
                        disabled={submitting}
                        style={{
                          ...buttonStyle,
                          backgroundColor: "#64748b"
                        }}
                      >
                        Cancel
                      </button>
                    </>
                  ) : (
                    <>
                      <button
                        type="button"
                        onClick={() => startEdit(settlement)}
                        disabled={submitting}
                        style={{
                          ...buttonStyle,
                          backgroundColor: "#2563eb"
                        }}
                      >
                        Edit
                      </button>

                      <button
                        type="button"
                        onClick={() =>
                          deleteSettlement(
                            settlement.settlementId
                          )
                        }
                        disabled={submitting}
                        style={{
                          ...buttonStyle,
                          backgroundColor: "#dc2626"
                        }}
                      >
                        Delete
                      </button>
                    </>
                  )}
                </td>

              </tr>
            ))}
          </tbody>
        </table>
      )}

    </div>
  );
}

export default Settlements;
