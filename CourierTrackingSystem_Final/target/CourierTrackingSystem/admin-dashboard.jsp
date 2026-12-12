<%@ page import="java.util.List" %>
<%@ page import="com.courier.model.User" %>
<%@ page import="com.courier.model.Courier" %>
<%@ page contentType="text/html;charset=UTF-8" %>
<%
    User user = (User) session.getAttribute("user");
    if (user == null) { response.sendRedirect("login"); return; }
    if (!user.isAdmin()) { response.sendRedirect("dashboard"); return; }
    String message = (String) session.getAttribute("message");
    String error = (String) session.getAttribute("error");
    session.removeAttribute("message"); session.removeAttribute("error");
    List<Courier> couriers = (List<Courier>) request.getAttribute("couriers");
    int total = couriers == null ? 0 : couriers.size();
    int booked = 0, transit = 0, outForDelivery = 0, delivered = 0, cancelled = 0;
    if (couriers != null) for (Courier c : couriers) {
        if ("Booked".equals(c.getStatus())) booked++;
        else if ("In Transit".equals(c.getStatus())) transit++;
        else if ("Out for Delivery".equals(c.getStatus())) outForDelivery++;
        else if ("Delivered".equals(c.getStatus())) delivered++;
        else if ("Cancelled".equals(c.getStatus())) cancelled++;
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Admin Control Center | Courier Tracking System</title>
    <link rel="icon" href="${pageContext.request.contextPath}/images/logo.svg">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <style>
      .admin-page{max-width:1440px;margin:auto;padding:24px 28px 48px;color:#172554}
      .admin-top{display:flex;align-items:center;justify-content:space-between;gap:18px;margin-bottom:24px}
      .admin-top .brand img{width:205px;max-height:55px;object-fit:contain}
      .admin-nav{display:flex;align-items:center;gap:12px}.admin-nav .badge{background:#e0f2fe;color:#075985}
      .admin-hero{position:relative;overflow:hidden;border-radius:20px;padding:32px;background:linear-gradient(115deg,#10234f,#164e83 68%,#087e8b);color:#fff;margin-bottom:22px}
      .admin-hero:after{content:'📦';position:absolute;right:7%;top:12%;font-size:100px;opacity:.14}.admin-hero h1{font-size:clamp(26px,4vw,38px);margin:10px 0}.admin-hero p{color:#dbeafe;margin:0;max-width:650px;line-height:1.65}.admin-hero .eyebrow{font-size:11px;letter-spacing:2px;color:#67e8f9;font-weight:800}
      .admin-stats{display:grid;grid-template-columns:repeat(5,minmax(0,1fr));gap:14px;margin:0 0 24px}.admin-stat{background:#fff;border:1px solid #e2e8f0;border-radius:15px;padding:18px;box-shadow:0 8px 24px #0f172a08}.admin-stat-top{display:flex;justify-content:space-between;align-items:center;color:#64748b;font-size:12px;font-weight:700}.admin-stat-icon{width:36px;height:36px;border-radius:11px;display:grid;place-items:center;background:#eff6ff;font-size:18px}.admin-stat strong{display:block;font-size:29px;margin-top:12px;color:#0f172a}.admin-stat small{color:#64748b}
      .admin-panels{display:grid;grid-template-columns:minmax(300px,.85fr) minmax(320px,1.15fr);gap:18px;margin-bottom:22px}.admin-panel,.admin-table-card{background:#fff;border:1px solid #e2e8f0;border-radius:16px;padding:22px;box-shadow:0 8px 24px #0f172a08}.admin-panel h2,.admin-table-card h2{font-size:19px;margin:0 0 5px;color:#0f172a}.admin-sub{color:#64748b;font-size:13px;margin:0 0 18px;line-height:1.5}.admin-panel form{margin-top:12px}.admin-panel label{display:block;margin:12px 0 6px;font-size:12px;font-weight:750;color:#334155}.admin-panel input,.admin-panel select,.filter-control{width:100%;box-sizing:border-box;border:1px solid #cbd5e1;border-radius:9px;padding:11px 12px;background:#fff;font-size:13px;color:#0f172a}.admin-panel input:focus,.admin-panel select:focus,.filter-control:focus{outline:0;border-color:#2563eb;box-shadow:0 0 0 3px #2563eb18}.form-two{display:grid;grid-template-columns:1fr 1fr;gap:0 12px}.admin-primary{border:0;border-radius:9px;padding:12px 17px;background:linear-gradient(100deg,#2563eb,#0891b2);color:white;font-weight:800;cursor:pointer;margin-top:16px;width:100%}.admin-primary:hover{filter:brightness(1.06)}.admin-update-note{background:#f0f9ff;border:1px solid #bae6fd;color:#075985;border-radius:10px;padding:11px;font-size:12px;margin-top:14px;line-height:1.5}
      .admin-notice{padding:12px 15px;border-radius:10px;margin:0 0 16px;font-size:13px;font-weight:650}.admin-notice.success{background:#ecfdf5;color:#047857;border:1px solid #a7f3d0}.admin-notice.error{background:#fef2f2;color:#b91c1c;border:1px solid #fecaca}
      .table-head{display:flex;justify-content:space-between;align-items:flex-end;gap:16px;margin-bottom:16px}.table-tools{display:flex;gap:10px;min-width:min(100%,480px)}.table-tools input{flex:1;min-width:120px}.table-tools select{width:170px}.admin-table-wrap{overflow-x:auto}table.admin-table{width:100%;border-collapse:collapse;min-width:900px}table.admin-table th{text-align:left;font-size:11px;text-transform:uppercase;letter-spacing:.6px;color:#64748b;background:#f8fafc;padding:13px 12px;border-bottom:1px solid #e2e8f0}table.admin-table td{padding:14px 12px;border-bottom:1px solid #edf2f7;font-size:12px;color:#334155;vertical-align:middle}table.admin-table tr:hover td{background:#fbfdff}.tracking-code{font-weight:850;color:#1d4ed8}.subline{display:block;color:#94a3b8;font-size:11px;margin-top:4px;max-width:180px;white-space:normal}.status-pill{display:inline-block;padding:6px 9px;border-radius:30px;background:#eff6ff;color:#1d4ed8;font-size:10px;font-weight:800;white-space:nowrap}.status-pill.delivered{background:#dcfce7;color:#15803d}.status-pill.cancelled{background:#fee2e2;color:#b91c1c}.status-pill.transit,.status-pill.out{background:#fef3c7;color:#92400e}.row-actions{display:flex;align-items:center;gap:7px}.row-actions select{max-width:145px;padding:8px;border:1px solid #cbd5e1;border-radius:8px;font-size:11px}.mini-btn{border:0;border-radius:7px;padding:8px 10px;background:#dbeafe;color:#1d4ed8;font-size:11px;font-weight:800;cursor:pointer}.mini-btn.delete{background:#fee2e2;color:#b91c1c}.empty-state{text-align:center;padding:45px 15px;color:#64748b}.empty-state .empty-icon{font-size:35px;margin-bottom:8px}.admin-footer{text-align:center;color:#94a3b8;font-size:11px;padding:25px 0 0}
      @media(max-width:1050px){.admin-stats{grid-template-columns:repeat(3,1fr)}.admin-panels{grid-template-columns:1fr 1fr}}
      @media(max-width:760px){.admin-page{padding:16px}.admin-panels{grid-template-columns:1fr}.admin-stats{grid-template-columns:repeat(2,1fr)}.table-head{align-items:stretch;flex-direction:column}.table-tools{min-width:0}.admin-hero{padding:25px 20px}.admin-hero:after{right:4%;font-size:65px}.admin-top .brand img{width:155px}}
      @media(max-width:430px){.admin-stats{gap:9px}.admin-stat{padding:13px}.admin-stat strong{font-size:24px}.form-two{grid-template-columns:1fr}.table-tools{flex-direction:column}.table-tools select{width:100%}.admin-nav .badge{display:none}}
    </style>
</head>
<body>
<div class="admin-page">
  <header class="admin-top">
    <a class="brand" href="${pageContext.request.contextPath}/dashboard"><img src="${pageContext.request.contextPath}/images/logo.svg" alt="Courier Tracking System"></a>
    <div class="admin-nav"><span class="badge">ADMIN CONTROL CENTER</span><a class="btn danger" href="${pageContext.request.contextPath}/logout">Logout</a></div>
  </header>

  <section class="admin-hero">
    <div class="eyebrow">OPERATIONS OVERVIEW</div>
    <h1>Courier Management Center</h1>
    <p>Welcome back, <b><%= user.getUsername() %></b>. Create shipments, monitor delivery progress and manage every courier from one place.</p>
  </section>

  <% if (message != null) { %><div class="admin-notice success"><%= message %></div><% } %>
  <% if (error != null) { %><div class="admin-notice error"><%= error %></div><% } %>

  <section class="admin-stats">
    <div class="admin-stat"><div class="admin-stat-top"><span>Total shipments</span><span class="admin-stat-icon">📦</span></div><strong><%= total %></strong><small>All courier records</small></div>
    <div class="admin-stat"><div class="admin-stat-top"><span>Booked</span><span class="admin-stat-icon">🧾</span></div><strong><%= booked %></strong><small>Awaiting dispatch</small></div>
    <div class="admin-stat"><div class="admin-stat-top"><span>In progress</span><span class="admin-stat-icon">🚚</span></div><strong><%= transit + outForDelivery %></strong><small><%= transit %> in transit · <%= outForDelivery %> out for delivery</small></div>
    <div class="admin-stat"><div class="admin-stat-top"><span>Delivered</span><span class="admin-stat-icon">✅</span></div><strong><%= delivered %></strong><small>Successfully completed</small></div>
    <div class="admin-stat"><div class="admin-stat-top"><span>Cancelled</span><span class="admin-stat-icon">⛔</span></div><strong><%= cancelled %></strong><small>Cancelled shipments</small></div>
  </section>

  <section class="admin-panels">
    <div class="admin-panel">
      <h2>＋ Create a shipment</h2><p class="admin-sub">Register a new parcel and generate its tracking record.</p>
      <form method="post" action="${pageContext.request.contextPath}/courier" onsubmit="return validateCourierForm();">
        <input type="hidden" name="action" value="register">
        <label for="trackingId">Tracking ID</label><input id="trackingId" name="trackingId" placeholder="CTS100234" maxlength="9" pattern="CTS[0-9]{6}" title="Use CTS followed by 6 digits" required>
        <div class="form-two">
          <div><label for="senderName">Sender name</label><input id="senderName" name="senderName" placeholder="Sender full name" required></div>
          <div><label for="receiverName">Receiver name</label><input id="receiverName" name="receiverName" placeholder="Receiver full name" required></div>
          <div><label for="senderAddress">Sender address</label><input id="senderAddress" name="senderAddress" placeholder="Pickup address" required></div>
          <div><label for="receiverAddress">Receiver address</label><input id="receiverAddress" name="receiverAddress" placeholder="Delivery address" required></div>
        </div>
        <label for="packageWeight">Package weight (kg)</label><input id="packageWeight" name="packageWeight" type="number" step="0.01" min="0.01" max="50" placeholder="e.g. 2.5" required>
        <button class="admin-primary" type="submit">Create courier record →</button>
      </form>
    </div>

    <div class="admin-panel">
      <h2>↻ Update delivery status</h2><p class="admin-sub">Move a shipment through its delivery journey using its tracking ID.</p>
      <form method="post" action="${pageContext.request.contextPath}/courier">
        <input type="hidden" name="action" value="update">
        <label for="updateTrackingId">Tracking ID</label><input id="updateTrackingId" name="trackingId" placeholder="Enter existing tracking ID" maxlength="9" required>
        <label for="newStatus">New delivery status</label>
        <select id="newStatus" name="status" required>
          <option value="Booked">Booked</option><option value="In Transit">In Transit</option><option value="Out for Delivery">Out for Delivery</option><option value="Delivered">Delivered</option><option value="Cancelled">Cancelled</option>
        </select>
        <button class="admin-primary" type="submit">Save status update →</button>
      </form>
      <div class="admin-update-note"><b>Admin tip:</b> Search for a tracking ID in the shipment table below. You can also update the status directly from each row.</div>
    </div>
  </section>

  <section class="admin-table-card">
    <div class="table-head"><div><h2>All courier shipments</h2><p class="admin-sub" style="margin:5px 0 0">Search, filter, update or remove courier records.</p></div>
      <div class="table-tools"><input class="filter-control" id="courierSearch" type="search" placeholder="Search tracking ID, sender, receiver…" oninput="filterCouriers()"><select class="filter-control" id="statusFilter" onchange="filterCouriers()"><option value="">All statuses</option><option>Booked</option><option>In Transit</option><option>Out for Delivery</option><option>Delivered</option><option>Cancelled</option></select></div>
    </div>
    <% if (couriers == null || couriers.isEmpty()) { %>
      <div class="empty-state"><div class="empty-icon">📦</div><b>No courier records yet</b><p>Create your first shipment using the form above. It will appear here after successful creation.</p></div>
    <% } else { %>
      <div class="admin-table-wrap"><table class="admin-table" id="courierTable"><thead><tr><th>Tracking details</th><th>Sender</th><th>Receiver</th><th>Weight</th><th>Current status</th><th>Quick actions</th></tr></thead><tbody>
      <% for (Courier courier : couriers) { String s = courier.getStatus() == null ? "" : courier.getStatus(); String css = "Delivered".equals(s) ? "delivered" : "Cancelled".equals(s) ? "cancelled" : "In Transit".equals(s) ? "transit" : "Out for Delivery".equals(s) ? "out" : ""; %>
        <tr data-status="<%= s %>">
          <td><span class="tracking-code"><%= courier.getTrackingId() %></span><span class="subline">Shipment record</span></td>
          <td><b><%= courier.getSenderName() %></b><span class="subline"><%= courier.getSenderAddress() %></span></td>
          <td><b><%= courier.getReceiverName() %></b><span class="subline"><%= courier.getReceiverAddress() %></span></td>
          <td><%= courier.getPackageWeight() %> kg</td>
          <td><span class="status-pill <%= css %>"><%= s %></span></td>
          <td><div class="row-actions">
            <form method="post" action="${pageContext.request.contextPath}/courier" style="display:flex;gap:5px;align-items:center;margin:0"><input type="hidden" name="action" value="update"><input type="hidden" name="trackingId" value="<%= courier.getTrackingId() %>"><select name="status" aria-label="New status for <%= courier.getTrackingId() %>"><option <%= "Booked".equals(s)?"selected":"" %>>Booked</option><option <%= "In Transit".equals(s)?"selected":"" %>>In Transit</option><option <%= "Out for Delivery".equals(s)?"selected":"" %>>Out for Delivery</option><option <%= "Delivered".equals(s)?"selected":"" %>>Delivered</option><option <%= "Cancelled".equals(s)?"selected":"" %>>Cancelled</option></select><button class="mini-btn" type="submit">Save</button></form>
            <form method="post" action="${pageContext.request.contextPath}/courier" style="margin:0" onsubmit="return confirm('Delete courier <%= courier.getTrackingId() %>? This cannot be undone.');"><input type="hidden" name="action" value="delete"><input type="hidden" name="trackingId" value="<%= courier.getTrackingId() %>"><button class="mini-btn delete" type="submit">Delete</button></form>
          </div></td>
        </tr>
      <% } %>
      </tbody></table></div>
      <p id="noMatches" class="empty-state" style="display:none">No shipments match your search or selected status.</p>
    <% } %>
  </section>
  <footer class="admin-footer">Courier Tracking System · Admin Operations Portal</footer>
</div>
<script src="${pageContext.request.contextPath}/js/script.js"></script>
<script>
function filterCouriers(){
  const q=(document.getElementById('courierSearch')?.value||'').toLowerCase().trim();
  const status=document.getElementById('statusFilter')?.value||'';
  const rows=document.querySelectorAll('#courierTable tbody tr');let visible=0;
  rows.forEach(row=>{const matchesText=row.innerText.toLowerCase().includes(q);const matchesStatus=!status||row.dataset.status===status;const show=matchesText&&matchesStatus;row.style.display=show?'':'none';if(show)visible++;});
  const empty=document.getElementById('noMatches');if(empty)empty.style.display=visible===0?'block':'none';
}
</script>
</body></html>
