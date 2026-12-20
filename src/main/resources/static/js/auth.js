// Pagbisita sa login page = naka-logout na
localStorage.removeItem("user");

let role = "student";
let mode = "login";

const $ = (id) => document.getElementById(id);

function setActive(containerId, attr, value) {
    document.querySelectorAll("#" + containerId + " button").forEach((b) =>
        b.classList.toggle("active", b.dataset[attr] === value));
}

function showMessage(text, ok) {
    $("message").textContent = text;
    $("message").className = ok ? "message ok" : "message";
}

function refresh() {
    const isAdmin = role === "admin";

    // admin: login lang, walang signup
    document.querySelector('#modeTabs [data-mode="signup"]').hidden = isAdmin;
    if (isAdmin && mode === "signup") {
        mode = "login";
        setActive("modeTabs", "mode", "login");
    }

    const signup = mode === "signup";
    $("signupFields").hidden = !signup;
    $("studentNumber").hidden = !(signup && role === "student");
    $("confirmPassword").hidden = !signup;
    $("submitBtn").textContent = signup ? "Sign up" : "Login";
    showMessage("", false);
}

document.querySelectorAll("#roleTabs button").forEach((b) => {
    b.onclick = () => {
        role = b.dataset.role;
        setActive("roleTabs", "role", role);
        refresh();
    };
});

document.querySelectorAll("#modeTabs button").forEach((b) => {
    b.onclick = () => {
        mode = b.dataset.mode;
        setActive("modeTabs", "mode", mode);
        refresh();
    };
});

$("authForm").onsubmit = async (e) => {
    e.preventDefault();

    const base = role === "student" ? "/students" : "/admins";
    const email = $("email").value.trim();
    const password = $("password").value;

    try {
        if (mode === "signup") {
            if (password !== $("confirmPassword").value) {
                showMessage("Passwords do not match", false);
                return;
            }

            const body = {
                firstName: $("firstName").value.trim(),
                lastName: $("lastName").value.trim(),
                email,
                password
            };
            if (role === "student") {
                body.studentNumber = $("studentNumber").value.trim();
            }

            await api(base + "/signup", { method: "POST", body });

            // balik sa login
            mode = "login";
            setActive("modeTabs", "mode", "login");
            refresh();
            $("password").value = "";
            $("confirmPassword").value = "";
            showMessage("Account created! You can login now.", true);
            return;
        }

        // ---------- login ----------
        const res = await api(base + "/login", { method: "POST", body: { email, password } });

        localStorage.setItem("user", JSON.stringify({
            id: res.id,
            firstName: res.firstName,
            lastName: res.lastName,
            email: res.email,
            role,                      // "student" o "admin", galing sa tab na pinili
            token: res.token || null   // meron lang kapag tapos na ang JWT sa backend
        }));

        location.href = role === "student" ? "student.html" : "admin.html";
    } catch (err) {
        showMessage(err.message, false);
    }
};