<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/jsp/fragments/header.jsp"/>

<div class="panel narrow">
    <h1>Welcome back</h1>
    <p class="article-meta">Log in to see your personalized feed.</p>
    <form id="loginForm" novalidate>
        <label for="email">Email</label>
        <input id="email" type="email" autocomplete="username" required>
        <label for="password">Password</label>
        <input id="password" type="password" autocomplete="current-password" required>
        <div id="formError" class="alert alert-error hidden"></div>
        <p><button class="btn btn-primary" type="submit" style="width:100%;margin-top:18px">Log in</button></p>
    </form>
    <p class="article-meta">New here? <a href="${pageContext.request.contextPath}/register">Create an account</a></p>
</div>

<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>
<script src="${pageContext.request.contextPath}/js/login.js"></script>
</body>
</html>
