
import { useEffect, useState } from "react";
import { FaBell, FaCheck, FaTrash } from "react-icons/fa";
import api from "../services/api";

function Notifications() {
  const [notifications, setNotifications] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const notifyNavbar = () => {
    window.dispatchEvent(new Event("notifications-updated"));
  };

  const fetchNotifications = async () => {
    try {
      setLoading(true);
      setError("");

      const response = await api.get("/notifications");
      setNotifications(response.data);
    } catch (err) {
      console.error("Error fetching notifications:", err);
      setError("Unable to load notifications. Please try again.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchNotifications();
  }, []);

  const handleMarkAsRead = async (id) => {
    try {
      await api.put(`/notifications/${id}/read`);

      setNotifications((previous) =>
        previous.map((notification) =>
          notification.id === id
            ? { ...notification, read: true }
            : notification
        )
      );

      notifyNavbar();
    } catch (err) {
      console.error("Error marking notification as read:", err);
      alert("Unable to mark notification as read.");
    }
  };

  const handleMarkAllAsRead = async () => {
    try {
      await api.put("/notifications/read-all");

      setNotifications((previous) =>
        previous.map((notification) => ({
          ...notification,
          read: true,
        }))
      );

      notifyNavbar();
    } catch (err) {
      console.error("Error marking all notifications as read:", err);
      alert("Unable to mark all notifications as read.");
    }
  };

  const handleDelete = async (id) => {
    if (!window.confirm("Are you sure you want to delete this notification?")) {
      return;
    }

    try {
      await api.delete(`/notifications/${id}`);

      setNotifications((previous) =>
        previous.filter((notification) => notification.id !== id)
      );

      notifyNavbar();
    } catch (err) {
      console.error("Error deleting notification:", err);
      alert("Unable to delete notification.");
    }
  };

  const unreadCount = notifications.filter(
    (notification) => !notification.read
  ).length;

  return (
    <div className="container py-5">
      <div className="d-flex justify-content-between align-items-center flex-wrap gap-3 mb-4">
        <div>
          <h2 className="fw-bold">
            <FaBell className="text-primary me-2" />
            My Notifications
          </h2>

          <p className="text-muted mb-0">
            You have {unreadCount} unread notifications.
          </p>
        </div>

        {unreadCount > 0 && (
          <button
            className="btn btn-primary"
            onClick={handleMarkAllAsRead}
          >
            <FaCheck className="me-2" />
            Mark All as Read
          </button>
        )}
      </div>

      {loading ? (
        <div className="text-center py-5">
          <div className="spinner-border text-primary" role="status"></div>
          <p className="mt-2">Loading notifications...</p>
        </div>
      ) : error ? (
        <div className="alert alert-danger">{error}</div>
      ) : notifications.length === 0 ? (
        <div className="card shadow-sm border-0 text-center p-5">
          <FaBell className="text-secondary fs-1 mb-3" />
          <h5>No Notifications</h5>
          <p className="text-muted mb-0">
            You don't have any notifications yet.
          </p>
        </div>
      ) : (
        <div className="d-flex flex-column gap-3">
          {notifications.map((notification) => (
            <div
              key={notification.id}
              className={`card shadow-sm ${
                notification.read ? "bg-white" : "border-primary bg-light"
              }`}
            >
              <div className="card-body d-flex justify-content-between align-items-start flex-wrap gap-3">
                <div className="d-flex gap-3">
                  <FaBell className="text-primary fs-4 mt-1" />

                  <div>
                    <div className="d-flex align-items-center gap-2 flex-wrap">
                      <h6 className="fw-bold mb-1">
                        {notification.type?.replaceAll("_", " ")}
                      </h6>

                      {!notification.read && (
                        <span className="badge bg-primary">New</span>
                      )}
                    </div>

                    <p className="mb-1">{notification.message}</p>

                    <small className="text-muted">
                      {new Date(notification.createdAt).toLocaleString()}
                    </small>
                  </div>
                </div>

                <div className="d-flex gap-2">
                  {!notification.read && (
                    <button
                      className="btn btn-sm btn-outline-success"
                      onClick={() => handleMarkAsRead(notification.id)}
                      title="Mark as read"
                    >
                      <FaCheck />
                    </button>
                  )}

                  <button
                    className="btn btn-sm btn-outline-danger"
                    onClick={() => handleDelete(notification.id)}
                    title="Delete notification"
                  >
                    <FaTrash />
                  </button>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

export default Notifications;
