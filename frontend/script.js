const API_BASE = "http://localhost:8090/api/parcels";

let parcelsCache = [];

async function apiRequest(url, method = "GET", body) {
    const options = {
        method,
        headers: {
            "Content-Type": "application/json"
        }
    };

    if (body !== undefined) {
        options.body = JSON.stringify(body);
    }

    const response = await fetch(url, options);

    const text = await response.text();
    let data = text;

    try {
        data = text ? JSON.parse(text) : null;
    } catch {}

    if (!response.ok) {
        const validationMsg = Array.isArray(data?.errors)
            ? data.errors.map(err => err.defaultMessage || err.message).join(", ")
            : null;
        throw new Error(validationMsg || data?.message || data?.error || `Error ${response.status}`);
    }

    return data;
}

function showToast(message, isError = false) {
    const toast = document.getElementById("toast");

    toast.textContent = message;
    toast.className = `toast show${isError ? " error" : ""}`;

    setTimeout(() => {
        toast.className = "toast";
    }, 3000);
}

function normalizeParcels(data) {
    if (Array.isArray(data)) return data;
    if (data && Array.isArray(data.content)) return data.content;
    if (data && Array.isArray(data.data)) return data.data;
    return data ? [data] : [];
}

function escapeHtml(value) {
    return String(value ?? "").replace(/[&<>"']/g, char => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#039;"
    }[char]));
}

function statusClass(status) {
    return String(status || "")
        .trim()
        .toLowerCase()
        .replace(/\s+/g, "-");
}

function parcelPayload(values) {
    return {
        parcelNumber: values.parcelNumber.trim(),
        senderName: values.senderName.trim(),
        receiverName: values.receiverName.trim(),
        parcelWeight: Number(values.parcelWeight),
        parcelType: values.parcelType,
        deliveryAddress: values.deliveryAddress.trim(),
        deliveryStatus: values.deliveryStatus,
        bookingDate: values.bookingDate
    };
}

function formObject(form) {
    return Object.fromEntries(new FormData(form).entries());
}

function setDefaultBookingDate() {
    const input = document.querySelector('#parcelForm input[name="bookingDate"]');
    if (input && !input.value) {
        input.value = new Date().toISOString().split("T")[0];
    }
}

// GET ALL PARCELS

async function loadParcels() {
    try {
        const data = await apiRequest(API_BASE);
        parcelsCache = normalizeParcels(data);
        renderParcels();
    } catch (error) {
        showToast(error.message, true);
    }
}

// DISPLAY PARCELS

