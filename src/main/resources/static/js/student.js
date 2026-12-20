// ---------- bantay: student lang ----------
const user = JSON.parse(localStorage.getItem("user") || "null");
if (!user || user.role !== "student") {
    location.replace("index.html");
}
const studentId = user ? user.id : null;

// ---------- helpers ----------
const $ = (id) => document.getElementById(id);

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

function renderWho(p) {
    $("who").innerHTML = `<strong>${esc(p.firstName)} ${esc(p.lastName)}</strong>${esc(p.studentNumber)}`;
}

async function loadWho() {
    try {
        renderWho(await api("/students/" + studentId));
    } catch (e) {
        // hindi kritikal, mawawala lang ang pangalan sa header
    }
}
loadWho();

// ---------- tabs ----------
document.querySelectorAll(".tabs button").forEach((b) => {
    b.onclick = () => {
        document.querySelectorAll(".tabs button").forEach((x) => x.classList.toggle("active", x === b));
        document.querySelectorAll(".panel").forEach((p) => (p.hidden = p.id !== b.dataset.tab));
        if (b.dataset.tab === "books") loadBooks();
        if (b.dataset.tab === "reservations") loadReservations();
        if (b.dataset.tab === "history") loadHistory();
        if (b.dataset.tab === "visits") loadVisits();           // BAGO
        if (b.dataset.tab === "profile") loadProfile();
    };
});

$("logoutBtn").onclick = () => {
    localStorage.removeItem("user");
    location.href = "index.html";
};

// ================= BOOKS =================
async function loadBooks() {
    const keyword = $("searchBox").value.trim();
    try {
        let books = keyword
            ? await api("/books/search?keyword=" + encodeURIComponent(keyword))
            : await api("/books");

        if ($("availableOnly").checked) {
            books = books.filter((b) => b.availableCopies > 0);
        }

        $("booksBody").innerHTML =
            books.map((b) => `
        <tr>
          <td>${esc(b.bookCode)}</td>
          <td>${esc(b.title)}</td>
          <td>${esc(b.author)}</td>
          <td>${esc(b.year)}</td>
          <td>${esc(b.availableCopies)}</td>
          <td class="actions">
            <button class="ok" onclick="reserve(${b.id})"
              ${b.availableCopies <= 0 ? "disabled" : ""}>Reserve</button>
            ${b.fileName ? `
              <a class="btn" href="/books/view/${b.id}" target="_blank">View</a>
              <a class="btn" href="/books/download/${b.id}">Download</a>` : ""}
          </td>
        </tr>`).join("") ||
            `<tr><td colspan="6" class="empty">No books found</td></tr>`;
    } catch (e) {
        toast(e.message, false);
    }
}

async function reserve(bookId) {
    try {
        const r = await api("/reservations", { method: "POST", body: { studentId, bookId } });
        toast("Reserved! Code: " + r.reservationCode);
        loadBooks();
    } catch (e) {
        toast(e.message, false);
    }
}

$("searchBtn").onclick = loadBooks;
$("showAllBtn").onclick = () => { $("searchBox").value = ""; $("availableOnly").checked = false; loadBooks(); };
$("availableOnly").onchange = loadBooks;
$("searchBox").onkeydown = (e) => { if (e.key === "Enter") loadBooks(); };

// ================= MY RESERVATIONS =================
async function loadReservations() {
    try {
        const list = await api("/reservations/student/" + studentId);

        $("reservationsBody").innerHTML =
            list.map((r) => `
        <tr>
          <td>${esc(r.reservationCode)}</td>
          <td>${esc(r.bookCode)} - ${esc(r.bookTitle)}</td>
          <td>${esc(fmtDateTime(r.reservedAt))}</td>
          <td><span class="badge ${esc(r.status)}">${esc(r.status)}</span></td>
          <td class="actions">
            ${r.status === "PENDING"
                ? `<button class="danger" onclick="cancelReservation(${r.id})">Cancel</button>` : ""}
          </td>
        </tr>`).join("") ||
            `<tr><td colspan="5" class="empty">You have no reservations yet</td></tr>`;
    } catch (e) {
        toast(e.message, false);
    }
}

