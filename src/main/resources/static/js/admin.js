// ---------- bantay: admin lang ----------
const user = JSON.parse(localStorage.getItem("user") || "null");
if (!user || user.role !== "admin") {
    location.replace("index.html");
}

// ---------- helpers ----------
const $ = (id) => document.getElementById(id);

// iwas XSS: i-escape ang text galing sa database bago ilagay sa HTML
const esc = (s) => String(s ?? "").replace(/[&<>"']/g, (c) =>
    ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));

let toastTimer;
function toast(text, ok = true) {
    const t = $("toast");
    t.textContent = text;
    t.className = "toast show" + (ok ? "" : " error");
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => (t.className = "toast"), 3000);
}

const fmtDateTime = (s) => (s ? String(s).replace("T", " ").slice(0, 16) : "");

// ---------- tabs ----------
document.querySelectorAll(".tabs button").forEach((b) => {
    b.onclick = () => {
        document.querySelectorAll(".tabs button").forEach((x) => x.classList.toggle("active", x === b));
        document.querySelectorAll(".panel").forEach((p) => (p.hidden = p.id !== b.dataset.tab));
        if (b.dataset.tab === "books") loadBooks();
        if (b.dataset.tab === "reservations") loadReservations();
        if (b.dataset.tab === "borrows") loadBorrows();
        if (b.dataset.tab === "attendance") loadAttendance();   // BAGO
        if (b.dataset.tab === "students") loadStudents();       // BAGO
    };
});

$("logoutBtn").onclick = () => {
    localStorage.removeItem("user");
    location.href = "index.html";
};

// ================= SUMMARY =================
async function loadStats() {
    try {
        const [allBooks, pending, borrows] = await Promise.all([
            api("/books"),
            api("/reservations?status=PENDING"),
            api("/borrow-records"),
        ]);

        const today = new Date().toLocaleDateString("en-CA");
        const active = borrows.filter((b) => b.status === "BORROWED");

        $("statBooks").textContent = allBooks.length;
        $("statPending").textContent = pending.length;
        $("statBorrowed").textContent = active.length;
        $("statOverdue").textContent = active.filter((b) => b.dueDate < today).length;
    } catch (e) {
        console.error("loadStats failed:", e);
    }
}

// ================= MANAGE BOOKS =================
let books = [];

async function loadBooks(keyword = "") {
    try {
        books = keyword
            ? await api("/books/search?keyword=" + encodeURIComponent(keyword))
            : await api("/books");

        $("booksBody").innerHTML =
            books.map((b) => `
        <tr>
          <td>${esc(b.bookCode)}</td>
          <td>${esc(b.title)}</td>
          <td>${esc(b.author)}</td>
          <td>${esc(b.year)}</td>
          <td>${esc(b.availableCopies)}</td>
          <td>${esc(b.fileName)}</td>
          <td class="actions">
            <button onclick="editBook(${b.id})">Edit</button>
            <button class="danger" onclick="deleteBook(${b.id})">Delete</button>
          </td>
        </tr>`).join("") ||
            `<tr><td colspan="7" class="empty">No books found</td></tr>`;
    } catch (e) {
        toast(e.message, false);
    }
}

function resetBookForm() {
    $("bookForm").reset();
    $("bookId").value = "";
    $("fileName").value = "";
    $("saveBtn").textContent = "Add Book";
    $("cancelBtn").hidden = true;
}

function editBook(id) {
    const b = books.find((x) => x.id === id);
    if (!b) return;
    $("bookId").value = b.id;
    $("title").value = b.title;
    $("author").value = b.author;
    $("year").value = b.year;
    $("copies").value = b.availableCopies;
    $("fileName").value = b.fileName || "";
    $("saveBtn").textContent = "Update Book";
    $("cancelBtn").hidden = false;
    window.scrollTo({ top: 0, behavior: "smooth" });
}

async function deleteBook(id) {
    if (!confirm("Delete this book?")) return;
    try {
        await api("/books/" + id, { method: "DELETE" });
        toast("Book deleted");
        loadBooks();
        loadStats();
    } catch (e) {
        toast(e.message, false);
    }
}

