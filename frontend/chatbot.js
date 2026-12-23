const chatbotBox = document.getElementById("chatbot-box");
const toggleBtn = document.getElementById("chatbot-toggle");
const closeBtn = document.getElementById("close-chat");
const messages = document.getElementById("chat-messages");
const suggestionsDiv = document.getElementById("suggestions");
const fullscreenBtn = document.getElementById("fullscreen-btn");

// ---------------- SAVED CHAT (kept while the tab is open) ----------------
// sessionStorage survives page changes inside the same tab, so the chat
// is still there when you go Destinations -> Must Visit -> Munnar.
// It is cleared when the tab/browser is closed.
const STORAGE_KEY = "keralaChatState";

const API_BASE = "http://localhost:8080";

const state = loadState();

// One id per browser tab. The backend uses it as the key of the chat memory, so follow-up questions
// like "how do I reach there?" are understood. It is kept in sessionStorage with the messages.
if (!state.conversationId) {
    state.conversationId = (window.crypto && crypto.randomUUID)
        ? crypto.randomUUID()
        : "c" + Date.now() + Math.random().toString(36).slice(2, 10);
}

function loadState() {
    try {
        const saved = JSON.parse(sessionStorage.getItem(STORAGE_KEY));
        if (saved && Array.isArray(saved.msgs)) return saved;
    } catch (e) { /* storage blocked or corrupt: start fresh */ }
    return { msgs: [], suggestions: [], open: false, full: false, welcomed: false, conversationId: null };
}

function saveState() {
    try {
        sessionStorage.setItem(STORAGE_KEY, JSON.stringify(state));
    } catch (e) { /* ignore: chat still works, just not remembered */ }
}

function setOpen(open) {
    if (open) hint.classList.remove("on");   // hint is created below, before any click can happen
    chatbotBox.classList.toggle("show", open);
    state.open = open;
    saveState();
}

function setFullscreen(full) {
    chatbotBox.classList.toggle("fullscreen", full);
    fullscreenBtn.textContent = full ? "🗗" : "⛶";   // minimize / fullscreen icon
    state.full = full;
    saveState();
}

// ---------------- FULLSCREEN TOGGLE ----------------
fullscreenBtn.onclick = () => setFullscreen(!chatbotBox.classList.contains("fullscreen"));

// ---------------- OPEN / CLOSE ----------------
toggleBtn.onclick = () => setOpen(true);
closeBtn.onclick = () => setOpen(false);

// ---------------- LAUNCHER: DROP-IN + HINT BUBBLE ----------------
// The button falls from the top only on the first page of a visit;
// on later pages it is simply already sitting in the corner.
const hint = document.createElement("div");
hint.className = "cb-hint";
hint.textContent = "Plan your trip with me 👋";
document.body.appendChild(hint);

if (!state.welcomed) {
    toggleBtn.classList.add("drop");
    setTimeout(() => { if (!state.open) hint.classList.add("on"); }, 1700);
    setTimeout(() => hint.classList.remove("on"), 7500);
}

// ---------------- MARKDOWN (what the AI writes: **bold**, lists, paragraphs) ----------------
function escapeHtml(s) {
    return s.replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;");
}

