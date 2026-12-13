// Frontend: talks to the REST API with fetch() and redraws the table without reloading the page
const API = "/items";
const $ = (id) => document.getElementById(id);
const TYPE_NAMES = { ORDER_UPDATE: "Order update", PROMOTION: "Promotion", CART_REMINDER: "Cart reminder", PRICE_DROP: "Price drop" };

async function request(url, options = {}) {
  const res = await fetch(url, { headers: { "Content-Type": "application/json" }, ...options });
  if (res.status === 204) return null;
  const data = await res.json();
  if (!res.ok) throw new Error(data.errors ? data.errors.join(", ") : data.error);
  return data;
}

function toast(text, isError = false) {
  const t = $("toast");
  t.textContent = text;
  t.className = "show" + (isError ? " error" : "");
  clearTimeout(t.timer);
  t.timer = setTimeout(() => (t.className = ""), 2500);
}

function escapeHtml(s) {
  return String(s).replace(/[&<>"']/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
}

// READ: load all notifications
async function loadItems() {
  const status = $("filter-status").value;
  const items = await request(API + (status ? `?status=${status}` : ""));
  render(items);
  updateStats();
}

async function updateStats() {
  const all = await request(API);
  const count = (s) => all.filter((n) => n.status === s).length;
  $("stats").innerHTML = [["Total", all.length], ["Pending", count("PENDING")], ["Sent", count("SENT")], ["Read", count("READ")]]
    .map(([label, value]) => `<div class="stat"><b>${value}</b><span>${label}</span></div>`).join("");
}

function render(items, highlightId) {
  $("empty").hidden = items.length > 0;
  $("rows").innerHTML = items.map((n) => `
    <tr class="${n.id === highlightId ? "highlight" : ""}">
      <td>#${n.id}</td>
      <td>${n.userId}</td>
      <td class="type">${TYPE_NAMES[n.type] || n.type}</td>
      <td><b>${escapeHtml(n.title)}</b><div class="msg">${escapeHtml(n.message)}</div></td>
      <td><span class="badge ${n.status}">${n.status}</span></td>
      <td>${new Date(n.createdAt).toLocaleString()}</td>
      <td><div class="actions">
        ${n.status === "PENDING" ? `<button class="small" onclick="setStatus(${n.id}, 'SENT')">Send</button>` : ""}
        <button class="small secondary" onclick="editItem(${n.id})">Edit</button>
        <button class="small danger" onclick="deleteItem(${n.id})">Delete</button>
      </div></td>
    </tr>`).join("");
}

// CREATE or UPDATE (PUT) from the form
$("form").addEventListener("submit", async (e) => {
  e.preventDefault();
  const id = $("id").value;
  const body = {
    userId: Number($("userId").value),
    title: $("title").value,
    message: $("message").value,
    type: $("type").value,
    status: $("status").value,
  };
  try {
    if (id) {
      await request(`${API}/${id}`, { method: "PUT", body: JSON.stringify(body) });
      toast(`Notification #${id} updated`);
    } else {
      const created = await request(API, { method: "POST", body: JSON.stringify(body) });
      toast(`Notification #${created.id} created`);
    }
    resetForm();
    loadItems();
  } catch (err) {
    toast(err.message, true);
  }
});

// READ ONE: fill the form for editing
async function editItem(id) {
  const n = await request(`${API}/${id}`);
  $("id").value = n.id;
  $("userId").value = n.userId;
  $("title").value = n.title;
  $("message").value = n.message;
  $("type").value = n.type;
  $("status").value = n.status;
  $("form-title").textContent = `Edit notification #${n.id}`;
  $("save").textContent = "Save changes";
  $("cancel").hidden = false;
  updatePreview();
  window.scrollTo({ top: 0, behavior: "smooth" });
}

// PARTIAL UPDATE (PATCH): only the status
async function setStatus(id, status) {
  await request(`${API}/${id}`, { method: "PATCH", body: JSON.stringify({ status }) });
  toast(`Notification #${id} sent to the customer`);
  loadItems();
}

// DELETE
async function deleteItem(id) {
  try {
    await request(`${API}/${id}`, { method: "DELETE" });
    toast(`Notification #${id} deleted`);
    loadItems();
  } catch (err) {
    toast(err.message, true);
  }
}

// Find by ID (GET /items/:id)
$("search-btn").addEventListener("click", async () => {
  const id = Number($("search-id").value);
  if (!id) return loadItems();
  try {
    const n = await request(`${API}/${id}`);
    render([n], n.id);
  } catch (err) {
    toast(err.message, true);
  }
});

function resetForm() {
  $("form").reset();
  $("id").value = "";
  $("form-title").textContent = "New notification";
  $("save").textContent = "Create";
  $("cancel").hidden = true;
  updatePreview();
}

function updatePreview() {
  $("pv-title").textContent = $("title").value || "Title";
  $("pv-message").textContent = $("message").value || "Message text";
}

$("cancel").addEventListener("click", resetForm);
$("filter-status").addEventListener("change", loadItems);
$("title").addEventListener("input", updatePreview);
$("message").addEventListener("input", updatePreview);

loadItems().catch((err) => toast("Cannot load data: " + err.message, true));
