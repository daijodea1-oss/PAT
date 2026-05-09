const BASE_URL = "http://localhost:8080";

// ================= TOKEN =================
function getToken() {
    return localStorage.getItem("token");
}

// ================= AUTH CHECK =================
function checkAuth() {
    if (!getToken()) {
        alert("Please login first");
        window.location.href = "login.html";
    }
}

// ================= REGISTER =================
function register() {

    const name = document.getElementById("name").value.trim();
    const email = document.getElementById("email").value.trim();
    const password = document.getElementById("password").value.trim();

    if (!name || !email || !password) {
        alert("All fields required");
        return;
    }

    fetch(BASE_URL + "/auth/register", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ name, email, password })
    })
    .then(res => res.json())
    .then(data => {
        alert(data.message || "Registered");

        // Save email for OTP
        localStorage.setItem("email", email);

        // 👉 If OTP system exists
        window.location.href = "verify.html";

        // 👉 If NO OTP → use this instead
        // window.location.href = "login.html";
    })
    .catch(() => alert("Register failed"));
}

// ================= VERIFY =================
function verify() {

    const email = localStorage.getItem("email"); // safer
    const otp = document.getElementById("otp").value.trim();

    if (!otp) {
        alert("Enter OTP");
        return;
    }

    fetch(BASE_URL + "/auth/verify", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ email, otp })
    })
    .then(res => res.json())
    .then(data => {
        alert(data.message || "Verified");
        window.location.href = "login.html";
    })
    .catch(() => alert("OTP failed"));
}

// ================= LOGIN =================
function login(roleSelected) {

    const email = document.getElementById("email").value.trim();
    const password = document.getElementById("password").value.trim();

    if (!email || !password) {
        alert("Enter email & password");
        return;
    }

    fetch(BASE_URL + "/auth/login", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ email, password })
    })
    .then(res => res.json())
    .then(data => {

        if (!data.token) {
            alert(data.message || "Login failed");
            return;
        }

        localStorage.setItem("token", data.token);
        localStorage.setItem("role", data.role);

        const role = (data.role || "").toUpperCase();

        if (role !== roleSelected) {
            alert("Wrong role selected");
            return;
        }

        window.location.href = (role === "HR") ? "hr.html" : "dashboard.html";
    })
    .catch(() => alert("Login error"));
}

// ================= LOGOUT =================
function logout() {
    localStorage.clear();
    window.location.href = "login.html";
}

// ================= CREATE PROFILE =================
function createProfile() {

    checkAuth();

    const data = {
        fullName: document.getElementById("fullName").value,
        college: document.getElementById("college").value,
        branch: document.getElementById("branch").value,
        cgpa: document.getElementById("cgpa").value,
        skills: document.getElementById("skills").value
    };

    fetch(BASE_URL + "/profile/create", {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            "Authorization": "Bearer " + getToken()
        },
        body: JSON.stringify(data)
    })
    .then(res => res.json())
    .then(() => {
        alert("Profile Created");
        loadMyProfile();
    })
    .catch(() => alert("Profile failed"));
}

// ================= VIEW PROFILE =================
function loadMyProfile() {

    checkAuth();

    fetch(BASE_URL + "/profile/me", {
        headers: {
            "Authorization": "Bearer " + getToken()
        }
    })
    .then(res => res.json())
    .then(p => {

        document.getElementById("profileData").innerHTML = `
            <div class="card">
                <div class="hero">
                    <img src="https://i.pravatar.cc/100">
                    <div>
                        <h2>${p.fullName}</h2>
                        <p>${p.college}</p>
                    </div>
                </div>

                <p><b>Branch:</b> ${p.branch}</p>
                <p><b>CGPA:</b> ${p.cgpa}</p>
                <p><b>Skills:</b> ${p.skills}</p>
            </div>
        `;
    })
    .catch(() => {
        document.getElementById("profileData").innerHTML =
            "<div class='empty'>Profile not found</div>";
    });
}

// ================= UPLOAD =================
function uploadResume() {

    checkAuth();

    const file = document.getElementById("file").files[0];

    if (!file) {
        alert("Select file");
        return;
    }

    const formData = new FormData();
    formData.append("file", file);

    fetch(BASE_URL + "/profile/upload", {
        method: "POST",
        headers: {
            "Authorization": "Bearer " + getToken()
        },
        body: formData
    })
    .then(() => alert("Uploaded"))
    .catch(() => alert("Upload failed"));
}