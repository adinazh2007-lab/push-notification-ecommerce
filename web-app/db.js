// PostgreSQL connection pool
const { Pool } = require("pg");

const pool = new Pool({
  connectionString: process.env.DATABASE_URL || "postgres://postgres:postgres@localhost:5434/ecommerce",
});

async function init() {
  await pool.query(`
    CREATE TABLE IF NOT EXISTS push_notifications (
      id         SERIAL PRIMARY KEY,
      user_id    INTEGER      NOT NULL,
      title      VARCHAR(100) NOT NULL,
      message    TEXT         NOT NULL,
      type       VARCHAR(30)  NOT NULL,
      status     VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
      created_at TIMESTAMP    NOT NULL DEFAULT NOW()
    )`);
}

module.exports = { pool, init };
