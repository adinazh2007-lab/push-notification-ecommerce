// REST API for Push Notifications: GET/POST/PUT/PATCH/DELETE on /items
const express = require("express");
const path = require("path");
const { pool, init } = require("./db");

const app = express();
app.use(express.json());
app.use(express.static(path.join(__dirname, "public")));

const TYPES = ["ORDER_UPDATE", "PROMOTION", "CART_REMINDER", "PRICE_DROP"];
const STATUSES = ["PENDING", "SENT", "READ"];
const COLUMNS = "id, user_id AS \"userId\", title, message, type, status, created_at AS \"createdAt\"";

// Checks the body. partial=true is used by PATCH (only sent fields are checked).
function validate(body, partial = false) {
  const errors = [];
  const has = (k) => body[k] !== undefined;
  if (!partial || has("userId")) {
    if (!Number.isInteger(Number(body.userId)) || Number(body.userId) <= 0) errors.push("userId must be a positive integer");
  }
  if (!partial || has("title")) {
    if (!body.title || !String(body.title).trim()) errors.push("title is required");
    else if (String(body.title).length > 100) errors.push("title must be at most 100 characters");
  }
  if (!partial || has("message")) {
    if (!body.message || !String(body.message).trim()) errors.push("message is required");
  }
  if (!partial || has("type")) {
    if (!TYPES.includes(body.type)) errors.push("type must be one of " + TYPES.join(", "));
  }
  if (has("status") && !STATUSES.includes(body.status)) errors.push("status must be one of " + STATUSES.join(", "));
  return errors;
}

function parseId(req, res) {
  const id = Number(req.params.id);
  if (!Number.isInteger(id) || id <= 0) {
    res.status(400).json({ error: "id must be a positive integer" });
    return null;
  }
  return id;
}

// GET /items  (optional filters: ?status=SENT&type=PROMOTION)
app.get("/items", async (req, res, next) => {
  try {
    const where = [];
    const params = [];
    if (req.query.status) { params.push(req.query.status); where.push(`status = $${params.length}`); }
    if (req.query.type) { params.push(req.query.type); where.push(`type = $${params.length}`); }
    const sql = `SELECT ${COLUMNS} FROM push_notifications ${where.length ? "WHERE " + where.join(" AND ") : ""} ORDER BY id`;
    const { rows } = await pool.query(sql, params);
    res.json(rows);
  } catch (e) { next(e); }
});

// GET /items/:id
app.get("/items/:id", async (req, res, next) => {
  const id = parseId(req, res); if (id === null) return;
  try {
    const { rows } = await pool.query(`SELECT ${COLUMNS} FROM push_notifications WHERE id = $1`, [id]);
    if (!rows.length) return res.status(404).json({ error: "Notification not found" });
    res.json(rows[0]);
  } catch (e) { next(e); }
});

// POST /items
app.post("/items", async (req, res, next) => {
  const errors = validate(req.body);
  if (errors.length) return res.status(400).json({ errors });
  const { userId, title, message, type, status = "PENDING" } = req.body;
  try {
    const { rows } = await pool.query(
      `INSERT INTO push_notifications (user_id, title, message, type, status)
       VALUES ($1, $2, $3, $4, $5) RETURNING ${COLUMNS}`,
      [userId, title.trim(), message.trim(), type, status]
    );
    res.status(201).json(rows[0]);
  } catch (e) { next(e); }
});

// PUT /items/:id  (full update)
app.put("/items/:id", async (req, res, next) => {
  const id = parseId(req, res); if (id === null) return;
  const errors = validate(req.body);
  if (!req.body.status) errors.push("status is required");
  if (errors.length) return res.status(400).json({ errors });
  const { userId, title, message, type, status } = req.body;
  try {
    const { rows } = await pool.query(
      `UPDATE push_notifications SET user_id = $1, title = $2, message = $3, type = $4, status = $5
       WHERE id = $6 RETURNING ${COLUMNS}`,
      [userId, title.trim(), message.trim(), type, status, id]
    );
    if (!rows.length) return res.status(404).json({ error: "Notification not found" });
    res.json(rows[0]);
  } catch (e) { next(e); }
});

// PATCH /items/:id  (partial update, e.g. only the status)
app.patch("/items/:id", async (req, res, next) => {
  const id = parseId(req, res); if (id === null) return;
  const errors = validate(req.body, true);
  if (errors.length) return res.status(400).json({ errors });
  const map = { userId: "user_id", title: "title", message: "message", type: "type", status: "status" };
  const sets = [];
  const params = [];
  for (const [key, column] of Object.entries(map)) {
    if (req.body[key] !== undefined) { params.push(req.body[key]); sets.push(`${column} = $${params.length}`); }
  }
  if (!sets.length) return res.status(400).json({ error: "Nothing to update" });
  params.push(id);
  try {
    const { rows } = await pool.query(
      `UPDATE push_notifications SET ${sets.join(", ")} WHERE id = $${params.length} RETURNING ${COLUMNS}`, params);
    if (!rows.length) return res.status(404).json({ error: "Notification not found" });
    res.json(rows[0]);
  } catch (e) { next(e); }
});

// DELETE /items/:id
app.delete("/items/:id", async (req, res, next) => {
  const id = parseId(req, res); if (id === null) return;
  try {
    const { rowCount } = await pool.query("DELETE FROM push_notifications WHERE id = $1", [id]);
    if (!rowCount) return res.status(404).json({ error: "Notification not found" });
    res.status(204).end();
  } catch (e) { next(e); }
});

app.use((err, req, res, next) => {
  console.error(err);
  res.status(500).json({ error: "Server error" });
});

const PORT = process.env.PORT || 3001;
init()
  .then(() => app.listen(PORT, () => console.log(`Server running at http://localhost:${PORT}`)))
  .catch((e) => { console.error("Cannot connect to PostgreSQL:", e.message); process.exit(1); });