function renderParcels() {
    const tbody = document.getElementById("parcelsTable");

    document.getElementById("totalParcels").textContent = parcelsCache.length;

    const totalWeight = parcelsCache.reduce(
        (sum, parcel) => sum + Number(parcel.parcelWeight || 0), 0
    );
    document.getElementById("totalWeight").textContent = `${totalWeight.toFixed(2)} kg`;

    document.getElementById("deliveredParcels").textContent =
        parcelsCache.filter(parcel =>
            String(parcel.deliveryStatus || "").trim().toUpperCase() === "DELIVERED"
        ).length;

    document.getElementById("tableCount").textContent =
        `${parcelsCache.length} parcel${parcelsCache.length === 1 ? "" : "s"} found`;

    if (parcelsCache.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="9"><div class="empty-state compact"><span>▤</span><p>No parcels found in the database.</p></div></td>
            </tr>
        `;
        return;
    }

    tbody.innerHTML = parcelsCache.map(parcel => {
        const status = String(parcel.deliveryStatus || "");
        const initials = String(parcel.parcelNumber || "CP")
            .slice(0, 2)
            .toUpperCase();

        return `
            <tr>
                <td>
                    <div class="holder-cell">
                        <span class="mini-avatar">${escapeHtml(initials)}</span>
                        <span>${escapeHtml(parcel.parcelNumber)}</span>
                    </div>
                </td>
                <td>${escapeHtml(parcel.senderName)}</td>
                <td>${escapeHtml(parcel.receiverName)}</td>
                <td>${Number(parcel.parcelWeight || 0).toFixed(2)} kg</td>
                <td>${escapeHtml(parcel.parcelType)}</td>
                <td>${escapeHtml(parcel.deliveryAddress)}</td>
                <td>
                    <span class="status ${escapeHtml(statusClass(status))}">
                        ${escapeHtml(status)}
                    </span>
                </td>
                <td>${escapeHtml(parcel.bookingDate)}</td>
                <td>${escapeHtml(parcel.parcelId)}</td>
            </tr>
        `;
    }).join("");
}

// BOOK PARCEL - POST /api/parcels

document.getElementById("parcelForm").addEventListener("submit", async function(event) {
    event.preventDefault();

    try {
        const values = formObject(this);

        await apiRequest(
            API_BASE,
            "POST",
            parcelPayload(values)
        );

        showToast("Parcel booked successfully!");
        this.reset();
        setDefaultBookingDate();
        loadParcels();
    } catch (error) {
        showToast(error.message, true);
    }
});

// UPDATE PARCEL BY ID - PUT /api/parcels/{id}

document.getElementById("updateForm").addEventListener("submit", async function(event) {
    event.preventDefault();

    try {
        const values = formObject(this);
        const id = values.parcelId;

        await apiRequest(
            `${API_BASE}/${id}`,
            "PUT",
            parcelPayload(values)
        );

        showToast("Parcel updated successfully!");
        this.reset();
        loadParcels();
    } catch (error) {
        showToast(error.message, true);
    }
});

// SEARCH PARCEL BY NUMBER

document.getElementById("numberSearch").addEventListener("submit", async function(event) {
    event.preventDefault();

    try {
        const values = formObject(this);
        const data = await apiRequest(
            `${API_BASE}/number/${encodeURIComponent(values.parcelNumber.trim())}`
        );

        const parcels = normalizeParcels(data);
        renderLookupResults(parcels, "No parcel matched that number");
    } catch (error) {
        showToast(error.message, true);
    }
});

// SEARCH PARCELS BY STATUS

document.getElementById("statusSearch").addEventListener("submit", async function(event) {
    event.preventDefault();

    try {
        const values = formObject(this);
        const data = await apiRequest(
            `${API_BASE}/status/${encodeURIComponent(values.deliveryStatus)}`
        );

        const parcels = normalizeParcels(data);
        renderLookupResults(parcels, "No parcels found with that status");
    } catch (error) {
        showToast(error.message, true);
    }
});

function renderLookupResults(parcels, emptyMessage) {
    const container = document.getElementById("lookupResults");
    if (parcels.length === 0) {
        container.innerHTML = `<div class="empty-state compact"><span>⌕</span><p>${escapeHtml(emptyMessage)}</p></div>`;
        return;
    }

    container.innerHTML = parcels.map(parcel => `
        <div class="result-card">
            <strong>${escapeHtml(parcel.parcelNumber)} (ID: ${escapeHtml(parcel.parcelId)})</strong>
            <p>${escapeHtml(parcel.senderName)} → ${escapeHtml(parcel.receiverName)}</p>
            <p>Type: ${escapeHtml(parcel.parcelType)} · Weight: ${Number(parcel.parcelWeight || 0).toFixed(2)} kg</p>
            <p>Status: ${escapeHtml(parcel.deliveryStatus)} · Booked: ${escapeHtml(parcel.bookingDate)}</p>
        </div>
    `).join("");
}

// GET PARCEL BY ID - GET /api/parcels/{id}

document.getElementById("idSearch").addEventListener("submit", async function(event) {
    event.preventDefault();

    try {
        const values = formObject(this);
        const data = await apiRequest(`${API_BASE}/${values.id}`);

        document.getElementById("singleResult").innerHTML = `
            <div class="result-card">
                <strong>${escapeHtml(data.parcelNumber)}</strong>
                <p>Parcel ID: ${escapeHtml(data.parcelId)}</p>
                <p>Sender: ${escapeHtml(data.senderName)}</p>
                <p>Receiver: ${escapeHtml(data.receiverName)}</p>
                <p>Type: ${escapeHtml(data.parcelType)} · Weight: ${Number(data.parcelWeight || 0).toFixed(2)} kg</p>
                <p>Address: ${escapeHtml(data.deliveryAddress)}</p>
                <p>Status: ${escapeHtml(data.deliveryStatus)} · Booked: ${escapeHtml(data.bookingDate)}</p>
            </div>
        `;
    } catch (error) {
        document.getElementById("singleResult").innerHTML = "";
        showToast(error.message, true);
    }
});

// DELETE PARCEL BY ID - DELETE /api/parcels/{id}

document.getElementById("deleteForm").addEventListener("submit", async function(event) {
    event.preventDefault();

    const values = formObject(this);
    const id = values.id;

    if (!confirm(`Delete parcel ${id}?`)) {
        return;
    }

    try {
        await apiRequest(`${API_BASE}/${id}`, "DELETE");

        showToast("Parcel deleted successfully!");
        this.reset();
        document.getElementById("singleResult").innerHTML = "";
        loadParcels();
    } catch (error) {
        showToast(error.message, true);
    }
});

// REFRESH PARCELS

document.getElementById("refreshBtn").addEventListener("click", loadParcels);
document.getElementById("tableRefresh").addEventListener("click", loadParcels);

// TAB SWITCHING

document.querySelectorAll(".tab").forEach(tab => {
    tab.addEventListener("click", function() {
        document.querySelectorAll(".tab").forEach(item => item.classList.remove("active"));
        document.querySelectorAll(".tab-panel").forEach(panel => panel.classList.remove("active"));

        this.classList.add("active");
        document.querySelector(`[data-panel="${this.dataset.tab}"]`).classList.add("active");
    });
});

// INITIALIZE

setDefaultBookingDate();
loadParcels();
