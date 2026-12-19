<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/jsp/fragments/header.jsp"/>

<div class="page-head">
    <div>
        <h1>Admin dashboard</h1>
        <p>Overview of users, news and reading activity.</p>
    </div>
    <a class="btn btn-primary" href="${pageContext.request.contextPath}/admin/articles">Manage news</a>
</div>

<div class="stats">
    <div class="stat"><div class="num" id="statUsers">-</div><div class="lbl">Registered users</div></div>
    <div class="stat"><div class="num" id="statArticles">-</div><div class="lbl">Published articles</div></div>
    <div class="stat"><div class="num" id="statCategories">-</div><div class="lbl">Categories</div></div>
    <div class="stat"><div class="num" id="statReads">-</div><div class="lbl">Total reads</div></div>
</div>

<div class="two-col">
    <div class="panel bars"><h3>Articles by category</h3><div id="articlesChart"></div></div>
    <div class="panel bars"><h3>Reads by category</h3><div id="readsChart"></div></div>
</div>

<div class="panel toplist">
    <h3>Most read stories</h3>
    <ol id="topList"></ol>
</div>

<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>
<script src="${pageContext.request.contextPath}/js/admin-dashboard.js"></script>
</body>
</html>
