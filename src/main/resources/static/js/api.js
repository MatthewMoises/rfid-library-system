function getUser() {
    try {
        return JSON.parse(localStorage.getItem("user") || "null");
    } catch (e) {
        return null;
    }
}

async function api(path, options = {}) {
    const headers = { "Content-Type": "application/json" };

    const user = getUser();
    if (user && user.token) {
        headers["Authorization"] = "Bearer " + user.token;
    }

    const res = await fetch(path, {
        method: options.method || "GET",
        headers,
        body: options.body ? JSON.stringify(options.body) : undefined
    });

    let data = null;
    try { data = await res.json(); } catch (e) { /* walang body */ }

    // Expired o hindi valid ang token: balik sa login (hindi kasama ang mismong login/signup)
    const isAuthCall = path.endsWith("/login") || path.endsWith("/signup");
    if (res.status === 401 && user && user.token && !isAuthCall) {
        localStorage.removeItem("user");
        location.href = "index.html";
        throw new Error("Session expired. Please login again.");
    }

    if (!res.ok) {
        throw new Error((data && data.message) || "Something went wrong (" + res.status + ")");
    }
    return data;
}