<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/jsp/fragments/header.jsp"/>

<div class="panel narrow" style="max-width:640px">
    <h1>My preferences</h1>
    <p class="article-meta">Update your local area, news language, and categories. Your feed updates automatically based on your selections.</p>
    <label for="prefLocalArea">My Local Area / City</label>
    <div style="display:flex;gap:8px;align-items:center;flex-wrap:wrap">
        <input id="prefLocalArea" type="text" maxlength="80" placeholder="Enter your city, town, or area (e.g., Ibrahimpatnam, Nalgonda, Pune...)" required style="flex:1;min-width:220px">
        <button id="useCurrentLocPref" type="button" class="btn btn-outline btn-sm">Use current location</button>
    </div>
    <label for="prefLanguage">Preferred News Language</label>
    <select id="prefLanguage">
        <option value="English">English</option>
        <option value="Telugu">తెలుగు (Telugu)</option>
        <option value="Hindi">हिन्दी (Hindi)</option>
        <option value="Tamil">தமிழ் (Tamil)</option>
        <option value="Malayalam">മലയാളം (Malayalam)</option>
        <option value="Marathi">मराठी (Marathi)</option>
    </select>
    <label>Favourite Categories</label>
    <div class="chips" id="prefChips"></div>
    <button id="savePrefs" type="button" class="btn btn-primary" style="margin-top:12px">Save preferences</button>
</div>

<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>
<script src="${pageContext.request.contextPath}/js/preferences.js"></script>
</body>
</html>
