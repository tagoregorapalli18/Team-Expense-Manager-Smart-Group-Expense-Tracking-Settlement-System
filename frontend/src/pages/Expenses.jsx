
import { useEffect, useState } from "react";
import api from "../services/api";

function Expenses() {
  const [events, setEvents] = useState([]);
  const [categories, setCategories] = useState([]);
  const [expenses, setExpenses] = useState([]);

  const [editingId, setEditingId] = useState(null);

  const [splits, setSplits] = useState([]);
  const [splitMessage, setSplitMessage] = useState("");
  const [selectedExpenseId, setSelectedExpenseId] = useState(null);

  const [customMembers, setCustomMembers] = useState([]);
  const [customShares, setCustomShares] = useState({});
  const [customExpense, setCustomExpense] = useState(null);
  const [customMessage, setCustomMessage] = useState("");

  const [form, setForm] = useState({
    eventId: "",
    categoryId: "",
    description: "",
    amount: "",
    expenseDate: new Date().toISOString().split("T")[0]
  });

  const [message, setMessage] = useState("");
  const [loading, setLoading] = useState(true);

  const user = JSON.parse(localStorage.getItem("user") || "null");

  // BUTTON STYLES
  const buttonStyle = {
    border: "none",
    padding: "8px 14px",
    borderRadius: "5px",
    color: "white",
    cursor: "pointer",
    margin: "3px",
    fontWeight: "500"
  };

  const resetForm = () => {
    setEditingId(null);
    setForm({
      eventId: "",
      categoryId: "",
      description: "",
      amount: "",
      expenseDate: new Date().toISOString().split("T")[0]
    });
  };

  // FETCH DATA
  const fetchData = async () => {
    try {
      const [eventResponse, categoryResponse, expenseResponse] =
        await Promise.all([
          api.get("/events"),
          api.get("/categories"),
          api.get("/expenses")
        ]);

      setEvents(eventResponse.data);
      setCategories(categoryResponse.data);
      setExpenses(expenseResponse.data);
    } catch (error) {
      setMessage(
        error.response?.data?.message || "Failed to load data."
      );
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchData();
  }, []);

  const handleChange = (e) => {
    setForm({
      ...form,
      [e.target.name]: e.target.value
    });
  };

  // CREATE OR UPDATE EXPENSE
  const handleSubmit = async (e) => {
    e.preventDefault();
    setMessage("");

    if (!user?.userId) {
      setMessage("Please login again.");
      return;
    }

    try {
      const existingExpense = expenses.find(
        expense => expense.expenseId === editingId
      );

      if (editingId && !existingExpense) {
        setMessage("Expense not found. Please refresh.");
        return;
      }

      const expenseData = {
        eventId: Number(form.eventId),
        paidBy: editingId
          ? Number(existingExpense.paidBy)
          : Number(user.userId),
        categoryId: Number(form.categoryId),
        description: form.description,
        amount: Number(form.amount),
        expenseDate: form.expenseDate
      };

      if (editingId) {
        await api.put(`/expenses/${editingId}`, expenseData);
        setMessage("Expense updated successfully!");
      } else {
        await api.post("/expenses", expenseData);
        setMessage("Expense created successfully!");
      }

      resetForm();
      await fetchData();
    } catch (error) {
      setMessage(
        error.response?.data?.message || "Failed to save expense."
      );
    }
  };

  // EDIT EXPENSE
  const handleEdit = (expense) => {
    setEditingId(expense.expenseId);

    setForm({
      eventId: String(expense.eventId),
      categoryId: String(expense.categoryId),
      description: expense.description,
      amount: String(expense.amount),
      expenseDate: expense.expenseDate
    });

    setMessage("");
    window.scrollTo({ top: 0, behavior: "smooth" });
  };

  // DELETE EXPENSE
  const handleDelete = async (expenseId) => {
    if (!window.confirm("Are you sure you want to delete this expense?")) {
      return;
    }

    try {
      await api.delete(`/expenses/${expenseId}`);

      if (editingId === expenseId) resetForm();

      if (selectedExpenseId === expenseId) {
        setSelectedExpenseId(null);
        setSplits([]);
      }

      if (customExpense?.expenseId === expenseId) {
        setCustomExpense(null);
        setCustomMembers([]);
      }

      setMessage("Expense deleted successfully!");
      await fetchData();
    } catch (error) {
      setMessage(
        error.response?.data?.message || "Failed to delete expense."
      );
    }
  };

  // EQUAL SPLIT
  const handleEqualSplit = async (expenseId) => {
    setSplitMessage("");
    setSplits([]);
    setSelectedExpenseId(expenseId);
    setCustomExpense(null);

    try {
      const response = await api.post(
        `/expenses/${expenseId}/split/equal`
      );

      setSplits(response.data);
      setSplitMessage("Equal split calculated successfully!");
    } catch (error) {
      setSplitMessage(
        error.response?.data?.message ||
        "Failed to calculate equal split."
      );
    }
  };

  // OPEN CUSTOM SPLIT FORM
  const handleOpenCustomSplit = async (expense) => {
    setCustomMessage("");
    setCustomMembers([]);
    setCustomShares({});
    setCustomExpense(expense);

    setSelectedExpenseId(null);
    setSplits([]);

    try {
      const response = await api.get(
        `/events/${expense.eventId}/members`
      );

      setCustomMembers(response.data);

      if (response.data.length === 0) {
        setCustomMessage("This event has no members.");
      }
    } catch (error) {
      setCustomMessage(
        error.response?.data?.message ||
        "Failed to load event members."
      );
    }
  };

  // HANDLE CUSTOM SHARE AMOUNT
  const handleShareChange = (userId, amount) => {
    setCustomShares(previous => ({
      ...previous,
      [userId]: amount
    }));
  };

  // SUBMIT CUSTOM SPLIT
  const handleCustomSplit = async (e) => {
    e.preventDefault();
    setCustomMessage("");

    const requests = customMembers.map(member => ({
      userId: member.userId,
      shareAmount: Number(customShares[member.userId] || 0)
    }));

    if (requests.some(item => item.shareAmount <= 0)) {
      setCustomMessage(
        "Enter a share amount greater than zero for every member."
      );
      return;
    }

    const totalShares = requests.reduce(
      (total, item) => total + item.shareAmount,
      0
    );

    const expenseAmount = Number(customExpense.amount);

    if (Math.abs(totalShares - expenseAmount) > 0.001) {
      setCustomMessage(
        `Total shares must equal ₹${expenseAmount.toFixed(2)}. Current total: ₹${totalShares.toFixed(2)}.`
      );
      return;
    }

    try {
      const response = await api.post(
        `/expenses/${customExpense.expenseId}/split/custom`,
        requests
      );

      setSplits(response.data);
      setSelectedExpenseId(customExpense.expenseId);
      setCustomExpense(null);
      setCustomMembers([]);
      setCustomShares({});
      setCustomMessage("");
      setSplitMessage("Custom split calculated successfully!");
    } catch (error) {
      setCustomMessage(
        error.response?.data?.message ||
        "Failed to calculate custom split."
      );
    }
  };

  return (
    <div style={{ padding: "30px" }}>

      <h1>Expense Management</h1>

      <h2>{editingId ? "Update Expense" : "Add New Expense"}</h2>

      {/* EXPENSE FORM */}
      <form
        onSubmit={handleSubmit}
        style={{
          maxWidth: "500px",
          display: "flex",
          flexDirection: "column",
          gap: "12px"
        }}
      >
        <select
          name="eventId"
          value={form.eventId}
          onChange={handleChange}
          required
        >
          <option value="">Select Event</option>
          {events.map(event => (
            <option key={event.eventId} value={event.eventId}>
              {event.eventName}
            </option>
          ))}
        </select>

        <select
          name="categoryId"
          value={form.categoryId}
          onChange={handleChange}
          required
        >
          <option value="">Select Category</option>
          {categories.map(category => (
            <option key={category.categoryId} value={category.categoryId}>
              {category.categoryName}
            </option>
          ))}
        </select>

        <input
          type="text"
          name="description"
          placeholder="Expense Description"
          value={form.description}
          onChange={handleChange}
          maxLength="255"
          required
        />

        <input
          type="number"
          name="amount"
          placeholder="Amount"
          value={form.amount}
          onChange={handleChange}
          min="0.01"
          step="0.01"
          required
        />

        <label>Expense Date</label>

        <input
          type="date"
          name="expenseDate"
          value={form.expenseDate}
          onChange={handleChange}
          required
        />

        <button type="submit">
          {editingId ? "Update Expense" : "Add Expense"}
        </button>

        {editingId && (
          <button type="button" onClick={resetForm}>
            Cancel Edit
          </button>
        )}
      </form>

      {message && <p>{message}</p>}

      <hr />

      {/* ALL EXPENSES */}
      <h2>All Expenses</h2>

      {loading ? (
        <p>Loading expenses...</p>
      ) : expenses.length === 0 ? (
        <p>No expenses found.</p>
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
              <th>Event ID</th>
              <th>Description</th>
              <th>Category</th>
              <th>Paid By</th>
              <th>Amount</th>
              <th>Date</th>
              <th>Actions</th>
            </tr>
          </thead>

          <tbody>
            {expenses.map(expense => (
              <tr key={expense.expenseId}>
                <td>{expense.expenseId}</td>
                <td>{expense.eventId}</td>
                <td>{expense.description}</td>
                <td>{expense.categoryName}</td>
                <td>{expense.payerName}</td>
                <td>₹{expense.amount}</td>
                <td>{expense.expenseDate}</td>

                <td>
                  {/* EDIT BUTTON - BLUE */}
                  <button
                    onClick={() => handleEdit(expense)}
                    style={{
                      ...buttonStyle,
                      backgroundColor: "#2563eb"
                    }}
                  >
                    Edit
                  </button>

                  {/* DELETE BUTTON - RED */}
                  <button
                    onClick={() => handleDelete(expense.expenseId)}
                    style={{
                      ...buttonStyle,
                      backgroundColor: "#dc2626"
                    }}
                  >
                    Delete
                  </button>

                  {/* EQUAL SPLIT BUTTON - GREEN */}
                  <button
                    onClick={() => handleEqualSplit(expense.expenseId)}
                    style={{
                      ...buttonStyle,
                      backgroundColor: "#16a34a"
                    }}
                  >
                    Equal Split
                  </button>

                  {/* CUSTOM SPLIT BUTTON - PURPLE */}
                  <button
                    onClick={() => handleOpenCustomSplit(expense)}
                    style={{
                      ...buttonStyle,
                      backgroundColor: "#9333ea"
                    }}
                  >
                    Custom Split
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}

      {/* CUSTOM SPLIT FORM */}
      {customExpense && (
        <div style={{ marginTop: "30px" }}>
          <hr />

          <h2>Custom Split</h2>

          <p>Expense: {customExpense.description}</p>
          <p>Total Amount: ₹{customExpense.amount}</p>

          {customMembers.length > 0 && (
            <form onSubmit={handleCustomSplit}>
              <table
                border="1"
                cellPadding="10"
                style={{ borderCollapse: "collapse" }}
              >
                <thead>
                  <tr>
                    <th>Member</th>
                    <th>User ID</th>
                    <th>Share Amount (₹)</th>
                  </tr>
                </thead>

                <tbody>
                  {customMembers.map(member => (
                    <tr key={member.userId}>
                      <td>{member.fullName}</td>
                      <td>{member.userId}</td>

                      <td>
                        <input
                          type="number"
                          min="0.01"
                          step="0.01"
                          required
                          value={customShares[member.userId] || ""}
                          onChange={e =>
                            handleShareChange(
                              member.userId,
                              e.target.value
                            )
                          }
                          placeholder="Enter amount"
                        />
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>

              <p>
                Enter shares whose total equals ₹
                {Number(customExpense.amount).toFixed(2)}.
              </p>

              <button
                type="submit"
                style={{
                  ...buttonStyle,
                  backgroundColor: "#9333ea"
                }}
              >
                Calculate Custom Split
              </button>

              <button
                type="button"
                onClick={() => {
                  setCustomExpense(null);
                  setCustomMembers([]);
                  setCustomShares({});
                  setCustomMessage("");
                }}
                style={{
                  ...buttonStyle,
                  backgroundColor: "#64748b"
                }}
              >
                Cancel
              </button>
            </form>
          )}

          {customMessage && <p>{customMessage}</p>}
        </div>
      )}

      {/* SPLIT RESULTS */}
      {selectedExpenseId && (
        <div style={{ marginTop: "30px" }}>
          <hr />

          <h2>Split Results</h2>
          <h3>Expense ID: {selectedExpenseId}</h3>

          {splitMessage && <p>{splitMessage}</p>}

          {splits.length > 0 && (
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
                  <th>Split ID</th>
                  <th>User ID</th>
                  <th>Member Name</th>
                  <th>Share Amount</th>
                </tr>
              </thead>

              <tbody>
                {splits.map(split => (
                  <tr key={split.splitId}>
                    <td>{split.splitId}</td>
                    <td>{split.userId}</td>
                    <td>{split.userName}</td>
                    <td>₹{split.shareAmount}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      )}

    </div>
  );
}

export default Expenses;