async function cancelReservation(id) {
    if (!confirm("Cancel this reservation?")) return;
    try {
        await api("/reservations/" + id + "/cancel?studentId=" + studentId, { method: "PUT" });
        toast("Reservation cancelled");
        loadReservations();
    } catch (e) {
        toast(e.message, false);
    }
}

// ================= BORROWING HISTORY =================
async function loadHistory() {
    try {
        const list = await api("/borrow-records/student/" + studentId);
        const today = new Date().toLocaleDateString("en-CA");

        $("historyBody").innerHTML =
            list.map((b) => {
                const overdue = b.status === "BORROWED" && b.dueDate < today;
                return `
        <tr>
          <td>${esc(b.reservationCode)}</td>
          <td>${esc(b.bookCode)} - ${esc(b.bookTitle)}</td>
          <td>${esc(b.borrowDate)}</td>
          <td>${esc(b.dueDate)}</td>
          <td>${esc(b.returnDate)}</td>
          <td>
            <span class="badge ${esc(b.status)}">${esc(b.status)}</span>
            ${overdue ? '<span class="badge OVERDUE">OVERDUE</span>' : ""}
          </td>
        </tr>`;
            }).join("") ||
            `<tr><td colspan="6" class="empty">No borrowing history yet</td></tr>`;
    } catch (e) {
        toast(e.message, false);
    }
}

// ================= MY VISITS (BAGO) =================
function fmtDuration(inStr, outStr) {
    if (!inStr || !outStr) return "";
    const mins = Math.round((new Date(outStr) - new Date(inStr)) / 60000);
    const h = Math.floor(mins / 60), m = mins % 60;
    return h ? h + "h " + m + "m" : m + "m";
}

async function loadVisits() {
    try {
        const list = await api("/attendance/student/" + studentId);
        $("visitsBody").innerHTML =
            list.map((a) => `
        <tr>
          <td>${esc(String(a.timeIn).slice(0, 10))}</td>
          <td>${esc(String(a.timeIn).slice(11, 16))}</td>
          <td>${esc(a.timeOut ? String(a.timeOut).slice(11, 16) : "")}</td>
          <td>${esc(fmtDuration(a.timeIn, a.timeOut))}</td>
          <td><span class="badge ${esc(a.status.replace(/ /g, "_"))}">${esc(a.status)}</span></td>
        </tr>`).join("") ||
            `<tr><td colspan="5" class="empty">No visits yet</td></tr>`;
    } catch (e) {
        toast(e.message, false);
    }
}

// ================= PROFILE =================
async function loadProfile() {
    try {
        const p = await api("/students/" + studentId);
        $("pStudentNumber").value = p.studentNumber || "";
        $("pFirstName").value = p.firstName;
        $("pLastName").value = p.lastName;
        $("pEmail").value = p.email;
    } catch (e) {
        toast(e.message, false);
    }
}

$("profileForm").onsubmit = async (e) => {
    e.preventDefault();
    try {
        const p = await api("/students/" + studentId, {
            method: "PUT",
            body: {
                firstName: $("pFirstName").value.trim(),
                lastName: $("pLastName").value.trim(),
                email: $("pEmail").value.trim(),
            },
        });

        // i-update din ang naka-save na user para pareho sa database
        const saved = getUser();
        if (saved) {
            saved.firstName = p.firstName;
            saved.lastName = p.lastName;
            saved.email = p.email;
            localStorage.setItem("user", JSON.stringify(saved));
        }
        toast("Profile updated");
        renderWho(p);   // i-update agad ang pangalan sa header
    } catch (err) {
        toast(err.message, false);
    }
};

$("passwordForm").onsubmit = async (e) => {
    e.preventDefault();
    const newPassword = $("newPassword").value;

    if (newPassword !== $("confirmNewPassword").value) {
        toast("New passwords do not match", false);
        return;
    }

    try {
        await api("/students/" + studentId + "/password", {
            method: "PUT",
            body: { oldPassword: $("oldPassword").value, newPassword },
        });
        $("passwordForm").reset();
        toast("Password changed");
    } catch (err) {
        toast(err.message, false);
    }
};
// kusang nagre-refresh ang tab na bukas (para makita agad ang approval pagkatapos ng tap)
setInterval(() => {
    if (!$("reservations").hidden) loadReservations();
    if (!$("history").hidden) loadHistory();
    if (!$("visits").hidden) loadVisits();
}, 5000);
// ---------- simula ----------
loadBooks();