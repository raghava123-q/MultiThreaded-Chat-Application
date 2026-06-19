let socket = null;
let currentUsername = "";
let userListInterval = null;

// View Switching Helper
function switchView(viewId) {
    document.querySelectorAll('.view-block').forEach(block => {
        block.classList.add('hidden');
    });
    document.getElementById(viewId).classList.remove('hidden');
}

// Custom Alert System
function showToast(message, duration = 4000) {
    const toast = document.getElementById('notification-toast');
    toast.innerText = message;
    toast.classList.remove('hidden');
    setTimeout(() => {
        toast.classList.add('hidden');
    }, duration);
}

// ----------------------------------------------------
// REST API Authentication Actions
// ----------------------------------------------------

// Sign Up
document.getElementById('btn-signup').addEventListener('click', async () => {
    const u = document.getElementById('signup-username').value.trim();
    const p = document.getElementById('signup-password').value;

    if (!u || !p) {
        showToast("Please enter a username and password.");
        return;
    }

    try {
        const response = await fetch('/api/auth/signup', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username: u, password: p })
        });
        const text = await response.text();

        if (response.ok) {
            showToast(text);
            switchView('login-view');
        } else {
            showToast(text);
        }
    } catch (e) {
        showToast("Error connecting to server. Please try again.");
    }
});

// Login
document.getElementById('btn-login').addEventListener('click', async () => {
    const u = document.getElementById('login-username').value.trim();
    const p = document.getElementById('login-password').value;

    if (!u || !p) {
        showToast("Please enter a username and password.");
        return;
    }

    try {
        const response = await fetch('/api/auth/login', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username: u, password: p })
        });
        const text = await response.text();

        if (response.ok) {
            currentUsername = u;
            connectWebSocket(u);
        } else {
            showToast(text);
        }
    } catch (e) {
        showToast("Authentication failed. Make sure the server is online.");
    }
});

// Forgot Password (Send OTP)
document.getElementById('btn-forgot').addEventListener('click', async () => {
    const u = document.getElementById('forgot-username').value.trim();

    if (!u) {
        showToast("Please enter your username.");
        return;
    }

    try {
        const response = await fetch('/api/auth/forgot-password', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username: u })
        });
        const text = await response.text();

        if (response.ok) {
            showToast(text, 6000);
            document.getElementById('reset-username').value = u;
            switchView('reset-view');
        } else {
            showToast(text);
        }
    } catch (e) {
        showToast("Error processing request.");
    }
});

// Reset Password
document.getElementById('btn-reset').addEventListener('click', async () => {
    const u = document.getElementById('reset-username').value.trim();
    const o = document.getElementById('reset-otp').value.trim();
    const p = document.getElementById('reset-password').value;

    if (!o || !p) {
        showToast("Please enter the 6-digit OTP and new password.");
        return;
    }

    try {
        const response = await fetch('/api/auth/reset-password', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username: u, otp: o, newPassword: p })
        });
        const text = await response.text();

        if (response.ok) {
            showToast(text);
            switchView('login-view');
        } else {
            showToast(text);
        }
    } catch (e) {
        showToast("Error resetting password.");
    }
});

// ----------------------------------------------------
// Real-Time WebSockets Engine
// ----------------------------------------------------

function connectWebSocket(username) {
    const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
    const wsUrl = `${protocol}//${window.location.host}/chat`;
    
    socket = new WebSocket(wsUrl);

    socket.onopen = () => {
        // Register connection inside chat handler
        socket.send(`REGISTER ${username}`);
    };

    socket.onmessage = (event) => {
        const message = event.data;

        if (message.startsWith("REGISTRATION_SUCCESS:")) {
            // Registration Accepted
            document.getElementById('auth-card').classList.add('hidden');
            document.getElementById('chat-container').classList.remove('hidden');
            document.getElementById('current-user-tag').innerText = username;
            
            showToast(`Connected as ${username}!`);
            
            // Poll for users every 4 seconds
            userListInterval = setInterval(() => {
                if (socket.readyState === WebSocket.OPEN) {
                    socket.send("/users");
                }
            }, 4000);
            
            // Initial poll
            socket.send("/users");
        } else if (message.startsWith("REGISTRATION_FAILED:")) {
            showToast(message.substring(20));
            socket.close();
        } else if (message.startsWith("Connected Users:\n")) {
            updateOnlineUsers(message);
        } else {
            appendMessage(message);
        }
    };

    socket.onclose = () => {
        clearInterval(userListInterval);
        document.getElementById('chat-container').classList.add('hidden');
        document.getElementById('auth-card').classList.remove('hidden');
        switchView('login-view');
        showToast("Disconnected from chat room.");
    };

    socket.onerror = (error) => {
        console.error("WebSocket error:", error);
    };
}

// ----------------------------------------------------
// Message Rendering & UI Updates
// ----------------------------------------------------

function appendMessage(text) {
    const display = document.getElementById('chat-display');
    const bubble = document.createElement('div');
    
    // Choose bubble type based on prefix content
    if (text.includes("[SERVER]") || text.includes("[SYSTEM]")) {
        bubble.className = "msg-bubble msg-system";
    } else if (text.includes("[Private")) {
        bubble.className = "msg-bubble msg-private";
    } else {
        bubble.className = "msg-bubble msg-broadcast";
    }

    bubble.innerText = text;
    display.appendChild(bubble);
    
    // Auto-scroll to bottom
    display.scrollTop = display.scrollHeight;
}

function updateOnlineUsers(usersData) {
    const listContainer = document.getElementById('online-users-list');
    listContainer.innerHTML = "";
    
    const lines = usersData.split('\n');
    for (let i = 1; i < lines.length; i++) {
        const usernameRaw = lines[i].substring(lines[i].indexOf(".") + 1).trim();
        const div = document.createElement('div');
        div.className = "user-item";
        
        if (usernameRaw.includes("(You)")) {
            div.classList.add('self');
            div.innerText = usernameRaw;
        } else {
            div.innerText = usernameRaw;
            div.addEventListener('click', () => {
                // Click username to auto-populate private message command
                const input = document.getElementById('chat-input-message');
                input.value = `/msg ${usernameRaw} `;
                input.focus();
            });
        }
        
        listContainer.appendChild(div);
    }
}

// Send Message
function sendMessage() {
    const input = document.getElementById('chat-input-message');
    const text = input.value.trim();
    if (text && socket && socket.readyState === WebSocket.OPEN) {
        socket.send(text);
        input.value = "";
    }
}

document.getElementById('btn-send-msg').addEventListener('click', sendMessage);
document.getElementById('chat-input-message').addEventListener('keydown', (e) => {
    if (e.key === 'Enter') {
        sendMessage();
    }
});

// Logout Action
document.getElementById('btn-logout').addEventListener('click', () => {
    if (socket) {
        socket.close();
    }
});
