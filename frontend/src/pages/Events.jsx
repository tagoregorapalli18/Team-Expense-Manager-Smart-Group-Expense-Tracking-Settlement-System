
import { useEffect, useState } from "react";
import api from "../services/api";

function Events() {
  const [events, setEvents] = useState([]);
  const [members, setMembers] = useState([]);
  const [selectedEvent, setSelectedEvent] = useState(null);

  const [eventForm, setEventForm] = useState({
    eventName: "",
    description: "",
    startDate: "",
    endDate: ""
  });

  const [editingId, setEditingId] = useState(null);
  const [userId, setUserId] = useState("");
  const [message, setMessage] = useState("");
  const [loading, setLoading] = useState(true);

  const loggedInUser = JSON.parse(
    localStorage.getItem("user") || "{}"
  );

  const creatorId =
    loggedInUser.userId || loggedInUser.id;

  // LOAD EVENTS
  const fetchEvents = async () => {
    try {
      const response = await api.get("/events");
      setEvents(response.data);
    } catch (error) {
      setMessage(
        error.response?.data?.message || "Failed to load events"
      );
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchEvents();
  }, []);

  // HANDLE FORM INPUTS
  const handleChange = (e) => {
    setEventForm({
      ...eventForm,
      [e.target.name]: e.target.value
    });
  };

  // CREATE / UPDATE EVENT
  const handleSubmit = async (e) => {
    e.preventDefault();
    setMessage("");

    try {
      if (editingId) {
        await api.put(`/events/${editingId}`, eventForm);
        setMessage("Event updated successfully!");
      } else {
        if (!creatorId) {
          setMessage("Creator user ID not found. Please login again.");
          return;
        }

        await api.post("/events", {
          ...eventForm,
          createdBy: Number(creatorId)
        });

        setMessage("Event created successfully!");
      }

      resetForm();
      await fetchEvents();
    } catch (error) {
      setMessage(
        error.response?.data?.message || "Event operation failed"
      );
    }
  };

  // EDIT EVENT
  const handleEdit = (event) => {
    setEditingId(event.eventId);

    setEventForm({
      eventName: event.eventName || "",
      description: event.description || "",
      startDate: event.startDate || "",
      endDate: event.endDate || ""
    });

    setMessage("");
    window.scrollTo({ top: 0, behavior: "smooth" });
  };

  // RESET FORM
  const resetForm = () => {
    setEditingId(null);

    setEventForm({
      eventName: "",
      description: "",
      startDate: "",
      endDate: ""
    });
  };

  // DELETE EVENT
  const handleDelete = async (eventId) => {
    if (!window.confirm("Are you sure you want to delete this event?")) {
      return;
    }

    try {
      await api.delete(`/events/${eventId}`);

      if (selectedEvent === eventId) {
        setSelectedEvent(null);
        setMembers([]);
      }

      setMessage("Event deleted successfully!");
      await fetchEvents();
    } catch (error) {
      setMessage(
        error.response?.data?.message || "Failed to delete event"
      );
    }
  };

  // LOAD MEMBERS
  const fetchMembers = async (eventId) => {
    try {
      const response = await api.get(
        `/events/${eventId}/members`
      );

      setMembers(response.data);
      setSelectedEvent(eventId);
      setMessage("");
    } catch (error) {
      setMessage(
        error.response?.data?.message || "Failed to load members"
      );
    }
  };

  // ADD MEMBER
  const handleAddMember = async (e) => {
    e.preventDefault();
    setMessage("");

    try {
      await api.post(
        `/events/${selectedEvent}/members`,
        { userId: Number(userId) }
      );

      setMessage("Member added successfully!");
      setUserId("");

      await fetchMembers(selectedEvent);
    } catch (error) {
      setMessage(
        error.response?.data?.message || "Failed to add member"
      );
    }
  };

  // REMOVE MEMBER
  const handleRemoveMember = async (memberId) => {
    if (!window.confirm("Remove this member from the event?")) {
      return;
    }

    try {
      await api.delete(
        `/events/${selectedEvent}/members/${memberId}`
      );

      setMessage("Member removed successfully!");
      await fetchMembers(selectedEvent);
    } catch (error) {
      setMessage(
        error.response?.data?.message || "Failed to remove member"
      );
    }
  };

  return (
    <div style={{ padding: "30px" }}>
      <h1>Event Management</h1>

      {/* CREATE / UPDATE EVENT */}
      <div
        style={{
          background: "white",
          padding: "20px",
          border: "1px solid #ddd",
          borderRadius: "8px",
          marginBottom: "25px"
        }}
      >
        <h2>{editingId ? "Update Event" : "Create New Event"}</h2>

        <form onSubmit={handleSubmit}>
          <input
            type="text"
            name="eventName"
            placeholder="Event Name"
            value={eventForm.eventName}
            onChange={handleChange}
            maxLength="150"
            required
          />

          <br /><br />

          <textarea
            name="description"
            placeholder="Event Description"
            value={eventForm.description}
            onChange={handleChange}
          />

          <br /><br />

          <label>Start Date</label>
          <br />
          <input
            type="date"
            name="startDate"
            value={eventForm.startDate}
            onChange={handleChange}
          />

          <br /><br />

          <label>End Date</label>
          <br />
          <input
            type="date"
            name="endDate"
            value={eventForm.endDate}
            onChange={handleChange}
          />

          <br /><br />

          <button type="submit">
            {editingId ? "Update Event" : "Create Event"}
          </button>

          {editingId && (
            <button
              type="button"
              onClick={resetForm}
              style={{ marginLeft: "10px" }}
            >
              Cancel
            </button>
          )}
        </form>
      </div>

      {/* MESSAGE */}
      {message && (
        <p style={{ color: "#2563eb" }}>{message}</p>
      )}

      {/* ALL EVENTS */}
      <h2>All Events</h2>

      {loading ? (
        <p>Loading events...</p>
      ) : events.length === 0 ? (
        <p>No events found.</p>
      ) : (
        events.map((event) => (
          <div
            key={event.eventId}
            style={{
              background: "white",
              padding: "20px",
              margin: "15px 0",
              border: "1px solid #ddd",
              borderRadius: "8px"
            }}
          >
            <h3>{event.eventName}</h3>

            <p>Event ID: {event.eventId}</p>
            <p>Description: {event.description || "N/A"}</p>
            <p>Start Date: {event.startDate || "N/A"}</p>
            <p>End Date: {event.endDate || "N/A"}</p>

            <button onClick={() => handleEdit(event)}>
              Edit
            </button>

            <button
              onClick={() => handleDelete(event.eventId)}
              style={{ marginLeft: "10px", background: "#dc2626" }}
            >
              Delete
            </button>

            <button
              onClick={() => fetchMembers(event.eventId)}
              style={{ marginLeft: "10px" }}
            >
              View Members
            </button>
          </div>
        ))
      )}

      {/* EVENT MEMBERS */}
      {selectedEvent && (
        <div style={{ marginTop: "30px" }}>
          <hr />

          <h2>Members of Event #{selectedEvent}</h2>

          <form onSubmit={handleAddMember}>
            <input
              type="number"
              placeholder="Enter User ID"
              value={userId}
              onChange={(e) => setUserId(e.target.value)}
              min="1"
              required
            />

            <button type="submit" style={{ marginLeft: "10px" }}>
              Add Member
            </button>
          </form>

          <h3>Member List</h3>

          {members.length === 0 ? (
            <p>No members found.</p>
          ) : (
            members.map((member) => (
              <div
                key={member.userId}
                style={{
                  background: "white",
                  padding: "15px",
                  margin: "10px 0",
                  border: "1px solid #ddd",
                  borderRadius: "8px"
                }}
              >
                <h4>{member.fullName}</h4>
                <p>User ID: {member.userId}</p>
                <p>Email: {member.email}</p>
                <p>Role: {member.memberRole}</p>

                <button
                  onClick={() => handleRemoveMember(member.userId)}
                  style={{ background: "#dc2626" }}
                >
                  Remove Member
                </button>
              </div>
            ))
          )}
        </div>
      )}
    </div>
  );
}

export default Events;