$("bookForm").onsubmit = async (e) => {
    e.preventDefault();
    const id = $("bookId").value;

    try {
        const fileName = await uploadPdfIfAny();      // 1. i-upload muna ang PDF (kung meron)

        const body = {
            title: $("title").value.trim(),
            author: $("author").value.trim(),
            year: Number($("year").value),
            availableCopies: Number($("copies").value),
            fileName: fileName || null,               // 2. gamitin ang ibinalik na pangalan
        };

        if (id) {
            await api("/books/" + id, { method: "PUT", body });
            toast("Book updated");
        } else {
            const saved = await api("/books", { method: "POST", body });
            toast("Added " + saved.bookCode);
        }
        resetBookForm();
        loadBooks();
        loadStats();
    } catch (err) {
        toast(err.message, false);
    }
};

$("cancelBtn").onclick = resetBookForm;
$("searchBtn").onclick = () => loadBooks($("searchBox").value.trim());
$("showAllBtn").onclick = () => { $("searchBox").value = ""; loadBooks(); };
$("searchBox").onkeydown = (e) => { if (e.key === "Enter") $("searchBtn").click(); };

// ================= RESERVATION REQUESTS =================
async function loadReservations() {
    const status = $("statusFilter").value;
    try {
        const list = await api("/reservations" + (status ? "?status=" + status : ""));

        $("reservationsBody").innerHTML =
            list.map((r) => `
        <tr>
          <td>${esc(r.reservationCode)}</td>
          <td>${esc(r.studentName)}</td>
          <td>${esc(r.bookCode)} - ${esc(r.bookTitle)}</td>
          <td>${esc(fmtDateTime(r.reservedAt))}</td>
          <td><span class="badge ${esc(r.status)}">${esc(r.status)}</span></td>
          <td class="actions">
            ${r.status === "PENDING" ? `
              <button class="ok" onclick="decide(${r.id}, 'approve')">Approve</button>
              <button class="danger" onclick="decide(${r.id}, 'reject')">Reject</button>` : ""}
          </td>
        </tr>`).join("") ||
            `<tr><td colspan="6" class="empty">No reservations</td></tr>`;
    } catch (e) {
        toast(e.message, false);
    }
}

async function decide(id, action) {
    try {
        await api("/reservations/" + id + "/" + action, { method: "PUT" });
        toast(action === "approve" ? "Approved" : "Rejected");
        loadReservations();
        loadStats();
    } catch (e) {
        toast(e.message, false);
    }
}

$("statusFilter").onchange = loadReservations;

// ================= BORROW RECORDS =================
async function loadBorrows() {
    try {
        const list = await api("/borrow-records");
        const today = new Date().toLocaleDateString("en-CA"); // YYYY-MM-DD, oras sa PC mo

        $("borrowsBody").innerHTML =
            list.map((b) => {
                const overdue = b.status === "BORROWED" && b.dueDate < today;
                return `
        <tr>
          <td>${esc(b.reservationCode)}</td>
          <td>${esc(b.studentName)}</td>
          <td>${esc(b.bookCode)} - ${esc(b.bookTitle)}</td>
          <td>${esc(b.borrowDate)}</td>
          <td>${esc(b.dueDate)}</td>
          <td>${esc(b.returnDate)}</td>
          <td>
            <span class="badge ${esc(b.status)}">${esc(b.status)}</span>
            ${overdue ? '<span class="badge OVERDUE">OVERDUE</span>' : ""}
          </td>
          <td>${b.status === "BORROWED"
                    ? `<button onclick="returnBook(${b.id})">Mark returned</button>` : ""}</td>
        </tr>`;
            }).join("") ||
            `<tr><td colspan="8" class="empty">No borrow records</td></tr>`;
    } catch (e) {
        toast(e.message, false);
    }
}

async function returnBook(id) {
    try {
        await api("/borrow-records/" + id + "/return", { method: "PUT" });
        toast("Book returned");
        loadBorrows();
        loadStats();
    } catch (e) {
        toast(e.message, false);
    }
}

// ================= ATTENDANCE (BAGO) =================
function fmtDuration(inStr, outStr) {
    if (!inStr || !outStr) return "";
    const mins = Math.round((new Date(outStr) - new Date(inStr)) / 60000);
    const h = Math.floor(mins / 60), m = mins % 60;
    return h ? h + "h " + m + "m" : m + "m";
}