function inlineMarkdown(s) {
    return escapeHtml(s)
        .replace(/\*\*(.+?)\*\*/g, "<strong>$1</strong>")
        .replace(/(^|[^*])\*(?!\s)([^*]+?)\*(?!\*)/g, "$1<em>$2</em>")
        .replace(/`([^`]+)`/g, "<code>$1</code>");
}

// Always escapes the text first, so nothing the model (or a visitor) writes can inject HTML.
function renderMarkdown(text) {
    const out = [];
    let list = null;
    const closeList = () => { if (list) { out.push("</" + list + ">"); list = null; } };

    for (const raw of text.split("\n")) {
        const line = raw.trimEnd();
        let m;
        if ((m = line.match(/^\s*[-*\u2022]\s+(.*)$/))) {
            if (list !== "ul") { closeList(); out.push("<ul>"); list = "ul"; }
            out.push("<li>" + inlineMarkdown(m[1]) + "</li>");
        } else if ((m = line.match(/^\s*\d+[.)]\s+(.*)$/))) {
            if (list !== "ol") { closeList(); out.push("<ol>"); list = "ol"; }
            out.push("<li>" + inlineMarkdown(m[1]) + "</li>");
        } else if (!line.trim()) {
            closeList();
        } else if ((m = line.match(/^#{1,6}\s+(.*)$/))) {
            closeList();
            out.push("<p><strong>" + inlineMarkdown(m[1]) + "</strong></p>");
        } else {
            closeList();
            out.push("<p>" + inlineMarkdown(line) + "</p>");
        }
    }
    closeList();
    return out.join("");
}

function setBotText(element, text) {
    element.innerHTML = renderMarkdown(text);
}

// ---------------- START UP ----------------
function restoreChat() {
    // put every saved message back, without the typing effect
    state.msgs.forEach(m => {
        const div = document.createElement("div");
        div.className = m.role === "bot" ? "bot md" : "user";
        if (m.role === "bot") { setBotText(div, m.text); } else { div.innerText = m.text; }
        messages.appendChild(div);
    });
    messages.scrollTop = messages.scrollHeight;

    if (state.suggestions.length) renderSuggestions(state.suggestions);
    // no open/resize animation when restoring on a new page
    chatbotBox.classList.add("restoring");
    if (state.full) setFullscreen(true);
    if (state.open) chatbotBox.classList.add("show");
    requestAnimationFrame(() => requestAnimationFrame(() => chatbotBox.classList.remove("restoring")));
}

if (state.welcomed) {
    // returning to a new page: bring the chat back exactly as it was
    restoreChat();
} else {
    // very first page of this visit: open it once with the welcome message
    setTimeout(() => {
        state.welcomed = true;
        setOpen(true);
        addBotMessage("Hi 👋 I’m here to help you explore Kerala tourism!");
        showSuggestions(["Munnar", "Alleppey", "Wayanad"]);
    }, 2000);
}

// ---------------- USER MESSAGE ----------------
function addUserMessage(text) {
    const msg = document.createElement("div");
    msg.className = "user";
    msg.innerText = text;

    messages.appendChild(msg);
    messages.scrollTop = messages.scrollHeight;

    state.msgs.push({ role: "user", text: text });
    saveState();
}

// ---------------- BOT MESSAGE (CREATOR ONLY) ----------------
function createBotMessage() {
    const msg = document.createElement("div");
    msg.className = "bot md";

    messages.appendChild(msg);

    // force UI render BEFORE typing starts
    requestAnimationFrame(() => {
        messages.scrollTop = messages.scrollHeight;
    });

    return msg;
}

// ---------------- SIMPLE BOT MESSAGE ----------------
function addBotMessage(text) {
    const msg = document.createElement("div");
    msg.className = "bot md";
    setBotText(msg, text);

    messages.appendChild(msg);
    messages.scrollTop = messages.scrollHeight;

    state.msgs.push({ role: "bot", text: text });
    saveState();
}

// ---------------- TYPING INDICATOR ----------------
function showTyping() {
    const typing = document.createElement("div");
    typing.className = "bot";
    typing.id = "typing";
    typing.innerHTML = "typing...";
    typing.style.opacity = "0.6";

    messages.appendChild(typing);
    messages.scrollTop = messages.scrollHeight;
}

function removeTyping() {
    const typing = document.getElementById("typing");
    if (typing) typing.remove();
}

// ---------------- SUGGESTIONS ----------------
function renderSuggestions(list) {
    suggestionsDiv.innerHTML = "";

    list.forEach(item => {
        const btn = document.createElement("div");
        btn.className = "suggestion";
        btn.innerText = item;
        btn.onclick = () => sendMessage(item);
        suggestionsDiv.appendChild(btn);
    });

    // the suggestion bar changes the height of the message area, so keep the newest message in view
    messages.scrollTop = messages.scrollHeight;
}

function showSuggestions(list) {
    renderSuggestions(list);
    state.suggestions = list;
    saveState();
}

// ---------------- SUGGESTIONS AFTER AN ANSWER ----------------
const PLACES = ["Munnar", "Alleppey", "Wayanad", "Kochi", "Kovalam", "Thekkady", "Kumarakom",
                "Kollam", "Vagamon", "Kozhikode"];

function suggestionsFor(userText) {
    const t = userText.toLowerCase().replace("cochin", "kochi");
    const place = PLACES.find(p => t.includes(p.toLowerCase()));
    if (place) {
        return ["Best time for " + place, "How to reach " + place, "Places in " + place];
    }
    return ["Munnar", "Alleppey", "Wayanad"];
}

// ---------------- MAIN SEND FUNCTION ----------------
// The answer is streamed: the backend sends newline-delimited JSON ({"text":"..."} per line) and the
// bubble grows while the model is still writing, like ChatGPT.
async function sendMessage(text = null) {
    const input = document.getElementById("user-input");
    const userText = text || input.value;

    if (!userText.trim()) return;

    addUserMessage(userText);
    input.value = "";

    showTyping();

    try {
        const res = await fetch(API_BASE + "/chat/stream", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ message: userText, conversationId: state.conversationId })
        });
        if (!res.ok || !res.body) throw new Error("HTTP " + res.status);

        removeTyping();
        const bubble = createBotMessage();
        const entry = { role: "bot", text: "" };
        state.msgs.push(entry);

        const reader = res.body.getReader();
        const decoder = new TextDecoder();
        let buffer = "";

        const handleLine = (line) => {
            line = line.trim();
            if (!line) return;
            try { entry.text += JSON.parse(line).text || ""; } catch (e) { /* ignore a broken line */ }
        };

        while (true) {
            const { value, done } = await reader.read();
            if (done) break;
            buffer += decoder.decode(value, { stream: true });

            let newline;
            while ((newline = buffer.indexOf("\n")) >= 0) {
                handleLine(buffer.slice(0, newline));
                buffer = buffer.slice(newline + 1);
            }
            setBotText(bubble, entry.text);
            messages.scrollTop = messages.scrollHeight;
            saveState();
        }
        handleLine(buffer);

        if (!entry.text.trim()) {
            entry.text = "Sorry, I could not find an answer. Please try asking in a different way.";
        }
        setBotText(bubble, entry.text);
        messages.scrollTop = messages.scrollHeight;
        saveState();

        showSuggestions(suggestionsFor(userText));

    } catch (err) {
        console.error(err);
        removeTyping();
        addBotMessage("⚠️ Something went wrong. Try again.");
    }
}
