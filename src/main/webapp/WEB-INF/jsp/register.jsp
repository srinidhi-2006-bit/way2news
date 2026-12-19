<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/jsp/fragments/header.jsp"/>

<div class="panel narrow">
    <h1>Create your account</h1>
    <form id="registerForm" novalidate>
        <label for="name">Full name</label>
        <input id="name" type="text" maxlength="80" autocomplete="name" required>
        <label for="email">Email</label>
        <input id="email" type="email" maxlength="120" autocomplete="username" required>
        <label for="password">Password (min 6 characters)</label>
        <input id="password" type="password" minlength="6" maxlength="72" autocomplete="new-password" required>
        <label for="localArea">Your Local Area / City (for Local news)</label>
        <div style="display:flex;gap:8px;align-items:center;flex-wrap:wrap">
            <input id="localArea" type="text" maxlength="80" placeholder="Enter your city, town, or area for Local news" required style="flex:1;min-width:200px">
            <button id="useCurrentLocReg" type="button" class="btn btn-outline btn-sm">Use current location</button>
        </div>
        <label for="preferredLanguage">Preferred News Language</label>
        <select id="preferredLanguage">
            <option value="English">English</option>
            <option value="Telugu">తెలుగు (Telugu)</option>
            <option value="Hindi">हिन्दी (Hindi)</option>
            <option value="Tamil">தமிழ் (Tamil)</option>
            <option value="Malayalam">മലയാളം (Malayalam)</option>
            <option value="Marathi">मराठी (Marathi)</option>
        </select>
        <label>What do you want to read? (optional)</label>
        <div class="chips" id="signupChips">
            <c:forEach var="cat" items="${categories}">
                <button type="button" class="chip selectable" data-category="<c:out value='${cat.name}'/>"><c:out value="${cat.name}"/></button>
            </c:forEach>
        </div>
        <div id="formError" class="alert alert-error hidden"></div>
        <p><button class="btn btn-primary" type="submit" style="width:100%;margin-top:14px">Sign up</button></p>
    </form>
    <p class="article-meta">Already registered? <a href="${pageContext.request.contextPath}/login">Log in</a></p>
</div>

<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>
<script src="${pageContext.request.contextPath}/js/register.js"></script>
</body>
</html>