async function loadAttendance() {
    try {
        const inside = await api("/attendance/inside");
        $("insideCount").textContent = "Inside now: " + inside.length;

        const date = $("attDate").value;
        const list = $("attInsideOnly").checked
            ? inside
            : await api("/attendance" + (date ? "?date=" + date : ""));

        $("attendanceBody").innerHTML =
            list.map((a) => `
        <tr>
          <td>${esc(a.studentName)}</td>
          <td>${esc(a.studentNumber)}</td>
          <td>${esc(fmtDateTime(a.timeIn))}</td>
          <td>${esc(fmtDateTime(a.timeOut))}</td>
          <td>${esc(fmtDuration(a.timeIn, a.timeOut))}</td>
          <td><span class="badge ${esc(a.status.replace(/ /g, "_"))}">${esc(a.status)}</span></td>
        </tr>`).join("") ||
            `<tr><td colspan="6" class="empty">No attendance records</td></tr>`;
    } catch (e) {
        toast(e.message, false);
    }
}

$("attDate").onchange = loadAttendance;
$("attInsideOnly").onchange = loadAttendance;
$("attTodayBtn").onclick = () => {
    $("attDate").value = new Date().toLocaleDateString("en-CA");
    $("attInsideOnly").checked = false;
    loadAttendance();
};
$("attAllBtn").onclick = () => {
    $("attDate").value = "";
    $("attInsideOnly").checked = false;
    loadAttendance();
};

// kusang nagre-refresh habang bukas ang Attendance tab (para makita agad ang scan sa demo)
setInterval(() => {
    if (!$("attendance").hidden) loadAttendance();
    if (!$("reservations").hidden) { loadReservations(); loadStats(); }
    if (!$("borrows").hidden) loadBorrows();
}, 5000);
// ================= STUDENTS & CARDS (BAGO) =================
let studentsCache = [];

async function loadStudents() {
    try {
        studentsCache = await api("/students/rfid-list");
        renderStudents();
    } catch (e) {
        toast(e.message, false);
    }
}

function renderStudents() {
    const q = $("studentSearch").value.trim().toLowerCase();
    const list = studentsCache.filter((s) =>
        (s.firstName + " " + s.lastName + " " + (s.studentNumber || "")).toLowerCase().includes(q));

    $("studentsBody").innerHTML =
        list.map((s) => `
        <tr>
          <td>${esc(s.studentNumber)}</td>
          <td>${esc(s.firstName)} ${esc(s.lastName)}</td>
          <td>${s.rfidUid ? esc(s.rfidUid) : '<span style="color:var(--muted)">No card</span>'}</td>
          <td class="actions">
            <button onclick="assignCard(${s.id})">${s.rfidUid ? "Change card" : "Assign card"}</button>
          </td>
        </tr>`).join("") ||
        `<tr><td colspan="4" class="empty">No students found</td></tr>`;
}

async function assignCard(id) {
    const uid = prompt("Enter the RFID UID (example: A1B2C3D4):");
    if (uid === null) return;
    try {
        await api("/students/" + id + "/rfid", { method: "PUT", body: { rfidUid: uid.trim() } });
        toast("Card assigned");
        loadStudents();
    } catch (e) {
        toast(e.message, false);
    }
}

$("studentSearch").oninput = renderStudents;

// ================= UPLOAD =================
// Kung may napiling PDF, i-upload at ibalik ang fileName. Kung wala, ibalik ang dati.
async function uploadPdfIfAny() {
    const file = $("pdfFile").files[0];
    if (!file) return $("fileName").value;           // walang bago

    const fd = new FormData();
    fd.append("file", file);

    // hindi gagamitin ang api() dito, JSON ang Content-Type niyon
    const res = await fetch("/books/upload", { method: "POST", body: fd });
    const data = await res.json().catch(() => ({}));
    if (!res.ok) throw new Error(data.message || "Upload failed (" + res.status + ")");
    return data.fileName;
}

// ---------- simula ----------
$("attDate").value = new Date().toLocaleDateString("en-CA");   // BAGO: default ay ngayong araw
loadBooks();
loadStats();