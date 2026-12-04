const API_BASE = "/api/v1/theatre-bookings";
const API = "/api/v1";

if (!sessionStorage.getItem("token")) location.replace("login.html");

let config = { seatTypes: [], showTimes: [], audis: [], seatsPerShow: 100 };
let movies = [];
let allBookings = [];
let editingId = null;

const $ = (id) => document.getElementById(id);
const rupee = new Intl.NumberFormat("en-IN", { style: "currency", currency: "INR" });
const cap = (s) => s.charAt(0) + s.slice(1).toLowerCase();

function escapeHtml(v) {
  return String(v ?? "").replace(/[&<>"']/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
}
function formatDate(iso) { if (!iso) return ""; const [y, m, d] = iso.split("-"); return `${d}-${m}-${y}`; }
function todayIso() { const d = new Date(); d.setMinutes(d.getMinutes() - d.getTimezoneOffset()); return d.toISOString().slice(0, 10); }

function clearSession() { sessionStorage.clear(); location.replace("login.html"); }

async function api(url, options = {}) {
  const res = await fetch(url, {
    ...options,
    headers: { "Content-Type": "application/json", Authorization: "Bearer " + sessionStorage.getItem("token") }
  });
  if (res.status === 401) { clearSession(); throw new Error("Session expired. Please log in again."); }
  if (res.status === 204) return null;
  let data = null;
  try { data = await res.json(); } catch (e) { /* no body */ }
  if (!res.ok) throw new Error((data && data.message) || `Request failed (status ${res.status})`);
  return data;
}

function showLoading(on) { $("loading").classList.toggle("d-none", !on); }

function showNotification(message, type = "success") {
  const box = document.createElement("div");
  box.className = `alert alert-${type} alert-dismissible fade show`;
  box.setAttribute("role", "alert");
  const text = document.createElement("span");
  text.textContent = message;
  const close = document.createElement("button");
  close.type = "button"; close.className = "btn-close"; close.setAttribute("data-bs-dismiss", "alert");
  box.append(text, close);
  $("notifications").prepend(box);
  setTimeout(() => { if (box.isConnected) bootstrap.Alert.getOrCreateInstance(box).close(); }, 5000);
}

function fillSelect(sel, items, valueFn, labelFn, placeholder, disabledFn) {
  sel.innerHTML = "";
  const ph = document.createElement("option");
  ph.value = ""; ph.textContent = placeholder;
  sel.appendChild(ph);
  items.forEach((it) => {
    const o = document.createElement("option");
    o.value = valueFn(it); o.textContent = labelFn(it);
    if (disabledFn && disabledFn(it)) o.disabled = true;
    sel.appendChild(o);
  });
}

/* ---------- bookings table / dashboard ---------- */
function rowHtml(b, withActions) {
  const actions = withActions
    ? `<td class="text-nowrap">
         <button class="btn btn-sm btn-outline-warning me-1" data-action="edit" data-id="${b.bookingId}">Edit</button>
         <button class="btn btn-sm btn-outline-danger" data-action="delete" data-id="${b.bookingId}">Delete</button>
       </td>` : "";
  return `<tr>
    <td>${escapeHtml(b.bookingId)}</td><td>${escapeHtml(b.customerName)}</td><td>${escapeHtml(b.movieName)}</td>
    <td>Audi ${escapeHtml(b.audiNumber)}</td><td>${escapeHtml(formatDate(b.showDate))}</td><td>${escapeHtml(b.showTime)}</td>
    <td><span class="badge badge-seat">${escapeHtml(cap(b.seatType))}</span></td><td>${escapeHtml(b.seatsBooked)}</td>
    <td>${rupee.format(b.unitPrice)}</td><td>${rupee.format(b.totalAmount)}</td>${actions}</tr>`;
}

function renderBookings(list, bodyId = "bookingsBody", withActions = true, emptyText = "No bookings found. Add your first booking using the form.") {
  const cols = withActions ? 11 : 10;
  $(bodyId).innerHTML = list.length
    ? list.map((b) => rowHtml(b, withActions)).join("")
    : `<tr><td colspan="${cols}" class="empty-state">${escapeHtml(emptyText)}</td></tr>`;
}

function renderDashboard(list) {
  $("statBookings").textContent = list.length;
  $("statSeats").textContent = list.reduce((s, b) => s + Number(b.seatsBooked), 0);
  $("statRevenue").textContent = rupee.format(list.reduce((s, b) => s + Number(b.totalAmount), 0));
  $("statMovies").textContent = new Set(list.map((b) => b.movieId)).size;
}

async function loadCustomers() {
  const names = await api(`${API_BASE}/customers`);
  const current = $("reportCustomer").value;
  fillSelect($("reportCustomer"), names, (n) => n, (n) => n, names.length ? "Select customer" : "No customers yet");
  $("reportCustomer").value = current;
}

async function loadBookings() {
  showLoading(true);
  try {
    allBookings = await api(API_BASE);
    renderBookings(allBookings);
    renderDashboard(allBookings);
    await loadCustomers();
  } catch (e) {
    showNotification("Could not load bookings: " + e.message, "danger");
  } finally {
    showLoading(false);
  }
}

/* ---------- booking form ---------- */
function updateTotalPreview() {
  const t = config.seatTypes.find((x) => x.name === $("seatType").value);
  const price = t ? Number(t.price) : 0;
  const seats = Number($("seatsBooked").value);
  $("pricePerSeat").value = rupee.format(price);
  $("totalPreview").textContent = rupee.format(seats > 0 ? seats * price : 0);
}

async function loadFormShows(selectedId) {
  const movieId = $("movieId").value, date = $("showDate").value, sel = $("showId");
  if (!movieId || !date) { fillSelect(sel, [], () => "", () => "", "Select movie and date first"); return; }
  try {
    const list = await api(`${API}/shows?movieId=${encodeURIComponent(movieId)}&date=${encodeURIComponent(date)}`);
    fillSelect(sel, list, (s) => s.showId,
      (s) => `${s.showTime} • Audi ${s.audiNumber} • ${s.availableSeats} seats left`,
      list.length ? "Select a show" : "No shows on this date", (s) => s.availableSeats <= 0);
    if (selectedId) sel.value = selectedId;
  } catch (e) { showNotification(e.message, "danger"); }
}

function resetForm() {
  editingId = null;
  const form = $("bookingForm");
  form.reset();
  form.classList.remove("was-validated");
  fillSelect($("showId"), [], () => "", () => "", "Select movie and date first");
  $("formHeading").textContent = "Add Booking";
  $("submitBtn").textContent = "Add Booking";
  updateTotalPreview();
}

async function submitBooking(event) {
  event.preventDefault();
  const form = $("bookingForm");
  if (!form.checkValidity() || !$("customerName").value.trim()) {
    form.classList.add("was-validated");
    showNotification("Please fix the highlighted fields.", "danger");
    return;
  }
  const payload = {
    customerName: $("customerName").value.trim(),
    showId: Number($("showId").value),
    seatType: $("seatType").value,
    seatsBooked: parseInt($("seatsBooked").value, 10)
  };
  const isEdit = editingId !== null;
  try {
    await api(isEdit ? `${API_BASE}/${editingId}` : API_BASE, { method: isEdit ? "PUT" : "POST", body: JSON.stringify(payload) });
    showNotification(isEdit ? "Booking updated successfully." : "Booking added successfully.");
    resetForm();
    await Promise.all([loadBookings(), loadShowsTable()]);
  } catch (e) { showNotification(e.message, "danger"); }
}

async function editBooking(id) {
  const b = allBookings.find((x) => x.bookingId === id);
  if (!b) { showNotification("Booking not found. Refresh and try again.", "danger"); return; }
  editingId = b.bookingId;
  $("customerName").value = b.customerName;
  $("movieId").value = b.movieId;
  $("showDate").value = b.showDate;
  await loadFormShows(b.showId);
  $("seatType").value = b.seatType;
  $("seatsBooked").value = b.seatsBooked;
  $("formHeading").textContent = "Edit Booking";
  $("submitBtn").textContent = "Update Booking";
  $("bookingForm").classList.remove("was-validated");
  updateTotalPreview();
  $("bookingForm").scrollIntoView({ behavior: "smooth", block: "center" });
}

async function deleteBooking(id) {
  if (!window.confirm(`Delete booking #${id}? This cannot be undone.`)) return;
  try {
    await api(`${API_BASE}/${id}`, { method: "DELETE" });
    showNotification(`Booking #${id} deleted successfully.`);
    if (editingId === id) resetForm();
    clearReport();
    await Promise.all([loadBookings(), loadShowsTable()]);
  } catch (e) { showNotification(e.message, "danger"); }
}

/* ---------- manage shows ---------- */
async function loadShowsTable(date = $("showsFilterDate").value) {
  try {
    const list = await api(date ? `${API}/shows?date=${encodeURIComponent(date)}` : `${API}/shows`);
    $("showsInfo").textContent = `(${list.length} shown • ${config.seatsPerShow} seats per show)`;
    $("showsBody").innerHTML = list.length
      ? list.map((s) => `<tr><td>${s.showId}</td><td>${escapeHtml(s.movieName)}</td><td>Audi ${s.audiNumber}</td>
          <td>${escapeHtml(formatDate(s.showDate))}</td><td>${escapeHtml(s.showTime)}</td>
          <td>${s.totalSeats - s.availableSeats}</td><td>${s.availableSeats}</td>
          <td><button class="btn btn-sm btn-outline-danger" data-show-id="${s.showId}">Delete</button></td></tr>`).join("")
      : `<tr><td colspan="8" class="empty-state">No shows found for this selection.</td></tr>`;
  } catch (e) { showNotification("Could not load shows: " + e.message, "danger"); }
}

async function addShow() {
  const payload = {
    movieId: Number($("showMovie").value), audiNumber: Number($("showAudi").value),
    showDate: $("showAddDate").value, showTime: $("showAddTime").value
  };
  if (!payload.movieId || !payload.audiNumber || !payload.showDate || !payload.showTime) {
    showNotification("Select movie, audi, date and time to add a show.", "danger"); return;
  }
  try {
    await api(`${API}/shows`, { method: "POST", body: JSON.stringify(payload) });
    showNotification("Show added successfully.");
    await loadShowsTable();
  } catch (e) { showNotification(e.message, "danger"); }
}

async function deleteShow(id) {
  if (!window.confirm(`Delete show #${id}?`)) return;
  try {
    await api(`${API}/shows/${id}`, { method: "DELETE" });
    showNotification("Show deleted successfully.");
    await loadShowsTable();
  } catch (e) { showNotification(e.message, "danger"); }
}

/* ---------- reports ---------- */
async function runReport(url, label) {
  try {
    const list = await api(url);
    renderBookings(list, "reportBody", false, "No bookings match this filter.");
    $("reportCount").textContent = `${list.length} result(s) for ${label}`;
  } catch (e) { showNotification(e.message, "danger"); }
}
function searchByDate() {
  const v = $("reportDate").value;
  if (!v) { showNotification("Please select a show date.", "danger"); return; }
  runReport(`${API_BASE}/reports/date?showDate=${encodeURIComponent(v)}`, `date ${formatDate(v)}`);
}
function searchByMovie() {
  const v = $("reportMovie").value;
  if (!v) { showNotification("Please select a movie.", "danger"); return; }
  runReport(`${API_BASE}/reports/movie?movieName=${encodeURIComponent(v)}`, `movie "${v}"`);
}
function searchByCustomer() {
  const v = $("reportCustomer").value;
  if (!v) { showNotification("Please select a customer.", "danger"); return; }
  runReport(`${API_BASE}/reports/customer?customerName=${encodeURIComponent(v)}`, `customer "${v}"`);
}
function clearReport() {
  $("reportDate").value = ""; $("reportMovie").value = ""; $("reportCustomer").value = "";
  $("reportBody").innerHTML = "";
  $("reportCount").textContent = "No report run yet.";
}

/* ---------- start-up ---------- */
async function init() {
  $("managerEmail").textContent = sessionStorage.getItem("email") || "";
  try {
    [config, movies] = await Promise.all([api(`${API}/config`), api(`${API}/movies`)]);
  } catch (e) { showNotification("Could not load settings: " + e.message, "danger"); return; }

  fillSelect($("movieId"), movies, (m) => m.movieId, (m) => m.movieName, "Select movie");
  fillSelect($("showMovie"), movies, (m) => m.movieId, (m) => m.movieName, "Select movie");
  fillSelect($("reportMovie"), movies, (m) => m.movieName, (m) => m.movieName, "Select movie");
  fillSelect($("seatType"), config.seatTypes, (t) => t.name, (t) => `${cap(t.name)} – ${rupee.format(t.price)}`, "Select seat type");
  fillSelect($("showAudi"), config.audis, (a) => a, (a) => `Audi ${a}`, "Select audi");
  fillSelect($("showAddTime"), config.showTimes, (t) => t, (t) => t, "Select time");
  fillSelect($("showId"), [], () => "", () => "", "Select movie and date first");
  $("showDate").min = todayIso();
  $("showAddDate").min = todayIso();
  $("showsFilterDate").value = todayIso();
  updateTotalPreview();

  await Promise.all([loadBookings(), loadShowsTable()]);
}

document.addEventListener("DOMContentLoaded", () => {
  $("bookingForm").addEventListener("submit", submitBooking);
  $("resetBtn").addEventListener("click", resetForm);
  $("movieId").addEventListener("change", () => loadFormShows());
  $("showDate").addEventListener("change", () => loadFormShows());
  $("seatType").addEventListener("change", updateTotalPreview);
  $("seatsBooked").addEventListener("input", updateTotalPreview);
  $("addShowBtn").addEventListener("click", addShow);
  $("filterShowsBtn").addEventListener("click", () => loadShowsTable());
  $("allShowsBtn").addEventListener("click", () => { $("showsFilterDate").value = ""; loadShowsTable(""); });
  $("searchDateBtn").addEventListener("click", searchByDate);
  $("searchMovieBtn").addEventListener("click", searchByMovie);
  $("searchCustomerBtn").addEventListener("click", searchByCustomer);
  $("clearReportBtn").addEventListener("click", clearReport);
  $("logoutBtn").addEventListener("click", async () => {
    try { await api(`${API}/auth/logout`, { method: "POST" }); } catch (e) { /* ignore */ }
    clearSession();
  });
  $("bookingsBody").addEventListener("click", (e) => {
    const btn = e.target.closest("button[data-action]");
    if (!btn) return;
    const id = Number(btn.dataset.id);
    if (btn.dataset.action === "edit") editBooking(id); else deleteBooking(id);
  });
  $("showsBody").addEventListener("click", (e) => {
    const btn = e.target.closest("button[data-show-id]");
    if (btn) deleteShow(Number(btn.dataset.showId));
  });
  init();
});
